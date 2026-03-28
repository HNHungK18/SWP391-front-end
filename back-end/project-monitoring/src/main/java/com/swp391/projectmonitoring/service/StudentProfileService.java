package com.swp391.projectmonitoring.service;

import com.swp391.projectmonitoring.entity.StudentProfile;
import com.swp391.projectmonitoring.repository.StudentProfileRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class StudentProfileService {

    private final StudentProfileRepository studentProfileRepository;

    public List<StudentProfile> getAll(String studentCode) {
        if (studentCode == null || studentCode.isBlank()) {
            return studentProfileRepository.findAll();
        }
        return studentProfileRepository.findByStudentCodeContainingIgnoreCase(studentCode);
    }

    public StudentProfile getById(Long studentId) {
        return studentProfileRepository.findById(studentId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Student profile not found"));
    }

    public StudentProfile create(StudentProfile profile) {
        if (profile.getStudentId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "studentId is required");
        }
        if (studentProfileRepository.existsById(profile.getStudentId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Student profile already exists");
        }
        if (profile.getStudentCode() == null || profile.getStudentCode().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "studentCode is required");
        }
        if (!profile.getStudentCode().matches("^SE\\d{6}$")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "studentCode must match format SE######");
        }
        return studentProfileRepository.save(profile);
    }

    public StudentProfile update(Long studentId, StudentProfile request) {
        StudentProfile existing = getById(studentId);
        if (request.getStudentCode() != null && !request.getStudentCode().isBlank()) {
            if (!request.getStudentCode().matches("^SE\\d{6}$")) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "studentCode must match format SE######");
            }
            existing.setStudentCode(request.getStudentCode());
        }
        if (request.getMajor() != null) {
            existing.setMajor(request.getMajor());
        }
        if (request.getCampus() != null) {
            existing.setCampus(request.getCampus());
        }
        return studentProfileRepository.save(existing);
    }
}
