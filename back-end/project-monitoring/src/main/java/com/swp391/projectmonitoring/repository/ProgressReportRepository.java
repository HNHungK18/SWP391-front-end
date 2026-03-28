package com.swp391.projectmonitoring.repository;

import com.swp391.projectmonitoring.entity.ProgressReport;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProgressReportRepository extends JpaRepository<ProgressReport, Long> {
    List<ProgressReport> findByProjectId(Long projectId);
}
