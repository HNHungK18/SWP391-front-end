package com.swp391.projectmonitoring.service;

import com.swp391.projectmonitoring.entity.LecturerProfile;
import com.swp391.projectmonitoring.repository.LecturerProfileRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class LecturerProfileService {

    private final LecturerProfileRepository lecturerProfileRepository;

    public List<LecturerProfile> getAll() {
        return lecturerProfileRepository.findAll();
    }

    public LecturerProfile getById(Long lecturerId) {
        return lecturerProfileRepository.findById(lecturerId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Lecturer profile not found"));
    }

    public LecturerProfile create(LecturerProfile profile) {
        if (profile.getLecturerId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "lecturerId is required");
        }
        if (lecturerProfileRepository.existsById(profile.getLecturerId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Lecturer profile already exists");
        }
        return lecturerProfileRepository.save(profile);
    }

    public LecturerProfile update(Long lecturerId, LecturerProfile request) {
        LecturerProfile existing = getById(lecturerId);
        if (request.getLecturerCode() != null) {
            existing.setLecturerCode(request.getLecturerCode());
        }
        if (request.getDepartment() != null) {
            existing.setDepartment(request.getDepartment());
        }
        return lecturerProfileRepository.save(existing);
    }
}
