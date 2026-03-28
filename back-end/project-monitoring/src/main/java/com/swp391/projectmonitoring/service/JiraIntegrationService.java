package com.swp391.projectmonitoring.service;

import com.swp391.projectmonitoring.dto.JiraIssueResponse;
import com.swp391.projectmonitoring.dto.JiraEpicImportResult;
import com.swp391.projectmonitoring.dto.JiraFullSyncResult;
import com.swp391.projectmonitoring.entity.JiraConfig;
import com.swp391.projectmonitoring.entity.Requirement;
import com.swp391.projectmonitoring.entity.Task;
import com.swp391.projectmonitoring.entity.User;
import com.swp391.projectmonitoring.repository.JiraConfigRepository;
import com.swp391.projectmonitoring.repository.RequirementRepository;
import com.swp391.projectmonitoring.repository.TaskRepository;
import com.swp391.projectmonitoring.repository.UserRepository;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import org.springframework.web.util.UriComponentsBuilder;
import java.net.URI;

@Service
@RequiredArgsConstructor
public class JiraIntegrationService {

    private static final Pattern JIRA_EPIC_MARKER =
            Pattern.compile("\\[Jira Epic: ([A-Z][A-Z0-9]+-\\d+)]");

    // Jira "Story Points" is usually a custom field (e.g. customfield_10016). Make it configurable per deployment.
    @Value("${app.jira.story-point-fields:customfield_10016}")
    private String storyPointFields;

    private final JiraConfigRepository jiraConfigRepository;
    private final TaskRepository taskRepository;
    private final UserRepository userRepository;
    private final RequirementRepository requirementRepository;
    private final RestTemplate restTemplate = new RestTemplate();

    public JiraConfig upsertConfig(JiraConfig config) {
        JiraConfig existing = jiraConfigRepository.findByProjectId(config.getProjectId()).orElse(null);
        if (existing == null) {
            return jiraConfigRepository.save(config);
        }
        existing.setJiraBaseUrl(config.getJiraBaseUrl());
        existing.setJiraProjectKey(config.getJiraProjectKey());
        existing.setEmail(config.getEmail());
        existing.setApiToken(config.getApiToken());
        existing.setStatus(config.getStatus());
        return jiraConfigRepository.save(existing);
    }

    public List<JiraIssueResponse> fetchIssues(Long projectId) {
        JiraConfig config = getConfig(projectId);
        String jql = "project=" + config.getJiraProjectKey();
        String fieldsParam = "summary,status,assignee,description,duedate,issuetype,parent";
        String spFields = buildStoryPointFieldsParam();
        if (!spFields.isBlank()) {
            fieldsParam = fieldsParam + "," + spFields;
        }
        URI uri = UriComponentsBuilder.fromUriString(normalizeBaseUrl(config.getJiraBaseUrl()))
                .path("/rest/api/3/search/jql")
                .queryParam("jql", jql)
                .queryParam("maxResults", 1000)
                .queryParam("fields", fieldsParam)
                .build()
                .encode(StandardCharsets.UTF_8)
                .toUri();
        HttpHeaders headers = new HttpHeaders();
        headers.add(HttpHeaders.AUTHORIZATION, buildBasicAuth(config.getEmail(), config.getApiToken()));
        headers.add(HttpHeaders.ACCEPT, "application/json");
        ResponseEntity<Map> response = restTemplate.exchange(uri, HttpMethod.GET, new HttpEntity<>(headers), Map.class);
        Map body = response.getBody();
        if (body == null) {
            return List.of();
        }
        List<Map> issues = (List<Map>) body.get("issues");
        List<JiraIssueResponse> result = new ArrayList<>();
        if (issues != null) {
            for (Map issue : issues) {
                String id = (String) issue.get("id");
                String key = (String) issue.get("key");
                String browseUrl = key == null ? null : String.format("%s/browse/%s", config.getJiraBaseUrl(), key);
                Map fields = (Map) issue.get("fields");
                String summary = fields == null ? null : (String) fields.get("summary");
                String status = null;
                String assignee = null;
                String assigneeEmail = null;
                String description = null;
                LocalDate dueDate = null;
                String issueType = null;
                String parentKey = null;
                Double storyPoint = null;
                if (fields != null) {
                    Map statusMap = (Map) fields.get("status");
                    if (statusMap != null) {
                        status = (String) statusMap.get("name");
                    }
                    Map issueTypeMap = (Map) fields.get("issuetype");
                    if (issueTypeMap != null) {
                        issueType = (String) issueTypeMap.get("name");
                    }
                    Map parentMap = (Map) fields.get("parent");
                    if (parentMap != null) {
                        parentKey = (String) parentMap.get("key");
                    }
                    Map assigneeMap = (Map) fields.get("assignee");
                    if (assigneeMap != null) {
                        assignee = (String) assigneeMap.get("displayName");
                        assigneeEmail = (String) assigneeMap.get("emailAddress");
                    }
                    Object descObj = fields.get("description");
                    description = extractDescription(descObj);
                    Object dueDateObj = fields.get("duedate");
                    if (dueDateObj instanceof String dueDateStr && !dueDateStr.isBlank()) {
                        try {
                            dueDate = LocalDate.parse(dueDateStr);
                        } catch (Exception ignored) {
                            dueDate = null;
                        }
                    }
                    storyPoint = extractStoryPoint(fields);
                }
                result.add(JiraIssueResponse.builder()
                        .id(id)
                        .key(key)
                        .summary(summary)
                        .status(status)
                        .issueType(issueType)
                        .parentKey(parentKey)
                        .storyPoint(storyPoint)
                        .assignee(assignee)
                        .url(browseUrl)
                        .description(description)
                        .dueDate(dueDate)
                        .assigneeEmail(assigneeEmail)
                        .build());
            }
        }
        return result;
    }

