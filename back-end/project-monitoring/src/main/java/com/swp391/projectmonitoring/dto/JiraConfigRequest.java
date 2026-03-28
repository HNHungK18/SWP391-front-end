package com.swp391.projectmonitoring.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class JiraConfigRequest {
    private Long projectId;
    private String jiraBaseUrl;
    private String jiraProjectKey;
    private String email;
    private String apiToken;
    private String status;
}
