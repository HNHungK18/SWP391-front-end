package com.swp391.projectmonitoring.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StudentProfileRequest {
    private Long studentId;
    private String studentCode;
    private String major;
    private String campus;
}
