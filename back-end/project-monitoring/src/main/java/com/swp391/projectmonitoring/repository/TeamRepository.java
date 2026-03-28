package com.swp391.projectmonitoring.repository;

import com.swp391.projectmonitoring.entity.Team;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TeamRepository extends JpaRepository<Team, Long> {
    List<Team> findByCourseId(Long courseId);
}
