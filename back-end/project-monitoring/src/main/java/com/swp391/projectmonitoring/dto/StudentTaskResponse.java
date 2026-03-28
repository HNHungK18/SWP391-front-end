package com.swp391.projectmonitoring.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StudentTaskResponse {
    private Long taskId;
    private Long projectId;
    private Long requirementId;
    private String title;
    private String description;
    private Long assigneeStudentId;
    private String status;
    private LocalDate startDate;
    private LocalDate dueDate;
    private Double storyPoint;
    private Long createdByUserId;
    private LocalDateTime createdAt;
    private String jiraIssueKey;
    private String jiraIssueId;
    private String jiraUrl;
    private String jiraStatus;
    private LocalDateTime syncedAt;
}
