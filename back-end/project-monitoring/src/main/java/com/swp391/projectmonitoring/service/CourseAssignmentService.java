package com.swp391.projectmonitoring.service;

import com.swp391.projectmonitoring.entity.CourseEnrollment;
import com.swp391.projectmonitoring.entity.CourseEnrollmentId;
import com.swp391.projectmonitoring.entity.CourseLecturer;
import com.swp391.projectmonitoring.entity.CourseLecturerId;
import com.swp391.projectmonitoring.repository.CourseEnrollmentRepository;
import com.swp391.projectmonitoring.repository.CourseLecturerRepository;
import com.swp391.projectmonitoring.repository.CourseRepository;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class CourseAssignmentService {

    private static final String LECTURER_ROLE_MAIN = "MAIN";
    private static final String LECTURER_ROLE_ASSIST = "ASSIST";
    private static final String ENROLL_STATUS_ENROLLED = "ENROLLED";
    private static final String ENROLL_STATUS_DROPPED = "DROPPED";
    private static final String ENROLL_STATUS_COMPLETED = "COMPLETED";

    private final CourseRepository courseRepository;
    private final CourseLecturerRepository courseLecturerRepository;
    private final CourseEnrollmentRepository courseEnrollmentRepository;

    public CourseLecturer assignLecturer(Long courseId, Long lecturerId, String roleInCourse) {
        ensureCourseExists(courseId);
        String normalizedRole = normalizeLecturerRole(roleInCourse);
        if (normalizedRole == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid roleInCourse");
        }
        CourseLecturer assignment = CourseLecturer.builder()
                .courseId(courseId)
                .lecturerId(lecturerId)
                .roleInCourse(normalizedRole)
                .assignedAt(LocalDateTime.now())
                .build();
        return courseLecturerRepository.save(assignment);
    }

    public CourseLecturer updateLecturerAssignment(Long courseId, Long lecturerId, String roleInCourse) {
        ensureCourseExists(courseId);
        CourseLecturer assignment = courseLecturerRepository.findById(new CourseLecturerId(courseId, lecturerId))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Lecturer assignment not found"));
        String normalizedRole = normalizeLecturerRole(roleInCourse);
        if (normalizedRole == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid roleInCourse");
        }
        assignment.setRoleInCourse(normalizedRole);
        return courseLecturerRepository.save(assignment);
    }

    public void unassignLecturer(Long courseId, Long lecturerId) {
        ensureCourseExists(courseId);
        courseLecturerRepository.deleteById(new CourseLecturerId(courseId, lecturerId));
    }

    public List<CourseLecturer> getLecturers(Long courseId) {
        ensureCourseExists(courseId);
        return courseLecturerRepository.findByCourseId(courseId);
    }

    public CourseEnrollment assignStudent(Long courseId, Long studentId, String enrollStatus) {
        ensureCourseExists(courseId);
        String normalizedStatus = normalizeEnrollStatus(enrollStatus);
        if (normalizedStatus == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid enrollStatus");
        }
        CourseEnrollment enrollment = CourseEnrollment.builder()
                .courseId(courseId)
                .studentId(studentId)
                .enrollStatus(normalizedStatus)
                .enrolledAt(LocalDateTime.now())
                .build();
        return courseEnrollmentRepository.save(enrollment);
    }

    public void unassignStudent(Long courseId, Long studentId) {
        ensureCourseExists(courseId);
        courseEnrollmentRepository.deleteById(new CourseEnrollmentId(courseId, studentId));
    }

    public List<CourseEnrollment> getStudents(Long courseId) {
        ensureCourseExists(courseId);
        return courseEnrollmentRepository.findByCourseId(courseId);
    }

    private void ensureCourseExists(Long courseId) {
        if (!courseRepository.existsById(courseId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Course not found");
        }
    }

    private String normalizeLecturerRole(String role) {
        if (role == null || role.isBlank()) {
            return LECTURER_ROLE_MAIN;
        }
        String normalized = role.trim().toUpperCase();
        if (LECTURER_ROLE_MAIN.equals(normalized) || LECTURER_ROLE_ASSIST.equals(normalized)) {
            return normalized;
        }
        return null;
    }

    private String normalizeEnrollStatus(String status) {
        if (status == null || status.isBlank()) {
            return ENROLL_STATUS_ENROLLED;
        }
        String normalized = status.trim().toUpperCase();
        if (ENROLL_STATUS_ENROLLED.equals(normalized)
                || ENROLL_STATUS_DROPPED.equals(normalized)
                || ENROLL_STATUS_COMPLETED.equals(normalized)) {
            return normalized;
        }
        return null;
    }
}
