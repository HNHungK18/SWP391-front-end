package com.swp391.projectmonitoring.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JiraIssueResponse {
    private String id;
    private String key;
    private String summary;
    private String status;
    private String issueType;
    private String parentKey;
    private Double storyPoint;
    private String assignee;
    private String url;
    private String description;
    private java.time.LocalDate dueDate;
    private String assigneeEmail;
}
