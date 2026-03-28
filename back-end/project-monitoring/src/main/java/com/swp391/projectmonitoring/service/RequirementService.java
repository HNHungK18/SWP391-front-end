package com.swp391.projectmonitoring.service;

import com.swp391.projectmonitoring.entity.Requirement;
import com.swp391.projectmonitoring.repository.RequirementRepository;
import com.swp391.projectmonitoring.util.RequirementValueMapper;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class RequirementService {

    private static final String DEFAULT_STATUS = "OPEN";
    private static final String DEFAULT_PRIORITY = "MED";

    private final RequirementRepository requirementRepository;

    public List<Requirement> getRequirements(Long projectId) {
        if (projectId == null) {
            return requirementRepository.findAll();
        }
        return requirementRepository.findByProjectId(projectId);
    }

    public Requirement getRequirement(Long requirementId) {
        return requirementRepository.findById(requirementId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Requirement not found"));
    }

    public Requirement createRequirement(Requirement requirement, Long createdByUserId) {
        requirement.setRequirementId(null);
        requirement.setCreatedByUserId(createdByUserId);
        requirement.setStatus(RequirementValueMapper.normalizeStatusForDb(
                requirement.getStatus() == null ? DEFAULT_STATUS : requirement.getStatus()));
        requirement.setPriority(RequirementValueMapper.normalizePriorityForDb(
                requirement.getPriority() == null ? DEFAULT_PRIORITY : requirement.getPriority()));
        if (requirement.getCreatedAt() == null) {
            requirement.setCreatedAt(LocalDateTime.now());
        }
        return requirementRepository.save(requirement);
    }

    public Requirement updateRequirement(Long requirementId, Requirement request) {
        Requirement existing = getRequirement(requirementId);
        existing.setProjectId(request.getProjectId());
        existing.setTitle(request.getTitle());
        existing.setDescription(request.getDescription());
        if (request.getPriority() != null && !request.getPriority().isBlank()) {
            existing.setPriority(RequirementValueMapper.normalizePriorityForDb(request.getPriority()));
        }
        if (request.getStatus() != null && !request.getStatus().isBlank()) {
            existing.setStatus(RequirementValueMapper.normalizeStatusForDb(request.getStatus()));
        }
        return requirementRepository.save(existing);
    }

    public void deleteRequirement(Long requirementId) {
        Requirement existing = getRequirement(requirementId);
        requirementRepository.delete(existing);
    }
}
