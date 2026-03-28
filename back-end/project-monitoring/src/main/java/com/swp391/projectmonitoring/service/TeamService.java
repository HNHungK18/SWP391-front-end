package com.swp391.projectmonitoring.service;

import com.swp391.projectmonitoring.entity.Team;
import com.swp391.projectmonitoring.repository.TeamRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TeamService {

    private final TeamRepository teamRepository;

    public List<Team> getAllTeams() {
        return teamRepository.findAll();
    }

    public Team getTeamById(Long teamId) {
        return teamRepository.findById(teamId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Team not found"));
    }

    public Team createTeam(Team team) {
        team.setTeamId(null);
        return teamRepository.save(team);
    }

    public Team updateTeam(Long teamId, Team team) {
        Team existing = getTeamById(teamId);
        existing.setTeamName(team.getTeamName());
        existing.setCourseId(team.getCourseId());
        return teamRepository.save(existing);
    }

    public void deleteTeam(Long teamId) {
        Team existing = getTeamById(teamId);
        teamRepository.delete(existing);
    }
}
