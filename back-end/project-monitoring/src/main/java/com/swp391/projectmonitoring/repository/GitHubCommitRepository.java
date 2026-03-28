package com.swp391.projectmonitoring.repository;

import com.swp391.projectmonitoring.entity.GitHubCommit;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GitHubCommitRepository extends JpaRepository<GitHubCommit, UUID> {
    Optional<GitHubCommit> findByRepoIdAndSha(Long repoId, String sha);
    List<GitHubCommit> findByRepoId(Long repoId);
}
