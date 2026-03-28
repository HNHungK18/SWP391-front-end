package com.swp391.projectmonitoring.dto;

import java.util.Map;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GitHubStatsResponse {
    private long totalCommits;
    private long totalAdditions;
    private long totalDeletions;
    private long totalFilesChanged;
    private Map<String, Long> commitsByAuthor;
}