    public List<JiraIssueResponse> fetchEpics(Long projectId) {
        JiraConfig config = getConfig(projectId);
        String jql = "project=" + config.getJiraProjectKey() + " AND issuetype=Epic";
        URI uri = UriComponentsBuilder.fromUriString(normalizeBaseUrl(config.getJiraBaseUrl()))
                .path("/rest/api/3/search/jql")
                .queryParam("jql", jql)
                .queryParam("maxResults", 1000)
                .queryParam("fields", "summary,status,description,issuetype")
                .build()
                .encode(StandardCharsets.UTF_8)
                .toUri();
        HttpHeaders headers = new HttpHeaders();
        headers.add(HttpHeaders.AUTHORIZATION, buildBasicAuth(config.getEmail(), config.getApiToken()));
        headers.add(HttpHeaders.ACCEPT, "application/json");
        ResponseEntity<Map> response = restTemplate.exchange(uri, HttpMethod.GET, new HttpEntity<>(headers), Map.class);
        Map body = response.getBody();
        if (body == null) {
            return List.of();
        }
        List<Map> issues = (List<Map>) body.get("issues");
        List<JiraIssueResponse> result = new ArrayList<>();
        if (issues != null) {
            for (Map issue : issues) {
                String id = (String) issue.get("id");
                String key = (String) issue.get("key");
                String browseUrl = key == null ? null : String.format("%s/browse/%s", config.getJiraBaseUrl(), key);
                Map fields = (Map) issue.get("fields");
                String summary = fields == null ? null : (String) fields.get("summary");
                String status = null;
                String issueType = null;
                String description = null;
                if (fields != null) {
                    Map statusMap = (Map) fields.get("status");
                    if (statusMap != null) {
                        status = (String) statusMap.get("name");
                    }
                    Map issueTypeMap = (Map) fields.get("issuetype");
                    if (issueTypeMap != null) {
                        issueType = (String) issueTypeMap.get("name");
                    }
                    Object descObj = fields.get("description");
                    description = extractDescription(descObj);
                }
                result.add(JiraIssueResponse.builder()
                        .id(id)
                        .key(key)
                        .summary(summary)
                        .status(status)
                        .issueType(issueType)
                        .url(browseUrl)
                        .description(description)
                        .build());
            }
        }
        return result;
    }

