package com.swp391.projectmonitoring.controller;

import com.swp391.projectmonitoring.dto.JiraFullSyncResult;
import com.swp391.projectmonitoring.dto.JiraIssueResponse;
import com.swp391.projectmonitoring.entity.Project;
import com.swp391.projectmonitoring.entity.Task;
import com.swp391.projectmonitoring.entity.Team;
import com.swp391.projectmonitoring.service.JiraIntegrationService;
import com.swp391.projectmonitoring.service.TeamLeaderService;
import jakarta.servlet.http.HttpSession;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/leader/jira")
@RequiredArgsConstructor
public class LeaderJiraIntegrationController {

    private static final String SESSION_USER_ID = "USER_ID";

    private final JiraIntegrationService jiraIntegrationService;
    private final TeamLeaderService teamLeaderService;

    @GetMapping("/{projectId}/tasks")
    public List<JiraIssueResponse> viewJiraTasks(@PathVariable Long projectId, HttpSession session) {
        ensureLeaderProject(session, projectId);
        return jiraIntegrationService.fetchIssues(projectId);
    }

    @PostMapping("/{projectId}/sync")
    @ResponseStatus(HttpStatus.CREATED)
    public List<Task> syncJiraTasks(@PathVariable Long projectId, HttpSession session) {
        Long userId = getSessionUserId(session);
        ensureLeaderProject(session, projectId);
        // Backward-compatible alias. Prefer /sync-all.
        return jiraIntegrationService.syncAll(projectId, userId).getTasks();
    }

    @PostMapping("/{projectId}/sync-all")
    @ResponseStatus(HttpStatus.CREATED)
    public JiraFullSyncResult syncAll(@PathVariable Long projectId, HttpSession session) {
        Long userId = getSessionUserId(session);
        ensureLeaderProject(session, projectId);
        return jiraIntegrationService.syncAll(projectId, userId);
    }

    private void ensureLeaderProject(HttpSession session, Long projectId) {
        Long userId = getSessionUserId(session);
        Team team = teamLeaderService.getLeaderTeam(userId);
        Project project = teamLeaderService.getAssignedProject(team.getTeamId());
        if (!project.getProjectId().equals(projectId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Not allowed for this project");
        }
    }

    private Long getSessionUserId(HttpSession session) {
        Object value = session.getAttribute(SESSION_USER_ID);
        if (value == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Not logged in");
        }
        if (value instanceof Long id) {
            return id;
        }
        if (value instanceof Integer id) {
            return id.longValue();
        }
        throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid session");
    }
}
