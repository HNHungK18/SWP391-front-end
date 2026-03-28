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
public class StudentTeamResponse {
    private Long teamId;
    private Long courseId;
    private String teamName;
    private String status;
    private LocalDateTime createdAt;
}
