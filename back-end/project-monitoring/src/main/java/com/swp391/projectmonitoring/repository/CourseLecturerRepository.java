package com.swp391.projectmonitoring.repository;

import com.swp391.projectmonitoring.entity.CourseLecturer;
import com.swp391.projectmonitoring.entity.CourseLecturerId;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CourseLecturerRepository extends JpaRepository<CourseLecturer, CourseLecturerId> {
    List<CourseLecturer> findByCourseId(Long courseId);
    List<CourseLecturer> findByLecturerId(Long lecturerId);
}
