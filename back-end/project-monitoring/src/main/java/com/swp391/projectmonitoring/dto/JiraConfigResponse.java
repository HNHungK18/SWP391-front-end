package com.swp391.projectmonitoring.dto;

import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JiraConfigResponse {
    private Long jiraConfigId;
    private Long projectId;
    private String jiraBaseUrl;
    private String jiraProjectKey;
    private String email;
    private String status;
    private LocalDateTime lastSyncedAt;
}
