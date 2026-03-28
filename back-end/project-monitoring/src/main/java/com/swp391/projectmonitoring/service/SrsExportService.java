package com.swp391.projectmonitoring.service;

import com.swp391.projectmonitoring.entity.Requirement;
import com.swp391.projectmonitoring.entity.Task;
import com.swp391.projectmonitoring.repository.RequirementRepository;
import com.swp391.projectmonitoring.repository.TaskRepository;
import com.swp391.projectmonitoring.util.RequirementValueMapper;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SrsExportService {

    private final RequirementRepository requirementRepository;
    private final TaskRepository taskRepository;

    public byte[] exportProjectAsExcel(Long projectId) {
        List<Requirement> requirements = requirementRepository.findByProjectId(projectId);
        List<Task> tasks = taskRepository.findByProjectId(projectId);

        String xml = buildSpreadsheetXml(requirements, tasks);
        return xml.getBytes(StandardCharsets.UTF_8);
    }

    private String buildSpreadsheetXml(List<Requirement> requirements, List<Task> tasks) {
        StringBuilder sb = new StringBuilder(64 * 1024);
        sb.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
        sb.append("<?mso-application progid=\"Excel.Sheet\"?>\n");
        sb.append("<Workbook ")
                .append("xmlns=\"urn:schemas-microsoft-com:office:spreadsheet\" ")
                .append("xmlns:o=\"urn:schemas-microsoft-com:office:office\" ")
                .append("xmlns:x=\"urn:schemas-microsoft-com:office:excel\" ")
                .append("xmlns:ss=\"urn:schemas-microsoft-com:office:spreadsheet\" ")
                .append("xmlns:html=\"http://www.w3.org/TR/REC-html40\">");

        appendRequirementsSheet(sb, requirements);
        appendTasksSheet(sb, tasks);

        sb.append("</Workbook>");
        return sb.toString();
    }

    private void appendRequirementsSheet(StringBuilder sb, List<Requirement> requirements) {
        sb.append("<Worksheet ss:Name=\"Requirements\"><Table>");
        appendRow(sb,
                "RequirementId",
                "ProjectId",
                "Title",
                "Description",
                "Priority",
                "Status",
                "CreatedByUserId",
                "CreatedAt");

        for (Requirement r : requirements) {
            appendRow(sb,
                    str(r.getRequirementId()),
                    str(r.getProjectId()),
                    r.getTitle(),
                    r.getDescription(),
                    RequirementValueMapper.denormalizePriorityForUi(r.getPriority()),
                    RequirementValueMapper.denormalizeStatusForUi(r.getStatus()),
                    str(r.getCreatedByUserId()),
                    str(r.getCreatedAt()));
        }

        sb.append("</Table></Worksheet>");
    }

    private void appendTasksSheet(StringBuilder sb, List<Task> tasks) {
        sb.append("<Worksheet ss:Name=\"Tasks\"><Table>");
        appendRow(sb,
                "TaskId",
                "ProjectId",
                "RequirementId",
                "Title",
                "Description",
                "Status",
                "StartDate",
                "DueDate",
                "StoryPoint",
                "AssigneeStudentId",
                "CreatedByUserId",
                "CreatedAt",
                "JiraIssueKey",
                "JiraStatus",
                "JiraUrl",
                "SyncedAt");

        for (Task t : tasks) {
            appendRow(sb,
                    str(t.getTaskId()),
                    str(t.getProjectId()),
                    str(t.getRequirementId()),
                    t.getTitle(),
                    t.getDescription(),
                    t.getStatus(),
                    str(t.getStartDate()),
                    str(t.getDueDate()),
                    str(t.getStoryPoint()),
                    str(t.getAssigneeStudentId()),
                    str(t.getCreatedByUserId()),
                    str(t.getCreatedAt()),
                    t.getJiraIssueKey(),
                    t.getJiraStatus(),
                    t.getJiraUrl(),
                    str(t.getSyncedAt()));
        }

        sb.append("</Table></Worksheet>");
    }

    private void appendRow(StringBuilder sb, String... cells) {
        sb.append("<Row>");
        for (String cell : cells) {
            sb.append("<Cell><Data ss:Type=\"String\">")
                    .append(escapeXml(cell))
                    .append("</Data></Cell>");
        }
        sb.append("</Row>");
    }

    private String str(Object v) {
        if (v == null) {
            return "";
        }
        if (v instanceof LocalDate d) {
            return d.toString();
        }
        if (v instanceof LocalDateTime dt) {
            return dt.toString();
        }
        return String.valueOf(v);
    }

    private String escapeXml(String v) {
        if (v == null || v.isEmpty()) {
            return "";
        }
        StringBuilder out = new StringBuilder(v.length() + 16);
        for (int i = 0; i < v.length(); i++) {
            char c = v.charAt(i);
            // Drop non-tab/newline/carriage-return control chars.
            if (c < 0x20 && c != '\t' && c != '\n' && c != '\r') {
                continue;
            }
            switch (c) {
                case '&' -> out.append("&amp;");
                case '<' -> out.append("&lt;");
                case '>' -> out.append("&gt;");
                case '"' -> out.append("&quot;");
                case '\'' -> out.append("&apos;");
                default -> out.append(c);
            }
        }
        return out.toString();
    }
}