    @Transactional
    public JiraEpicImportResult importEpicsAsRequirements(Long projectId, Long createdByUserId) {
        List<JiraIssueResponse> epics = fetchEpics(projectId);
        if (epics.isEmpty()) {
            return JiraEpicImportResult.builder()
                    .importedCount(0)
                    .skippedCount(0)
                    .importedRequirements(List.of())
                    .build();
        }

        List<Requirement> existing = requirementRepository.findByProjectId(projectId);
        HashMap<String, Long> existingByEpicKey = new HashMap<>();
        HashMap<String, Long> existingByTitle = new HashMap<>();
        for (Requirement r : existing) {
            if (r.getTitle() != null && !r.getTitle().isBlank()) {
                existingByTitle.put(r.getTitle().trim().toLowerCase(), r.getRequirementId());
            }
            String epicKey = extractEpicKeyMarker(r.getDescription());
            if (epicKey != null) {
                existingByEpicKey.put(epicKey, r.getRequirementId());
            }
        }

        int skipped = 0;
        List<Requirement> imported = new ArrayList<>();
        for (JiraIssueResponse epic : epics) {
            String epicKey = epic.getKey();
            String title = (epic.getSummary() == null || epic.getSummary().isBlank()) ? epicKey : epic.getSummary();
            if (epicKey != null && existingByEpicKey.containsKey(epicKey)) {
                skipped++;
                continue;
            }
            if (title != null && existingByTitle.containsKey(title.trim().toLowerCase())) {
                skipped++;
                continue;
            }

            String description = epic.getDescription();
            description = appendEpicMarker(description, epicKey);
            Requirement requirement = Requirement.builder()
                    .projectId(projectId)
                    .title(title)
                    .description(description)
                    .priority("MED")
                    .status("OPEN")
                    .createdByUserId(createdByUserId)
                    .createdAt(LocalDateTime.now())
                    .build();
            imported.add(requirementRepository.save(requirement));
        }

        return JiraEpicImportResult.builder()
                .importedCount(imported.size())
                .skippedCount(skipped)
                .importedRequirements(imported)
                .build();
    }

    @Transactional
    public JiraFullSyncResult syncAll(Long projectId, Long createdByUserId) {
        JiraEpicImportResult epicImport = importEpicsAsRequirements(projectId, createdByUserId);
        List<Task> tasks = syncTasks(projectId, createdByUserId);
        return JiraFullSyncResult.builder()
                .epicImport(epicImport)
                .syncedTaskCount(tasks.size())
                .tasks(tasks)
                .build();
    }

    @Transactional
    public List<Task> syncTasks(Long projectId, Long createdByUserId) {
        List<JiraIssueResponse> issues = fetchIssues(projectId);
        taskRepository.deleteByProjectId(projectId);
        taskRepository.flush();

        // Map epicKey -> requirementId using the marker stored in requirement.description.
        HashMap<String, Long> epicKeyToRequirementId = new HashMap<>();
        for (Requirement r : requirementRepository.findByProjectId(projectId)) {
            String epicKey = extractEpicKeyMarker(r.getDescription());
            if (epicKey != null) {
                epicKeyToRequirementId.put(epicKey, r.getRequirementId());
            }
        }

        List<Task> tasks = new ArrayList<>();
        for (JiraIssueResponse issue : issues) {
            if ("Epic".equalsIgnoreCase(issue.getIssueType())) {
                // Epics are represented as Requirements in this system, not Tasks.
                continue;
            }
            String status = issue.getStatus();
            if (status == null || status.isBlank()) {
                status = "TODO";
            } else {
                String normalized = status.trim().toLowerCase();
                if (normalized.equals("to do") || normalized.equals("todo")) {
                    status = "TODO";
                } else if (normalized.equals("in progress") || normalized.equals("in_progress") || normalized.equals("inprogress")) {
                    status = "IN_PROGRESS";
                } else if (normalized.equals("done")) {
                    status = "DONE";
                } else {
                    status = "TODO";
                }
            }
            String title = issue.getSummary();
            if (title == null || title.isBlank()) {
                title = "Jira Task";
            }
            Long assigneeStudentId = resolveAssigneeStudentId(issue.getAssigneeEmail());
            Long requirementId = null;
            if (issue.getParentKey() != null) {
                requirementId = epicKeyToRequirementId.get(issue.getParentKey());
            }
            Task task = Task.builder()
                    .projectId(projectId)
                    .requirementId(requirementId)
                    .title(title)
                    .status(status)
                    .description(issue.getDescription())
                    .dueDate(issue.getDueDate())
                    .storyPoint(issue.getStoryPoint())
                    .assigneeStudentId(assigneeStudentId)
                    .createdByUserId(createdByUserId)
                    .createdAt(LocalDateTime.now())
                    .jiraIssueKey(issue.getKey())
                    .jiraIssueId(issue.getId())
                    .jiraUrl(issue.getUrl())
                    .jiraStatus(issue.getStatus())
                    .syncedAt(LocalDateTime.now())
                    .build();
            tasks.add(taskRepository.save(task));
        }
        JiraConfig config = getConfig(projectId);
        config.setLastSyncedAt(LocalDateTime.now());
        jiraConfigRepository.save(config);
        return tasks;
    }

