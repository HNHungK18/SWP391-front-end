package com.swp391.projectmonitoring.controller;

import com.swp391.projectmonitoring.dto.ContributionDashboardResponse;
import com.swp391.projectmonitoring.dto.StudentContributionResponse;
import com.swp391.projectmonitoring.dto.TeamPerformanceResponse;
import com.swp391.projectmonitoring.service.LecturerAnalyticsService;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/lecturer/analytics")
@RequiredArgsConstructor
public class LecturerAnalyticsController {

    private final LecturerAnalyticsService lecturerAnalyticsService;

    @GetMapping("/teams/{teamId}/contributions")
    public List<StudentContributionResponse> getTeamContributions(
            @PathVariable Long teamId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to) {
        return lecturerAnalyticsService.getTeamContributions(teamId, from, to);
    }

    @GetMapping("/contributions")
    public ContributionDashboardResponse getContributionDashboard(
            @RequestParam(required = false) Long courseId,
            @RequestParam(required = false) Long projectId,
            @RequestParam(required = false) Long teamId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to) {
        return lecturerAnalyticsService.getContributionDashboard(courseId, projectId, teamId, from, to);
    }

    @GetMapping("/courses/{courseId}/team-performance")
    public List<TeamPerformanceResponse> compareTeamPerformance(
            @PathVariable Long courseId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to) {
        return lecturerAnalyticsService.compareTeamPerformance(courseId, from, to);
    }
}
