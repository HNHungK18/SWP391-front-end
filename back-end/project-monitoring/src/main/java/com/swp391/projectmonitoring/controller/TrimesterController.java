package com.swp391.projectmonitoring.controller;

import com.swp391.projectmonitoring.dto.TrimesterRequest;
import com.swp391.projectmonitoring.dto.TrimesterResponse;
import com.swp391.projectmonitoring.entity.Trimester;
import com.swp391.projectmonitoring.service.TrimesterService;
import java.util.List;
import java.util.stream.Collectors;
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
@RequestMapping("/api/admin/trimesters")
@RequiredArgsConstructor
public class TrimesterController {

    private final TrimesterService trimesterService;

    @GetMapping
    public List<TrimesterResponse> getAllTrimesters() {
        return trimesterService.getAllTrimesters()
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @GetMapping("/{trimesterId}")
    public TrimesterResponse getTrimesterById(@PathVariable Long trimesterId) {
        return toResponse(trimesterService.getTrimesterById(trimesterId));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TrimesterResponse createTrimester(@RequestBody TrimesterRequest request) {
        Trimester trimester = Trimester.builder()
                .name(request.getName())
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .status(request.getStatus())
                .build();
        return toResponse(trimesterService.createTrimester(trimester));
    }

    @PutMapping("/{trimesterId}")
    public TrimesterResponse updateTrimester(@PathVariable Long trimesterId, @RequestBody TrimesterRequest request) {
        Trimester trimester = Trimester.builder()
                .name(request.getName())
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .status(request.getStatus())
                .build();
        return toResponse(trimesterService.updateTrimester(trimesterId, trimester));
    }

    @DeleteMapping("/{trimesterId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteTrimester(@PathVariable Long trimesterId) {
        trimesterService.deleteTrimester(trimesterId);
    }

    private TrimesterResponse toResponse(Trimester trimester) {
        return TrimesterResponse.builder()
                .trimesterId(trimester.getTrimesterId())
                .name(trimester.getName())
                .startDate(trimester.getStartDate())
                .endDate(trimester.getEndDate())
                .status(trimester.getStatus())
                .createdAt(trimester.getCreatedAt())
                .build();
    }
}
