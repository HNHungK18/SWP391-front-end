package com.swp391.projectmonitoring.controller;

import com.swp391.projectmonitoring.dto.StudentProfileRequest;
import com.swp391.projectmonitoring.dto.StudentProfileResponse;
import com.swp391.projectmonitoring.entity.StudentProfile;
import com.swp391.projectmonitoring.service.StudentProfileService;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/students")
@RequiredArgsConstructor
public class StudentProfileController {

    private final StudentProfileService studentProfileService;

    @GetMapping
    public List<StudentProfileResponse> getStudents(@RequestParam(required = false) String studentCode) {
        return studentProfileService.getAll(studentCode)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @GetMapping("/{studentId}")
    public StudentProfileResponse getStudent(@PathVariable Long studentId) {
        return toResponse(studentProfileService.getById(studentId));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public StudentProfileResponse createStudent(@RequestBody StudentProfileRequest request) {
        StudentProfile profile = StudentProfile.builder()
                .studentId(request.getStudentId())
                .studentCode(request.getStudentCode())
                .major(request.getMajor())
                .campus(request.getCampus())
                .build();
        return toResponse(studentProfileService.create(profile));
    }

    @PutMapping("/{studentId}")
    public StudentProfileResponse updateStudent(@PathVariable Long studentId, @RequestBody StudentProfileRequest request) {
        StudentProfile profile = StudentProfile.builder()
                .studentCode(request.getStudentCode())
                .major(request.getMajor())
                .campus(request.getCampus())
                .build();
        return toResponse(studentProfileService.update(studentId, profile));
    }

    private StudentProfileResponse toResponse(StudentProfile profile) {
        return StudentProfileResponse.builder()
                .studentId(profile.getStudentId())
                .studentCode(profile.getStudentCode())
                .major(profile.getMajor())
                .campus(profile.getCampus())
                .build();
    }
}
