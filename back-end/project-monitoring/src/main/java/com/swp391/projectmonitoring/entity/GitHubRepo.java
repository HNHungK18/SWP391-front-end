package com.swp391.projectmonitoring.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "GitHubRepo", schema = "dbo")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GitHubRepo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "RepoId")
    private Long repoId;

    @Column(name = "ProjectId")
    private Long projectId;

    @Column(name = "RepoUrl")
    private String repoUrl;

    @Column(name = "DefaultBranch")
    private String defaultBranch;

    @Column(name = "ApiToken")
    private String apiToken;

    @Column(name = "LinkedByUserId")
    private Long linkedByUserId;

    @Column(name = "LinkedAt")
    private LocalDateTime linkedAt;

    @Column(name = "LastSyncedAt")
    private LocalDateTime lastSyncedAt;
}
