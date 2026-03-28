package com.swp391.projectmonitoring.repository;

import com.swp391.projectmonitoring.entity.Course;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CourseRepository extends JpaRepository<Course, Long> {
}
