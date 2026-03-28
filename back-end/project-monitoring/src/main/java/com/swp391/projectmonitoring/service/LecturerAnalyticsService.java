package com.swp391.projectmonitoring.service;

import com.swp391.projectmonitoring.dto.ContributionDashboardResponse;
import com.swp391.projectmonitoring.dto.StudentContributionResponse;
import com.swp391.projectmonitoring.dto.TeamPerformanceResponse;
import com.swp391.projectmonitoring.entity.GitHubCommit;
import com.swp391.projectmonitoring.entity.GitHubRepo;
import com.swp391.projectmonitoring.entity.Project;
import com.swp391.projectmonitoring.entity.Task;
import com.swp391.projectmonitoring.entity.Team;
import com.swp391.projectmonitoring.entity.TeamMember;
import com.swp391.projectmonitoring.entity.User;
import com.swp391.projectmonitoring.repository.GitHubCommitRepository;
import com.swp391.projectmonitoring.repository.GitHubRepoRepository;
import com.swp391.projectmonitoring.repository.ProjectRepository;
import com.swp391.projectmonitoring.repository.TaskRepository;
import com.swp391.projectmonitoring.repository.TeamMemberRepository;
import com.swp391.projectmonitoring.repository.TeamRepository;
import com.swp391.projectmonitoring.repository.UserRepository;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class LecturerAnalyticsService {

    private static final String STATUS_DONE = "DONE";

    private final TeamRepository teamRepository;
    private final TeamMemberRepository teamMemberRepository;
    private final ProjectRepository projectRepository;
    private final TaskRepository taskRepository;
    private final GitHubRepoRepository gitHubRepoRepository;
    private final GitHubCommitRepository gitHubCommitRepository;
    private final UserRepository userRepository;

    public List<StudentContributionResponse> getTeamContributions(Long teamId,
                                                                   LocalDateTime from,
                                                                   LocalDateTime to) {
        Project project = projectRepository.findByTeamId(teamId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Project not assigned"));

        List<Task> tasks = taskRepository.findByProjectId(project.getProjectId());
        tasks = filterTasksByDate(tasks, from, to);

        Map<Long, Long> completedTasksByStudent = new HashMap<>();
        for (Task task : tasks) {
            if (task.getAssigneeStudentId() == null) {
                continue;
            }
            if (!STATUS_DONE.equalsIgnoreCase(task.getStatus())) {
                continue;
            }
            completedTasksByStudent.put(task.getAssigneeStudentId(),
                    completedTasksByStudent.getOrDefault(task.getAssigneeStudentId(), 0L) + 1);
        }

        Map<Long, Long> commitsByStudent = loadCommitsByStudent(project.getProjectId(), from, to);

        List<TeamMember> members = teamMemberRepository.findByTeamId(teamId);
        List<StudentContributionResponse> result = new ArrayList<>();
        long totalScore = 0;
        for (TeamMember member : members) {
            Long studentId = member.getStudentId();
            Optional<User> user = userRepository.findById(studentId);
            long taskCount = completedTasksByStudent.getOrDefault(studentId, 0L);
            long commitCount = commitsByStudent.getOrDefault(studentId, 0L);
            long score = taskCount + commitCount;
            totalScore += score;
            result.add(StudentContributionResponse.builder()
                    .studentId(studentId)
                    .fullName(user.map(User::getFullName).orElse(null))
                    .email(user.map(User::getEmail).orElse(null))
                    .completedTasks(taskCount)
                    .commitCount(commitCount)
                    .contributionScore(score)
                    .build());
        }
        applyContributionPercent(result, totalScore);
        return result;
    }

    public ContributionDashboardResponse getContributionDashboard(Long courseId,
                                                                   Long projectId,
                                                                   Long teamId,
                                                                   LocalDateTime from,
                                                                   LocalDateTime to) {
        List<Long> teamIds = resolveTeamIds(courseId, projectId, teamId);
        Map<Long, StudentContributionResponse> byStudent = new HashMap<>();
        long totalTasks = 0;
        long totalCommits = 0;

        for (Long id : teamIds) {
            List<StudentContributionResponse> contributions = getTeamContributions(id, from, to);
            for (StudentContributionResponse item : contributions) {
                StudentContributionResponse existing = byStudent.get(item.getStudentId());
                if (existing == null) {
                    byStudent.put(item.getStudentId(), item);
                } else {
                    long mergedTasks = existing.getCompletedTasks() + item.getCompletedTasks();
                    long mergedCommits = existing.getCommitCount() + item.getCommitCount();
                    existing.setCompletedTasks(mergedTasks);
                    existing.setCommitCount(mergedCommits);
                    existing.setContributionScore(mergedTasks + mergedCommits);
                }
                totalTasks += item.getCompletedTasks();
                totalCommits += item.getCommitCount();
            }
        }

        long totalScore = totalTasks + totalCommits;
        List<StudentContributionResponse> contributions = new ArrayList<>(byStudent.values());
        applyContributionPercent(contributions, totalScore);

        return ContributionDashboardResponse.builder()
                .contributions(contributions)
                .totalCompletedTasks(totalTasks)
                .totalCommits(totalCommits)
                .build();
    }

    public List<TeamPerformanceResponse> compareTeamPerformance(Long courseId,
                                                                LocalDateTime from,
                                                                LocalDateTime to) {
        List<Team> teams = teamRepository.findByCourseId(courseId);
        List<TeamPerformanceResponse> result = new ArrayList<>();
        for (Team team : teams) {
            Project project = projectRepository.findByTeamId(team.getTeamId()).orElse(null);
            if (project == null) {
                continue;
            }
            List<Task> tasks = taskRepository.findByProjectId(project.getProjectId());
            tasks = filterTasksByDate(tasks, from, to);

            long totalTasks = tasks.size();
            long completedTasks = tasks.stream()
                    .filter(task -> STATUS_DONE.equalsIgnoreCase(task.getStatus()))
                    .count();

            long commitCount = loadCommitsByStudent(project.getProjectId(), from, to)
                    .values()
                    .stream()
                    .mapToLong(Long::longValue)
                    .sum();

            int progress = totalTasks == 0 ? 0 : (int) Math.round((completedTasks * 100.0) / totalTasks);
            result.add(TeamPerformanceResponse.builder()
                    .teamId(team.getTeamId())
                    .teamName(team.getTeamName())
                    .projectId(project.getProjectId())
                    .completedTasks(completedTasks)
                    .totalTasks(totalTasks)
                    .commitCount(commitCount)
                    .progressPercent(progress)
                    .build());
        }
        return result;
    }

    private List<Long> resolveTeamIds(Long courseId, Long projectId, Long teamId) {
        if (teamId != null) {
            return List.of(teamId);
        }
        if (projectId != null) {
            return projectRepository.findById(projectId)
                    .map(project -> List.of(project.getTeamId()))
                    .orElse(List.of());
        }
        if (courseId != null) {
            return teamRepository.findByCourseId(courseId).stream()
                    .map(Team::getTeamId)
                    .toList();
        }
        return List.of();
    }

    private Map<Long, Long> loadCommitsByStudent(Long projectId,
                                                 LocalDateTime from,
                                                 LocalDateTime to) {
        GitHubRepo repo = gitHubRepoRepository.findByProjectId(projectId).orElse(null);
        if (repo == null) {
            return Map.of();
        }
        List<GitHubCommit> commits = gitHubCommitRepository.findByRepoId(repo.getRepoId());
        commits = filterCommitsByDate(commits, from, to);
        Map<Long, Long> result = new HashMap<>();
        for (GitHubCommit commit : commits) {
            if (commit.getMappedStudentId() == null) {
                continue;
            }
            result.put(commit.getMappedStudentId(),
                    result.getOrDefault(commit.getMappedStudentId(), 0L) + 1);
        }
        return result;
    }

    private List<Task> filterTasksByDate(List<Task> tasks, LocalDateTime from, LocalDateTime to) {
        if (from == null && to == null) {
            return tasks;
        }
        List<Task> result = new ArrayList<>();
        for (Task task : tasks) {
            LocalDateTime createdAt = task.getCreatedAt();
            if (createdAt == null) {
                continue;
            }
            if (from != null && createdAt.isBefore(from)) {
                continue;
            }
            if (to != null && createdAt.isAfter(to)) {
                continue;
            }
            result.add(task);
        }
        return result;
    }

    private List<GitHubCommit> filterCommitsByDate(List<GitHubCommit> commits,
                                                   LocalDateTime from,
                                                   LocalDateTime to) {
        if (from == null && to == null) {
            return commits;
        }
        List<GitHubCommit> result = new ArrayList<>();
        for (GitHubCommit commit : commits) {
            LocalDateTime committedAt = commit.getCommitDate();
            if (committedAt == null) {
                continue;
            }
            if (from != null && committedAt.isBefore(from)) {
                continue;
            }
            if (to != null && committedAt.isAfter(to)) {
                continue;
            }
            result.add(commit);
        }
        return result;
    }

    private void applyContributionPercent(List<StudentContributionResponse> items, long totalScore) {
        if (items == null || items.isEmpty()) {
            return;
        }
        if (totalScore <= 0) {
            for (StudentContributionResponse item : items) {
                item.setContributionPercent(0);
            }
            return;
        }
        for (StudentContributionResponse item : items) {
            double percent = (item.getContributionScore() * 100.0) / totalScore;
            item.setContributionPercent(Math.round(percent * 100.0) / 100.0);
        }
    }
}
