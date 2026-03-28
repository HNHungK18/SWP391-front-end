package com.swp391.projectmonitoring.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import io.swagger.v3.oas.annotations.media.Schema;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CourseRequest {
    @Schema(example = "1")
    private Long trimesterId;
    @Schema(example = "1")
    private Long subjectId;
    @Schema(example = "SE1801")
    private String code;
    @Schema(example = "SWP391 Class SE1801")
    private String name;
    @Schema(example = "ACTIVE")
    private String status;
}
