package com.swp391.projectmonitoring.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProgressReportResponse {
    private Long reportId;
    private Long projectId;
    private Long createdByUserId;
    private Long completed;
    private Long total;
    private Integer weekNo;
    private LocalDate reportDate;
    private String summary;
    private String nextPlan;
    private String risks;
    private LocalDateTime createdAt;
}
