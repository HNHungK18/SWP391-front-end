package com.swp391.projectmonitoring.controller;

import com.swp391.projectmonitoring.dto.AssignLecturerRequest;
import com.swp391.projectmonitoring.dto.AssignStudentRequest;
import com.swp391.projectmonitoring.dto.UpdateLecturerAssignmentRequest;
import com.swp391.projectmonitoring.entity.CourseEnrollment;
import com.swp391.projectmonitoring.entity.CourseLecturer;
import com.swp391.projectmonitoring.service.CourseAssignmentService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/courses/{courseId}")
@RequiredArgsConstructor
public class CourseAssignmentController {

    private final CourseAssignmentService courseAssignmentService;

    @GetMapping("/lecturers")
    public List<CourseLecturer> getLecturers(@PathVariable Long courseId) {
        return courseAssignmentService.getLecturers(courseId);
    }

    @PostMapping("/lecturers")
    @ResponseStatus(HttpStatus.CREATED)
    public CourseLecturer assignLecturer(@PathVariable Long courseId, @RequestBody AssignLecturerRequest request) {
        return courseAssignmentService.assignLecturer(courseId, request.getLecturerId(), request.getRoleInCourse());
    }

    @PutMapping("/lecturers/{lecturerId}")
    public CourseLecturer updateLecturerAssignment(
            @PathVariable Long courseId,
            @PathVariable Long lecturerId,
            @RequestBody UpdateLecturerAssignmentRequest request
    ) {
        return courseAssignmentService.updateLecturerAssignment(courseId, lecturerId, request.getRoleInCourse());
    }

    @DeleteMapping("/lecturers/{lecturerId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void unassignLecturer(@PathVariable Long courseId, @PathVariable Long lecturerId) {
        courseAssignmentService.unassignLecturer(courseId, lecturerId);
    }

    @GetMapping("/students")
    public List<CourseEnrollment> getStudents(@PathVariable Long courseId) {
        return courseAssignmentService.getStudents(courseId);
    }

    @PostMapping("/students")
    @ResponseStatus(HttpStatus.CREATED)
    public CourseEnrollment assignStudent(@PathVariable Long courseId, @RequestBody AssignStudentRequest request) {
        return courseAssignmentService.assignStudent(courseId, request.getStudentId(), request.getEnrollStatus());
    }

    @DeleteMapping("/students/{studentId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void unassignStudent(@PathVariable Long courseId, @PathVariable Long studentId) {
        courseAssignmentService.unassignStudent(courseId, studentId);
    }
}