    private JiraConfig getConfig(Long projectId) {
        return jiraConfigRepository.findByProjectId(projectId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Jira config not found"));
    }

    private String buildBasicAuth(String email, String token) {
        if (email == null || token == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Jira email/token required");
        }
        String value = email + ":" + token;
        String encoded = Base64.getEncoder().encodeToString(value.getBytes(StandardCharsets.UTF_8));
        return "Basic " + encoded;
    }

    private String normalizeBaseUrl(String baseUrl) {
        if (baseUrl == null) {
            return "";
        }
        String trimmed = baseUrl.trim();
        while (trimmed.endsWith("/")) {
            trimmed = trimmed.substring(0, trimmed.length() - 1);
        }
        return trimmed;
    }

    private String extractDescription(Object descriptionObj) {
        if (descriptionObj == null) {
            return null;
        }
        if (descriptionObj instanceof String text) {
            return text;
        }
        if (!(descriptionObj instanceof Map)) {
            return null;
        }
        Map desc = (Map) descriptionObj;
        Object contentObj = desc.get("content");
        if (!(contentObj instanceof List)) {
            return null;
        }
        StringBuilder sb = new StringBuilder();
        for (Object blockObj : (List) contentObj) {
            if (!(blockObj instanceof Map)) {
                continue;
            }
            Object innerContentObj = ((Map) blockObj).get("content");
            if (!(innerContentObj instanceof List)) {
                continue;
            }
            for (Object textObj : (List) innerContentObj) {
                if (!(textObj instanceof Map)) {
                    continue;
                }
                Object text = ((Map) textObj).get("text");
                if (text instanceof String s) {
                    if (sb.length() > 0) {
                        sb.append('\n');
                    }
                    sb.append(s);
                }
            }
        }
        return sb.length() == 0 ? null : sb.toString();
    }

    private Long resolveAssigneeStudentId(String email) {
        if (email == null || email.isBlank()) {
            return null;
        }
        return userRepository.findByEmail(email)
                .map(User::getUserId)
                .orElse(null);
    }

    private String buildStoryPointFieldsParam() {
        if (storyPointFields == null || storyPointFields.isBlank()) {
            return "";
        }
        String[] parts = storyPointFields.split(",");
        StringBuilder sb = new StringBuilder();
        for (String raw : parts) {
            if (raw == null) {
                continue;
            }
            String k = raw.trim();
            if (k.isBlank()) {
                continue;
            }
            if (sb.length() > 0) {
                sb.append(',');
            }
            sb.append(k);
        }
        return sb.toString();
    }

    private Double extractStoryPoint(Map fields) {
        String[] keys = buildStoryPointFieldsParam().split(",");
        for (String rawKey : keys) {
            String key = rawKey == null ? "" : rawKey.trim();
            if (key.isBlank()) {
                continue;
            }
            Object v = fields.get(key);
            Double parsed = coerceDouble(v);
            if (parsed != null) {
                return parsed;
            }
        }
        return null;
    }

    private Double coerceDouble(Object v) {
        if (v == null) {
            return null;
        }
        if (v instanceof Number n) {
            return n.doubleValue();
        }
        if (v instanceof String s) {
            String t = s.trim();
            if (t.isBlank()) {
                return null;
            }
            try {
                return Double.parseDouble(t);
            } catch (Exception ignored) {
                return null;
            }
        }
        return null;
    }

    private String extractEpicKeyMarker(String description) {
        if (description == null || description.isBlank()) {
            return null;
        }
        Matcher matcher = JIRA_EPIC_MARKER.matcher(description);
        if (!matcher.find()) {
            return null;
        }
        return matcher.group(1);
    }

    private String appendEpicMarker(String description, String epicKey) {
        if (epicKey == null || epicKey.isBlank()) {
            return description;
        }
        if (description != null && JIRA_EPIC_MARKER.matcher(description).find()) {
            return description;
        }
        if (description == null || description.isBlank()) {
            return "[Jira Epic: " + epicKey + "]";
        }
        return description.trim() + "\n\n[Jira Epic: " + epicKey + "]";
    }
}
