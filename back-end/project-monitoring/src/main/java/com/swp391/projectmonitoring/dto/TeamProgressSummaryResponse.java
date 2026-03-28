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
public class TeamProgressSummaryResponse {
    private Long totalTasks;
    private Map<String, Long> tasksByStatus;
    private Long teamCompletionPercent;
}
