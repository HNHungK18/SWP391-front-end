package com.swp391.projectmonitoring.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "GitHubCommit", schema = "dbo")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GitHubCommit {

    @Id
    @Column(name = "CommitId")
    private UUID commitId;

    @Column(name = "RepoId")
    private Long repoId;

    @Column(name = "Sha")
    private String sha;

    @Column(name = "AuthorName")
    private String authorName;

    @Column(name = "AuthorEmail")
    private String authorEmail;

    @Column(name = "CommitMessage")
    private String commitMessage;

    @Column(name = "CommittedAt")
    private LocalDateTime commitDate;

    @Column(name = "Additions")
    private Integer additions;

    @Column(name = "Deletions")
    private Integer deletions;

    @Column(name = "FilesChanged")
    private Integer filesChanged;

    @Column(name = "MappedStudentId")
    private Long mappedStudentId;
}
