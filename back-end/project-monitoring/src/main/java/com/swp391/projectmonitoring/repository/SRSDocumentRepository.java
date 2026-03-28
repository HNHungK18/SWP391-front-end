package com.swp391.projectmonitoring.repository;

import com.swp391.projectmonitoring.entity.SRSDocument;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SRSDocumentRepository extends JpaRepository<SRSDocument, Long> {
    List<SRSDocument> findByProjectId(Long projectId);
}
