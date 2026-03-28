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
public class StudentRequirementResponse {
    private Long requirementId;
    private Long projectId;
    private String title;
    private String description;
    private String priority;
    private String status;
    private Long createdByUserId;
    private String createdByUserName;
    private LocalDateTime createdAt;
}
