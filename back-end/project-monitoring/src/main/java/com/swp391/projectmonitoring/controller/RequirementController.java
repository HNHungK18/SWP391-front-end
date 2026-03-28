package com.swp391.projectmonitoring.controller;

import com.swp391.projectmonitoring.dto.RequirementRequest;
import com.swp391.projectmonitoring.dto.RequirementResponse;
import com.swp391.projectmonitoring.entity.Requirement;
import com.swp391.projectmonitoring.service.RequirementService;
import com.swp391.projectmonitoring.util.RequirementValueMapper;
import jakarta.servlet.http.HttpSession;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/leader/requirements")
@RequiredArgsConstructor
public class RequirementController {

    private static final String SESSION_USER_ID = "USER_ID";

    private final RequirementService requirementService;

    @GetMapping
    public List<RequirementResponse> getRequirements(@RequestParam(required = false) Long projectId) {
        return requirementService.getRequirements(projectId)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @GetMapping("/{requirementId}")
    public RequirementResponse getRequirement(@PathVariable Long requirementId) {
        return toResponse(requirementService.getRequirement(requirementId));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RequirementResponse createRequirement(@RequestBody RequirementRequest request, HttpSession session) {
        Long userId = getSessionUserId(session);
        Requirement requirement = Requirement.builder()
                .projectId(request.getProjectId())
                .title(request.getTitle())
                .description(request.getDescription())
                .priority(request.getPriority())
                .status(request.getStatus())
                .build();
        return toResponse(requirementService.createRequirement(requirement, userId));
    }

    @PutMapping("/{requirementId}")
    public RequirementResponse updateRequirement(@PathVariable Long requirementId, @RequestBody RequirementRequest request) {
        Requirement requirement = Requirement.builder()
                .projectId(request.getProjectId())
                .title(request.getTitle())
                .description(request.getDescription())
                .priority(request.getPriority())
                .status(request.getStatus())
                .build();
        return toResponse(requirementService.updateRequirement(requirementId, requirement));
    }

    @DeleteMapping("/{requirementId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteRequirement(@PathVariable Long requirementId) {
        requirementService.deleteRequirement(requirementId);
    }

    private RequirementResponse toResponse(Requirement requirement) {
        return RequirementResponse.builder()
                .requirementId(requirement.getRequirementId())
                .projectId(requirement.getProjectId())
                .title(requirement.getTitle())
                .description(requirement.getDescription())
                .priority(RequirementValueMapper.denormalizePriorityForUi(requirement.getPriority()))
                .status(RequirementValueMapper.denormalizeStatusForUi(requirement.getStatus()))
                .createdByUserId(requirement.getCreatedByUserId())
                .createdAt(requirement.getCreatedAt())
                .build();
    }

    private Long getSessionUserId(HttpSession session) {
        Object value = session.getAttribute(SESSION_USER_ID);
        if (value == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Not logged in");
        }
        if (value instanceof Long id) {
            return id;
        }
        if (value instanceof Integer id) {
            return id.longValue();
        }
        throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid session");
    }
}
