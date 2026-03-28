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
public class CommitResponse {
    private UUID commitId;
    private Long repoId;
    private String sha;
    private String authorName;
    private String authorEmail;
    private String commitMessage;
    private LocalDateTime committedAt;
    private Integer additions;
    private Integer deletions;
    private Integer filesChanged;
    private Long mappedStudentId;
}
