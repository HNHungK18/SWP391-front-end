package com.swp391.projectmonitoring.service;

import com.swp391.projectmonitoring.dto.DashboardSummaryResponse;
import com.swp391.projectmonitoring.repository.CourseRepository;
import com.swp391.projectmonitoring.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private static final String ROLE_STUDENT = "STUDENT";
    private static final String ROLE_LECTURER = "LECTURER";

    private final UserRepository userRepository;
    private final CourseRepository courseRepository;

    public DashboardSummaryResponse getSummary() {
        long totalUsers = userRepository.count();
        long totalStudents = userRepository.countByRole(ROLE_STUDENT);
        long totalLecturers = userRepository.countByRole(ROLE_LECTURER);
        long totalCourses = courseRepository.count();

        return DashboardSummaryResponse.builder()
                .totalUsers(totalUsers)
                .totalStudents(totalStudents)
                .totalLecturers(totalLecturers)
                .totalCourses(totalCourses)
                .build();
    }
}
