package com.swp391.projectmonitoring.dto;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ContributionDashboardResponse {
    private List<StudentContributionResponse> contributions;
    private long totalCompletedTasks;
    private long totalCommits;
}
