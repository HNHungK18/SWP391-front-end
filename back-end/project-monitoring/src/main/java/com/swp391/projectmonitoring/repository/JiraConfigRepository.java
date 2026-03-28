package com.swp391.projectmonitoring.repository;

import com.swp391.projectmonitoring.entity.JiraConfig;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JiraConfigRepository extends JpaRepository<JiraConfig, Long> {
    Optional<JiraConfig> findByProjectId(Long projectId);
}
