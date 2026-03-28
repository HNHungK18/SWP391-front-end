package com.swp391.projectmonitoring.repository;

import com.swp391.projectmonitoring.entity.Requirement;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RequirementRepository extends JpaRepository<Requirement, Long> {
    List<Requirement> findByProjectId(Long projectId);
}
