package com.swp391.projectmonitoring.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RequirementRequest {
    private Long projectId;
    private String title;
    private String description;
    private String priority;
    private String status;
}
