package com.swp391.projectmonitoring.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TeamPerformanceResponse {
    private Long teamId;
    private String teamName;
    private Long projectId;
    private long completedTasks;
    private long totalTasks;
    private long commitCount;
    private int progressPercent;
}
