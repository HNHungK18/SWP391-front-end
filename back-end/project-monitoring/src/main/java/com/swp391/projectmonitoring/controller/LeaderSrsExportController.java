package com.swp391.projectmonitoring.controller;

import com.swp391.projectmonitoring.entity.Project;
import com.swp391.projectmonitoring.entity.Team;
import com.swp391.projectmonitoring.service.SrsExportService;
import com.swp391.projectmonitoring.service.TeamLeaderService;
import jakarta.servlet.http.HttpSession;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/leader/projects")
@RequiredArgsConstructor
public class LeaderSrsExportController {

    private static final String SESSION_USER_ID = "USER_ID";

    private final TeamLeaderService teamLeaderService;
    private final SrsExportService srsExportService;

    @GetMapping("/{projectId}/srs/export")
    public ResponseEntity<byte[]> exportSrs(@PathVariable Long projectId, HttpSession session) {
        Long userId = getSessionUserId(session);
        ensureLeaderProject(userId, projectId);

        byte[] content = srsExportService.exportProjectAsExcel(projectId);
        String fileName = "srs-export-project-" + projectId + "-" + LocalDateTime.now().toString().replace(':', '-') + ".xls";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType("application/vnd.ms-excel"));
        headers.set(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"");

        return new ResponseEntity<>(content, headers, HttpStatus.OK);
    }

    private void ensureLeaderProject(Long userId, Long projectId) {
        Team team = teamLeaderService.getLeaderTeam(userId);
        Project project = teamLeaderService.getAssignedProject(team.getTeamId());
        if (!project.getProjectId().equals(projectId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Not allowed for this project");
        }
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

