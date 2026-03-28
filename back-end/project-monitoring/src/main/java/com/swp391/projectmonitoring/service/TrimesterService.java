package com.swp391.projectmonitoring.service;

import com.swp391.projectmonitoring.entity.Trimester;
import com.swp391.projectmonitoring.repository.TrimesterRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class TrimesterService {

    private final TrimesterRepository trimesterRepository;

    public List<Trimester> getAllTrimesters() {
        return trimesterRepository.findAll();
    }

    public Trimester getTrimesterById(Long trimesterId) {
        return trimesterRepository.findById(trimesterId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Trimester not found"));
    }

    public Trimester createTrimester(Trimester trimester) {
        trimester.setTrimesterId(null);
        if (trimester.getCreatedAt() == null) {
            trimester.setCreatedAt(java.time.LocalDateTime.now());
        }
        return trimesterRepository.save(trimester);
    }

    public Trimester updateTrimester(Long trimesterId, Trimester trimester) {
        Trimester existing = getTrimesterById(trimesterId);
        existing.setName(trimester.getName());
        existing.setStartDate(trimester.getStartDate());
        existing.setEndDate(trimester.getEndDate());
        existing.setStatus(trimester.getStatus());
        return trimesterRepository.save(existing);
    }

    public void deleteTrimester(Long trimesterId) {
        Trimester existing = getTrimesterById(trimesterId);
        trimesterRepository.delete(existing);
    }
}
