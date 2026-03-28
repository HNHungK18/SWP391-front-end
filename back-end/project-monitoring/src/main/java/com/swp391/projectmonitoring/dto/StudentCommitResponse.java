package com.swp391.projectmonitoring.dto;

import java.time.LocalDateTime;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StudentCommitResponse {
    private UUID commitId;
    private Long repoId;
    private String sha;
    private String authorName;
    private String commitMessage;
    private LocalDateTime commitDate;
    private Integer additions;
    private Integer deletions;
    private Integer filesChanged;
    private Long mappedStudentId;
}
