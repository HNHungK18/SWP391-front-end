package com.swp391.projectmonitoring.controller;

import com.swp391.projectmonitoring.dto.LecturerProfileRequest;
import com.swp391.projectmonitoring.dto.LecturerProfileResponse;
import com.swp391.projectmonitoring.entity.LecturerProfile;
import com.swp391.projectmonitoring.service.LecturerProfileService;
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
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/lecturers")
@RequiredArgsConstructor
public class LecturerProfileController {

    private final LecturerProfileService lecturerProfileService;

    @GetMapping
    public List<LecturerProfileResponse> getLecturers() {
        return lecturerProfileService.getAll()
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @GetMapping("/{lecturerId}")
    public LecturerProfileResponse getLecturer(@PathVariable Long lecturerId) {
        return toResponse(lecturerProfileService.getById(lecturerId));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LecturerProfileResponse createLecturer(@RequestBody LecturerProfileRequest request) {
        LecturerProfile profile = LecturerProfile.builder()
                .lecturerId(request.getLecturerId())
                .lecturerCode(request.getLecturerCode())
                .department(request.getDepartment())
                .build();
        return toResponse(lecturerProfileService.create(profile));
    }

    @PutMapping("/{lecturerId}")
    public LecturerProfileResponse updateLecturer(@PathVariable Long lecturerId, @RequestBody LecturerProfileRequest request) {
        LecturerProfile profile = LecturerProfile.builder()
                .lecturerCode(request.getLecturerCode())
                .department(request.getDepartment())
                .build();
        return toResponse(lecturerProfileService.update(lecturerId, profile));
    }

    private LecturerProfileResponse toResponse(LecturerProfile profile) {
        return LecturerProfileResponse.builder()
                .lecturerId(profile.getLecturerId())
                .lecturerCode(profile.getLecturerCode())
                .department(profile.getDepartment())
                .build();
    }
}
