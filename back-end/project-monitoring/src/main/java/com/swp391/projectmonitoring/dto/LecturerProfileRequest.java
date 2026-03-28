package com.swp391.projectmonitoring.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LecturerProfileRequest {
    private Long lecturerId;
    private String lecturerCode;
    private String department;
}
