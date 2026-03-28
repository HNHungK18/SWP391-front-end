package com.swp391.projectmonitoring.repository;

import com.swp391.projectmonitoring.entity.LecturerProfile;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LecturerProfileRepository extends JpaRepository<LecturerProfile, Long> {
    java.util.List<LecturerProfile> findByLecturerCodeContainingIgnoreCase(String lecturerCode);
}
