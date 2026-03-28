package com.swp391.projectmonitoring.repository;

import com.swp391.projectmonitoring.entity.Task;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TaskRepository extends JpaRepository<Task, Long> {
    List<Task> findByProjectId(Long projectId);
    void deleteByProjectId(Long projectId);
}
