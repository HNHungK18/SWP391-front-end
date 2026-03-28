package com.swp391.projectmonitoring.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StudentContributionResponse {
    private Long studentId;
    private String fullName;
    private String email;
    private long completedTasks;
    private long commitCount;
    private long contributionScore;
    private double contributionPercent;
}
