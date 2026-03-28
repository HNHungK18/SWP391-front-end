package com.swp391.projectmonitoring.service;

import com.swp391.projectmonitoring.dto.RequirementResponse;
import com.swp391.projectmonitoring.entity.CourseLecturer;
import com.swp391.projectmonitoring.entity.Course;
import com.swp391.projectmonitoring.entity.GitHubCommit;
import com.swp391.projectmonitoring.entity.GitHubRepo;
import com.swp391.projectmonitoring.entity.JiraConfig;
import com.swp391.projectmonitoring.entity.ProgressReport;
import com.swp391.projectmonitoring.entity.Project;
import com.swp391.projectmonitoring.entity.Requirement;
import com.swp391.projectmonitoring.entity.SRSDocument;
import com.swp391.projectmonitoring.entity.Task;
import com.swp391.projectmonitoring.entity.Team;
import com.swp391.projectmonitoring.entity.TeamMember;
import com.swp391.projectmonitoring.entity.TeamMemberId;
import com.swp391.projectmonitoring.entity.User;
import com.swp391.projectmonitoring.repository.CourseLecturerRepository;
import com.swp391.projectmonitoring.repository.CourseRepository;
import com.swp391.projectmonitoring.repository.GitHubCommitRepository;
import com.swp391.projectmonitoring.repository.GitHubRepoRepository;
import com.swp391.projectmonitoring.repository.JiraConfigRepository;
import com.swp391.projectmonitoring.repository.ProgressReportRepository;
import com.swp391.projectmonitoring.repository.ProjectRepository;
import com.swp391.projectmonitoring.repository.RequirementRepository;
import com.swp391.projectmonitoring.repository.SRSDocumentRepository;
import com.swp391.projectmonitoring.repository.TaskRepository;
import com.swp391.projectmonitoring.repository.TeamMemberRepository;
import com.swp391.projectmonitoring.repository.TeamRepository;
import com.swp391.projectmonitoring.repository.UserRepository;
import com.swp391.projectmonitoring.util.RequirementValueMapper;
import com.swp391.projectmonitoring.util.TeamMemberValueMapper;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class LecturerService {

    private static final String TEAM_MEMBER_ACTIVE = "ACTIVE";
    private static final String TEAM_MEMBER_LEFT = "LEFT";
    private static final String ROLE_STUDENT = "STUDENT";
    private static final String ROLE_MEMBER = "MEMBER";
    private static final String ROLE_LEADER = "LEADER";

    private final CourseLecturerRepository courseLecturerRepository;
    private final CourseRepository courseRepository;
    private final TeamRepository teamRepository;
    private final TeamMemberRepository teamMemberRepository;
    private final UserRepository userRepository;
    private final ProjectRepository projectRepository;
    private final RequirementRepository requirementRepository;
    private final TaskRepository taskRepository;
    private final ProgressReportRepository progressReportRepository;
    private final SRSDocumentRepository srsDocumentRepository;
    private final GitHubRepoRepository gitHubRepoRepository;
    private final GitHubCommitRepository gitHubCommitRepository;
    private final JiraConfigRepository jiraConfigRepository;

    public List<Course> getCourses(Long lecturerId) {
        List<Long> courseIds = courseLecturerRepository
                .findByLecturerId(lecturerId)
                .stream()
                .map(CourseLecturer::getCourseId)
                .toList();
        return courseRepository.findAllById(courseIds);
    }

    public List<Team> getTeams(Long courseId) {
        return teamRepository.findByCourseId(courseId);
    }

    public Team createTeam(Team team) {
        team.setTeamId(null);
        if (team.getCreatedAt() == null) {
            team.setCreatedAt(LocalDateTime.now());
        }
        return teamRepository.save(team);
    }

    public Team updateTeam(Long teamId, Team team) {
        Team existing = teamRepository.findById(teamId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Team not found"));
        existing.setTeamName(team.getTeamName());
        existing.setCourseId(team.getCourseId());
        existing.setStatus(team.getStatus());
        return teamRepository.save(existing);
    }

    public void deleteTeam(Long teamId) {
        Team existing = teamRepository.findById(teamId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Team not found"));
        teamRepository.delete(existing);
    }

    public List<com.swp391.projectmonitoring.dto.MemberResponse> getMembers(Long teamId) {
        List<TeamMember> members = teamMemberRepository.findByTeamId(teamId);
        return members.stream()
                .map(this::toMemberResponse)
                .toList();
    }

    public Project getProject(Long teamId) {
        return projectRepository.findByTeamId(teamId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Project not found for team"));
    }

    public List<com.swp391.projectmonitoring.dto.MemberResponse> assignStudents(Long teamId, List<Long> studentIds) {
        Team team = teamRepository.findById(teamId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Team not found"));
        if (studentIds == null || studentIds.isEmpty()) {
            return getMembers(teamId);
        }

        List<Long> ids = new ArrayList<>(studentIds);
        List<User> users = userRepository.findAllById(ids);
        if (users.size() != ids.size()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Some students not found");
        }
        for (User user : users) {
            if (user.getRole() == null || !ROLE_STUDENT.equalsIgnoreCase(user.getRole())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "User is not a student: " + user.getUserId());
            }
            deactivateOtherTeams(user.getUserId(), teamId);
            TeamMemberId id = new TeamMemberId(team.getTeamId(), user.getUserId());
            TeamMember member = teamMemberRepository.findById(id).orElse(null);
            if (member == null) {
                member = TeamMember.builder()
                        .teamId(team.getTeamId())
                        .studentId(user.getUserId())
                        .memberRole(ROLE_MEMBER)
                        .status(TEAM_MEMBER_ACTIVE)
                        .joinedAt(LocalDateTime.now())
                        .build();
            } else {
                member.setStatus(TEAM_MEMBER_ACTIVE);
                if (member.getMemberRole() == null) {
                    member.setMemberRole(ROLE_MEMBER);
                }
                if (member.getJoinedAt() == null) {
                    member.setJoinedAt(LocalDateTime.now());
                }
            }
            teamMemberRepository.save(member);
        }
        return getMembers(teamId);
    }

    public List<com.swp391.projectmonitoring.dto.MemberResponse> assignLeader(Long teamId, Long studentId) {
        if (studentId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "studentId is required");
        }
        Team team = teamRepository.findById(teamId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Team not found"));
        User user = userRepository.findById(studentId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Student not found"));
        if (user.getRole() == null || !ROLE_STUDENT.equalsIgnoreCase(user.getRole())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "User is not a student");
        }

        deactivateOtherTeams(studentId, teamId);

        List<TeamMember> leaders = teamMemberRepository
                .findByTeamIdAndMemberRoleAndStatus(teamId, ROLE_LEADER, TEAM_MEMBER_ACTIVE);
        for (TeamMember leader : leaders) {
            if (!leader.getStudentId().equals(studentId)) {
                leader.setMemberRole(ROLE_MEMBER);
                teamMemberRepository.save(leader);
            }
        }

        TeamMemberId id = new TeamMemberId(team.getTeamId(), studentId);
        TeamMember member = teamMemberRepository.findById(id).orElse(null);
        if (member == null) {
            member = TeamMember.builder()
                    .teamId(team.getTeamId())
                    .studentId(studentId)
                    .memberRole(ROLE_LEADER)
                    .status(TEAM_MEMBER_ACTIVE)
                    .joinedAt(LocalDateTime.now())
                    .build();
        } else {
            member.setMemberRole(ROLE_LEADER);
            member.setStatus(TEAM_MEMBER_ACTIVE);
            if (member.getJoinedAt() == null) {
                member.setJoinedAt(LocalDateTime.now());
            }
        }
        teamMemberRepository.save(member);
        return getMembers(teamId);
    }

    public Project assignProject(Long teamId, Long projectId) {
        if (projectId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "projectId is required");
        }
        teamRepository.findById(teamId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Team not found"));
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Project not found"));
        project.setTeamId(teamId);
        return projectRepository.save(project);
    }

    public void removeMember(Long teamId, Long studentId) {
        if (studentId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "studentId is required");
        }
        TeamMemberId id = new TeamMemberId(teamId, studentId);
        TeamMember member = teamMemberRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Member not found"));
        member.setStatus(TEAM_MEMBER_LEFT);
        member.setMemberRole(ROLE_MEMBER);
        teamMemberRepository.save(member);
    }

    public com.swp391.projectmonitoring.dto.MemberResponse updateMember(Long teamId,
                                                                         Long studentId,
                                                                         String status,
                                                                         String memberRole) {
        TeamMemberId id = new TeamMemberId(teamId, studentId);
        TeamMember member = teamMemberRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Member not found"));

        if (memberRole != null && !memberRole.isBlank()) {
            String normalizedRole = memberRole.toUpperCase();
            if (ROLE_LEADER.equals(normalizedRole)) {
                List<TeamMember> leaders = teamMemberRepository
                        .findByTeamIdAndMemberRoleAndStatus(teamId, ROLE_LEADER, TEAM_MEMBER_ACTIVE);
                for (TeamMember leader : leaders) {
                    if (!leader.getStudentId().equals(studentId)) {
                        leader.setMemberRole(ROLE_MEMBER);
                        teamMemberRepository.save(leader);
                    }
                }
                member.setMemberRole(ROLE_LEADER);
                member.setStatus(TEAM_MEMBER_ACTIVE);
            } else if (ROLE_MEMBER.equals(normalizedRole)) {
                member.setMemberRole(ROLE_MEMBER);
            }
        }

        if (status != null && !status.isBlank()) {
            String normalized = TeamMemberValueMapper.normalizeStatusForDb(status);
            if (normalized == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid member status");
            }
            member.setStatus(normalized);
        }
        if (member.getJoinedAt() == null) {
            member.setJoinedAt(LocalDateTime.now());
        }
        teamMemberRepository.save(member);
        return toMemberResponse(member);
    }

        public List<RequirementResponse> getRequirements(Long projectId) {
        List<Requirement> requirements = requirementRepository.findByProjectId(projectId);
        List<Long> creatorIds = requirements.stream()
            .map(Requirement::getCreatedByUserId)
            .filter(id -> id != null)
            .distinct()
            .toList();
        Map<Long, String> userNamesById = userRepository.findAllById(creatorIds).stream()
            .collect(java.util.stream.Collectors.toMap(User::getUserId, User::getFullName));

        return requirements.stream()
            .map(requirement -> RequirementResponse.builder()
                .requirementId(requirement.getRequirementId())
                .projectId(requirement.getProjectId())
                .title(requirement.getTitle())
                .description(requirement.getDescription())
                .priority(RequirementValueMapper.denormalizePriorityForUi(requirement.getPriority()))
                .status(RequirementValueMapper.denormalizeStatusForUi(requirement.getStatus()))
                .createdByUserId(requirement.getCreatedByUserId())
                .createdByUserName(userNamesById.get(requirement.getCreatedByUserId()))
                .createdAt(requirement.getCreatedAt())
                .build())
            .toList();
    }

    public List<Task> getTasks(Long projectId) {
        return taskRepository.findByProjectId(projectId);
    }

    public List<ProgressReport> getProgressReports(Long projectId) {
        return progressReportRepository.findByProjectId(projectId);
    }

    public List<SRSDocument> getSRSDocuments(Long projectId) {
        return srsDocumentRepository.findByProjectId(projectId);
    }

    public SRSDocument commentOnSRS(Long srsId, String comment, BigDecimal score) {
        SRSDocument srs = srsDocumentRepository.findById(srsId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "SRS document not found"));
        srs.setLecturerComment(comment);
        srs.setScore(score);
        return srsDocumentRepository.save(srs);
    }

    public List<GitHubCommit> getCommits(Long projectId) {
        GitHubRepo repo = gitHubRepoRepository.findByProjectId(projectId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "GitHub repo not found for project"));
        return gitHubCommitRepository.findByRepoId(repo.getRepoId());
    }

    public JiraConfig getJiraConfig(Long projectId) {
        return jiraConfigRepository.findByProjectId(projectId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Jira config not found for project"));
    }

    private void deactivateOtherTeams(Long studentId, Long targetTeamId) {
        List<TeamMember> actives = teamMemberRepository.findByStudentIdAndStatus(studentId, TEAM_MEMBER_ACTIVE);
        for (TeamMember member : actives) {
            if (!member.getTeamId().equals(targetTeamId)) {
                member.setStatus(TEAM_MEMBER_LEFT);
                member.setMemberRole(ROLE_MEMBER);
                teamMemberRepository.save(member);
            }
        }
    }

    private com.swp391.projectmonitoring.dto.MemberResponse toMemberResponse(TeamMember member) {
        User user = userRepository.findById(member.getStudentId()).orElse(null);
        return com.swp391.projectmonitoring.dto.MemberResponse.builder()
                .userId(member.getStudentId())
                .email(user == null ? null : user.getEmail())
                .fullName(user == null ? null : user.getFullName())
                .role(user == null ? null : user.getRole())
                .status(TeamMemberValueMapper.denormalizeStatusForUi(member.getStatus()))
                .memberRole(member.getMemberRole())
                .build();
    }
}
