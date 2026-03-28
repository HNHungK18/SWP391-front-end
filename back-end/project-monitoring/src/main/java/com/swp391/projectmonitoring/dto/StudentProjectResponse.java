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
public class StudentProjectResponse {
    private Long projectId;
    private Long teamId;
    private String title;
    private String description;
    private LocalDate startDate;
    private LocalDate deadline;
    private String status;
    private LocalDateTime createdAt;
}
