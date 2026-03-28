package com.swp391.projectmonitoring.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class GitHubRepoRequest {
    private Long projectId;
    private String repoUrl;
    private String defaultBranch;
    private String apiToken;
}
