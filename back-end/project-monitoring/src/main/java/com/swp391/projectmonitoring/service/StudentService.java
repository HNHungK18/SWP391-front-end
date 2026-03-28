package com.swp391.projectmonitoring.service;

import com.swp391.projectmonitoring.entity.GitHubCommit;
import com.swp391.projectmonitoring.entity.GitHubRepo;
import com.swp391.projectmonitoring.entity.ProgressReport;
import com.swp391.projectmonitoring.entity.Project;
import com.swp391.projectmonitoring.entity.Requirement;
import com.swp391.projectmonitoring.entity.SRSDocument;
import com.swp391.projectmonitoring.entity.Task;
import com.swp391.projectmonitoring.entity.Team;
import com.swp391.projectmonitoring.entity.TeamMember;
import com.swp391.projectmonitoring.entity.User;
import com.swp391.projectmonitoring.repository.GitHubCommitRepository;
import com.swp391.projectmonitoring.repository.GitHubRepoRepository;
import com.swp391.projectmonitoring.repository.ProgressReportRepository;
import com.swp391.projectmonitoring.repository.ProjectRepository;
import com.swp391.projectmonitoring.repository.RequirementRepository;
import com.swp391.projectmonitoring.repository.SRSDocumentRepository;
import com.swp391.projectmonitoring.repository.TaskRepository;
import com.swp391.projectmonitoring.repository.TeamMemberRepository;
import com.swp391.projectmonitoring.repository.TeamRepository;
import com.swp391.projectmonitoring.repository.UserRepository;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class StudentService {

    private final TeamMemberRepository teamMemberRepository;
    private final TeamRepository teamRepository;
    private final UserRepository userRepository;
    private final ProjectRepository projectRepository;
    private final RequirementRepository requirementRepository;
    private final TaskRepository taskRepository;
    private final ProgressReportRepository progressReportRepository;
    private final SRSDocumentRepository srsDocumentRepository;
    private final GitHubRepoRepository gitHubRepoRepository;
    private final GitHubCommitRepository gitHubCommitRepository;

    // ── Context resolvers ─────────────────────────────────────────────────────

    public TeamMember resolveTeamMember(Long studentId) {
        return teamMemberRepository
                .findFirstByStudentIdAndStatusOrderByJoinedAtDesc(studentId, "ACTIVE")
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "No active team membership found for student"));
    }

    public Long resolveTeamId(Long studentId) {
        return resolveTeamMember(studentId).getTeamId();
    }

    public Long resolveProjectId(Long studentId) {
        Long teamId = resolveTeamId(studentId);
        return projectRepository.findByTeamId(teamId)
                .map(Project::getProjectId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "No project found for student's team"));
    }

    // ── Team & Project ────────────────────────────────────────────────────────

    public Team getTeam(Long studentId) {
        Long teamId = resolveTeamId(studentId);
        return teamRepository.findById(teamId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Team not found"));
    }

    public List<User> getMembers(Long teamId) {
        List<Long> studentIds = teamMemberRepository
                .findByTeamId(teamId)
                .stream()
                .map(TeamMember::getStudentId)
                .toList();
        return userRepository.findAllById(studentIds);
    }

    public Project getProject(Long teamId) {
        return projectRepository.findByTeamId(teamId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Project not found for team"));
    }

    // ── Requirements ──────────────────────────────────────────────────────────

    public List<Requirement> getRequirements(Long projectId) {
        return requirementRepository.findByProjectId(projectId);
    }

    public Requirement getRequirement(Long projectId, Long requirementId) {
        return requirementRepository.findByProjectId(projectId)
                .stream()
                .filter(r -> r.getRequirementId().equals(requirementId))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Requirement not found in project"));
    }

    // ── Tasks ─────────────────────────────────────────────────────────────────

    public List<Task> getTasks(Long projectId) {
        return taskRepository.findByProjectId(projectId);
    }

    public List<Task> getMyTasks(Long projectId, Long studentId) {
        return taskRepository.findByProjectId(projectId)
                .stream()
                .filter(t -> studentId.equals(t.getAssigneeStudentId()))
                .toList();
    }

    public Task getTask(Long projectId, Long taskId) {
        return taskRepository.findByProjectId(projectId)
                .stream()
                .filter(t -> t.getTaskId().equals(taskId))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Task not found in project"));
    }

    // ── GitHub ────────────────────────────────────────────────────────────────

    public GitHubRepo getRepo(Long projectId) {
        return gitHubRepoRepository.findByProjectId(projectId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "GitHub repo not found for project"));
    }

    public List<GitHubCommit> getCommits(Long projectId) {
        GitHubRepo repo = getRepo(projectId);
        return gitHubCommitRepository.findByRepoId(repo.getRepoId());
    }

    public List<GitHubCommit> getMyCommits(Long projectId, Long studentId) {
        return getCommits(projectId)
                .stream()
                .filter(c -> studentId.equals(c.getMappedStudentId()))
                .toList();
    }

    // ── Reports & Documents ───────────────────────────────────────────────────

    public List<ProgressReport> getProgressReports(Long projectId) {
        return progressReportRepository.findByProjectId(projectId);
    }

    public List<SRSDocument> getSRSDocuments(Long projectId) {
        return srsDocumentRepository.findByProjectId(projectId);
    }

    public List<SRSDocument> getFeedback(Long projectId) {
        return srsDocumentRepository.findByProjectId(projectId)
                .stream()
                .filter(s -> s.getLecturerComment() != null && !s.getLecturerComment().isBlank())
                .toList();
    }

    // ── Dashboard Stats ───────────────────────────────────────────────────────

    public Map<String, Object> getTaskStats(Long projectId, Long studentId) {
        List<Task> myTasks = getMyTasks(projectId, studentId);
        Map<String, Long> byStatus = myTasks.stream()
                .collect(Collectors.groupingBy(
                        t -> t.getStatus() != null ? t.getStatus() : "UNKNOWN",
                        Collectors.counting()));
        long total = myTasks.size();
        long done = byStatus.getOrDefault("DONE", 0L);
        return Map.of(
                "total", total,
                "byStatus", byStatus,
                "completionPercent", total == 0 ? 0 : Math.round(done * 100.0 / total));
    }

    public Map<String, Object> getCommitStats(Long projectId, Long studentId) {
        List<GitHubCommit> myCommits = getMyCommits(projectId, studentId);
        int totalAdditions = myCommits.stream()
                .mapToInt(c -> c.getAdditions() != null ? c.getAdditions() : 0)
                .sum();
        int totalDeletions = myCommits.stream()
                .mapToInt(c -> c.getDeletions() != null ? c.getDeletions() : 0)
                .sum();
        return Map.of(
                "totalCommits", (long) myCommits.size(),
                "totalAdditions", totalAdditions,
                "totalDeletions", totalDeletions);
    }

    public Map<String, Object> getTeamProgressSummary(Long projectId) {
        List<Task> allTasks = getTasks(projectId);
        Map<String, Long> byStatus = allTasks.stream()
                .collect(Collectors.groupingBy(
                        t -> t.getStatus() != null ? t.getStatus() : "UNKNOWN",
                        Collectors.counting()));
        long total = allTasks.size();
        long done = byStatus.getOrDefault("DONE", 0L);
        return Map.of(
                "totalTasks", total,
                "tasksByStatus", byStatus,
                "teamCompletionPercent", total == 0 ? 0 : Math.round(done * 100.0 / total));
    }
}
