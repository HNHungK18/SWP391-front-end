package com.swp391.projectmonitoring.repository;

import com.swp391.projectmonitoring.entity.CourseEnrollment;
import com.swp391.projectmonitoring.entity.CourseEnrollmentId;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CourseEnrollmentRepository extends JpaRepository<CourseEnrollment, CourseEnrollmentId> {
    List<CourseEnrollment> findByCourseId(Long courseId);
}
