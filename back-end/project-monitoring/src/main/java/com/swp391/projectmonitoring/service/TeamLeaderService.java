package com.swp391.projectmonitoring.service;

import com.swp391.projectmonitoring.dto.TeamMemberResponse;
import com.swp391.projectmonitoring.entity.Project;
import com.swp391.projectmonitoring.entity.Team;
import com.swp391.projectmonitoring.entity.TeamMember;
import com.swp391.projectmonitoring.entity.User;
import com.swp391.projectmonitoring.repository.ProjectRepository;
import com.swp391.projectmonitoring.repository.TeamMemberRepository;
import com.swp391.projectmonitoring.repository.TeamRepository;
import com.swp391.projectmonitoring.repository.UserRepository;
import com.swp391.projectmonitoring.util.TeamMemberValueMapper;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class TeamLeaderService {

    private static final String STATUS_ACTIVE = "ACTIVE";
    private static final String MEMBER_ROLE_LEADER = "LEADER";

    private final TeamRepository teamRepository;
    private final TeamMemberRepository teamMemberRepository;
    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;

    public Team getLeaderTeam(Long userId) {
        TeamMember leader = teamMemberRepository
                .findFirstByStudentIdAndStatusAndMemberRoleOrderByJoinedAtDesc(
                        userId, STATUS_ACTIVE, MEMBER_ROLE_LEADER)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN, "Not a team leader"));
        return teamRepository.findById(leader.getTeamId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Team not found"));
    }

    public List<TeamMemberResponse> getTeamMembers(Long teamId) {
        return teamMemberRepository.findByTeamId(teamId)
                .stream()
                .map(this::toMemberResponse)
                .collect(Collectors.toList());
    }

    public Project getAssignedProject(Long teamId) {
        return projectRepository.findByTeamId(teamId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Project not assigned"));
    }

    private TeamMemberResponse toMemberResponse(TeamMember member) {
        Optional<User> user = userRepository.findById(member.getStudentId());
        return TeamMemberResponse.builder()
                .studentId(member.getStudentId())
                .fullName(user.map(User::getFullName).orElse(null))
                .email(user.map(User::getEmail).orElse(null))
                .memberRole(member.getMemberRole())
                .status(TeamMemberValueMapper.denormalizeStatusForUi(member.getStatus()))
                .build();
    }
}
