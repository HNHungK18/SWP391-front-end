package com.swp391.projectmonitoring.controller;

import com.swp391.projectmonitoring.dto.TeamMemberResponse;
import com.swp391.projectmonitoring.entity.Project;
import com.swp391.projectmonitoring.entity.Team;
import com.swp391.projectmonitoring.service.TeamLeaderService;
import jakarta.servlet.http.HttpSession;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/leader")
@RequiredArgsConstructor
public class TeamLeaderController {

    private static final String SESSION_USER_ID = "USER_ID";

    private final TeamLeaderService teamLeaderService;

    @GetMapping("/team")
    public Team getTeam(HttpSession session) {
        Long userId = getSessionUserId(session);
        return teamLeaderService.getLeaderTeam(userId);
    }

    @GetMapping("/team/members")
    public List<TeamMemberResponse> getTeamMembers(HttpSession session) {
        Long userId = getSessionUserId(session);
        Team team = teamLeaderService.getLeaderTeam(userId);
        return teamLeaderService.getTeamMembers(team.getTeamId());
    }

    @GetMapping("/team/project")
    public Project getAssignedProject(HttpSession session) {
        Long userId = getSessionUserId(session);
        Team team = teamLeaderService.getLeaderTeam(userId);
        return teamLeaderService.getAssignedProject(team.getTeamId());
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
