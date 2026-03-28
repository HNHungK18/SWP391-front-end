package com.swp391.projectmonitoring.repository;

import com.swp391.projectmonitoring.entity.GitHubRepo;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GitHubRepoRepository extends JpaRepository<GitHubRepo, Long> {
    Optional<GitHubRepo> findByProjectId(Long projectId);
}
