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
public class GitHubRepoResponse {
    private Long repoId;
    private Long projectId;
    private String repoUrl;
    private String defaultBranch;
    private Long linkedByUserId;
    private LocalDateTime linkedAt;
    private LocalDateTime lastSyncedAt;
}
