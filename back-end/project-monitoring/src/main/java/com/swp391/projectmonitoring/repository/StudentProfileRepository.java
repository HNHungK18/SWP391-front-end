package com.swp391.projectmonitoring.repository;

import com.swp391.projectmonitoring.entity.StudentProfile;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StudentProfileRepository extends JpaRepository<StudentProfile, Long> {
    java.util.List<StudentProfile> findByStudentCodeContainingIgnoreCase(String studentCode);
}
