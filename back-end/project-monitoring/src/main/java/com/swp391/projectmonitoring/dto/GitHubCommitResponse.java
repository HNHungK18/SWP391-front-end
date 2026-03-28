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
public class GitHubCommitResponse {
    private String sha;
    private String authorName;
    private String commitMessage;
    private LocalDateTime commitDate;
    private Integer additions;
    private Integer deletions;
    private Integer filesChanged;
}
