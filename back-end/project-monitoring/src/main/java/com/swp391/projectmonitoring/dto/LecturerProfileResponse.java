package com.swp391.projectmonitoring.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LecturerProfileResponse {
    private Long lecturerId;
    private String lecturerCode;
    private String department;
}
