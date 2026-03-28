package com.swp391.projectmonitoring.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.swp391.projectmonitoring.dto.CommitStatsResponse;
import com.swp391.projectmonitoring.dto.GitHubRepoResponse;
import com.swp391.projectmonitoring.dto.MemberResponse;
import com.swp391.projectmonitoring.dto.ProgressReportResponse;
import com.swp391.projectmonitoring.dto.StudentCommitResponse;
import com.swp391.projectmonitoring.dto.StudentProjectResponse;
import com.swp391.projectmonitoring.dto.StudentRequirementResponse;
import com.swp391.projectmonitoring.dto.StudentSrsResponse;
import com.swp391.projectmonitoring.dto.StudentTaskResponse;
import com.swp391.projectmonitoring.dto.StudentTeamResponse;
import com.swp391.projectmonitoring.dto.TaskStatsResponse;
import com.swp391.projectmonitoring.dto.TeamProgressSummaryResponse;
import com.swp391.projectmonitoring.entity.GitHubCommit;
import com.swp391.projectmonitoring.entity.GitHubRepo;
import com.swp391.projectmonitoring.entity.ProgressReport;
import com.swp391.projectmonitoring.entity.Project;
import com.swp391.projectmonitoring.entity.Requirement;
import com.swp391.projectmonitoring.entity.SRSDocument;
import com.swp391.projectmonitoring.entity.Task;
import com.swp391.projectmonitoring.entity.Team;
import com.swp391.projectmonitoring.entity.User;
import com.swp391.projectmonitoring.service.StudentService;
import com.swp391.projectmonitoring.util.RequirementValueMapper;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/student")
@RequiredArgsConstructor
public class StudentController {

    private final StudentService studentService;

    @GetMapping("/team")
    public StudentTeamResponse getTeam(HttpSession session) {
        Long studentId = getSessionUserId(session);
        return toStudentTeamResponse(studentService.getTeam(studentId));
    }

    @GetMapping("/team/members")
    public List<MemberResponse> getMembers(HttpSession session) {
        Long studentId = getSessionUserId(session);
        Long teamId = studentService.resolveTeamId(studentId);
        return studentService.getMembers(teamId).stream()
                .map(this::toMemberResponse)
                .toList();
    }

    @GetMapping("/project")
    public StudentProjectResponse getProject(HttpSession session) {
        Long studentId = getSessionUserId(session);
        Long teamId = studentService.resolveTeamId(studentId);
        return toStudentProjectResponse(studentService.getProject(teamId));
    }

    @GetMapping("/project/requirements")
    public List<StudentRequirementResponse> getRequirements(HttpSession session) {
        Long studentId = getSessionUserId(session);
        Long projectId = studentService.resolveProjectId(studentId);
        return studentService.getRequirements(projectId).stream()
                .map(this::toStudentRequirementResponse)
                .toList();
    }

    @GetMapping("/project/requirements/{requirementId}")
    public StudentRequirementResponse getRequirement(HttpSession session, @PathVariable Long requirementId) {
        Long studentId = getSessionUserId(session);
        Long projectId = studentService.resolveProjectId(studentId);
        return toStudentRequirementResponse(studentService.getRequirement(projectId, requirementId));
    }

    @GetMapping("/project/tasks")
    public List<StudentTaskResponse> getTasks(HttpSession session) {
        Long studentId = getSessionUserId(session);
        Long projectId = studentService.resolveProjectId(studentId);
        return studentService.getTasks(projectId).stream()
                .map(this::toStudentTaskResponse)
                .toList();
    }

    @GetMapping("/project/tasks/me")
    public List<StudentTaskResponse> getMyTasks(HttpSession session) {
        Long studentId = getSessionUserId(session);
        Long projectId = studentService.resolveProjectId(studentId);
        return studentService.getMyTasks(projectId, studentId).stream()
                .map(this::toStudentTaskResponse)
                .toList();
    }

    @GetMapping("/project/tasks/{taskId}")
    public StudentTaskResponse getTask(HttpSession session, @PathVariable Long taskId) {
        Long studentId = getSessionUserId(session);
        Long projectId = studentService.resolveProjectId(studentId);
        return toStudentTaskResponse(studentService.getTask(projectId, taskId));
    }

    @GetMapping("/project/repo")
    public GitHubRepoResponse getRepo(HttpSession session) {
        Long studentId = getSessionUserId(session);
        Long projectId = studentService.resolveProjectId(studentId);
        return toGitHubRepoResponse(studentService.getRepo(projectId));
    }

    @GetMapping("/project/commits")
    public List<StudentCommitResponse> getCommits(HttpSession session) {
        Long studentId = getSessionUserId(session);
        Long projectId = studentService.resolveProjectId(studentId);
        return studentService.getCommits(projectId).stream()
                .map(this::toStudentCommitResponse)
                .toList();
    }

    @GetMapping("/project/commits/me")
    public List<StudentCommitResponse> getMyCommits(HttpSession session) {
        Long studentId = getSessionUserId(session);
        Long projectId = studentService.resolveProjectId(studentId);
        return studentService.getMyCommits(projectId, studentId).stream()
                .map(this::toStudentCommitResponse)
                .toList();
    }

    @GetMapping("/project/progress-reports")
    public List<ProgressReportResponse> getProgressReports(HttpSession session) {
        Long studentId = getSessionUserId(session);
        Long projectId = studentService.resolveProjectId(studentId);
        return studentService.getProgressReports(projectId).stream()
                .map(this::toProgressReportResponse)
                .toList();
    }

    @GetMapping("/project/srs")
    public List<StudentSrsResponse> getSRSDocuments(HttpSession session) {
        Long studentId = getSessionUserId(session);
        Long projectId = studentService.resolveProjectId(studentId);
        return studentService.getSRSDocuments(projectId).stream()
                .map(this::toStudentSrsResponse)
                .toList();
    }

    @GetMapping("/project/feedback")
    public List<StudentSrsResponse> getFeedback(HttpSession session) {
        Long studentId = getSessionUserId(session);
        Long projectId = studentService.resolveProjectId(studentId);
        return studentService.getFeedback(projectId).stream()
                .map(this::toStudentSrsResponse)
                .toList();
    }

    @GetMapping("/dashboard/task-stats")
    public TaskStatsResponse getTaskStats(HttpSession session) {
        Long studentId = getSessionUserId(session);
        Long projectId = studentService.resolveProjectId(studentId);
        Map<String, Object> stats = studentService.getTaskStats(projectId, studentId);
        return TaskStatsResponse.builder()
                .total(asLong(stats.get("total")))
                .byStatus(asStringLongMap(stats.get("byStatus")))
                .completionPercent(asLong(stats.get("completionPercent")))
                .build();
    }

    @GetMapping("/dashboard/commit-stats")
    public CommitStatsResponse getCommitStats(HttpSession session) {
        Long studentId = getSessionUserId(session);
        Long projectId = studentService.resolveProjectId(studentId);
        Map<String, Object> stats = studentService.getCommitStats(projectId, studentId);
        return CommitStatsResponse.builder()
                .totalCommits(asLong(stats.get("totalCommits")))
                .totalAdditions(asInt(stats.get("totalAdditions")))
                .totalDeletions(asInt(stats.get("totalDeletions")))
                .build();
    }

    @GetMapping("/dashboard/team-progress-summary")
    public TeamProgressSummaryResponse getTeamProgressSummary(HttpSession session) {
        Long studentId = getSessionUserId(session);
        Long projectId = studentService.resolveProjectId(studentId);
        Map<String, Object> summary = studentService.getTeamProgressSummary(projectId);
        return TeamProgressSummaryResponse.builder()
                .totalTasks(asLong(summary.get("totalTasks")))
                .tasksByStatus(asStringLongMap(summary.get("tasksByStatus")))
                .teamCompletionPercent(asLong(summary.get("teamCompletionPercent")))
                .build();
    }

    private StudentTeamResponse toStudentTeamResponse(Team t) {
        return StudentTeamResponse.builder()
                .teamId(t.getTeamId())
                .courseId(t.getCourseId())
                .teamName(t.getTeamName())
                .status(t.getStatus())
                .createdAt(t.getCreatedAt())
                .build();
    }

    private MemberResponse toMemberResponse(User u) {
        return MemberResponse.builder()
                .userId(u.getUserId())
                .email(u.getEmail())
                .fullName(u.getFullName())
                .role(u.getRole())
                .status(u.getStatus())
                .build();
    }

    private StudentProjectResponse toStudentProjectResponse(Project p) {
        return StudentProjectResponse.builder()
                .projectId(p.getProjectId())
                .teamId(p.getTeamId())
                .title(p.getTitle())
                .description(p.getDescription())
                .startDate(p.getStartDate())
                .deadline(p.getDeadline())
                .status(p.getStatus())
                .createdAt(p.getCreatedAt())
                .build();
    }

    private StudentRequirementResponse toStudentRequirementResponse(Requirement r) {
        return StudentRequirementResponse.builder()
                .requirementId(r.getRequirementId())
                .projectId(r.getProjectId())
                .title(r.getTitle())
                .description(r.getDescription())
                .priority(RequirementValueMapper.denormalizePriorityForUi(r.getPriority()))
                .status(RequirementValueMapper.denormalizeStatusForUi(r.getStatus()))
                .createdByUserId(r.getCreatedByUserId())
                .createdByUserName(null)
                .createdAt(r.getCreatedAt())
                .build();
    }

    private StudentTaskResponse toStudentTaskResponse(Task t) {
        return StudentTaskResponse.builder()
                .taskId(t.getTaskId())
                .projectId(t.getProjectId())
                .requirementId(t.getRequirementId())
                .title(t.getTitle())
                .description(t.getDescription())
                .assigneeStudentId(t.getAssigneeStudentId())
                .status(t.getStatus())
                .startDate(t.getStartDate())
                .dueDate(t.getDueDate())
                .storyPoint(t.getStoryPoint())
                .createdByUserId(t.getCreatedByUserId())
                .createdAt(t.getCreatedAt())
                .jiraIssueKey(t.getJiraIssueKey())
                .jiraIssueId(t.getJiraIssueId())
                .jiraUrl(t.getJiraUrl())
                .jiraStatus(t.getJiraStatus())
                .syncedAt(t.getSyncedAt())
                .build();
    }

    private GitHubRepoResponse toGitHubRepoResponse(GitHubRepo r) {
        return GitHubRepoResponse.builder()
                .repoId(r.getRepoId())
                .projectId(r.getProjectId())
                .repoUrl(r.getRepoUrl())
                .defaultBranch(r.getDefaultBranch())
                .linkedByUserId(r.getLinkedByUserId())
            .linkedAt(r.getLinkedAt())
            .lastSyncedAt(r.getLastSyncedAt())
                .build();
    }

    private StudentCommitResponse toStudentCommitResponse(GitHubCommit c) {
        return StudentCommitResponse.builder()
                .commitId(c.getCommitId())
                .repoId(c.getRepoId())
                .sha(c.getSha())
                .authorName(c.getAuthorName())
                .commitMessage(c.getCommitMessage())
                .commitDate(c.getCommitDate())
                .additions(c.getAdditions())
                .deletions(c.getDeletions())
                .filesChanged(c.getFilesChanged())
                .mappedStudentId(c.getMappedStudentId())
                .build();
    }

    private ProgressReportResponse toProgressReportResponse(ProgressReport pr) {
        return ProgressReportResponse.builder()
                .reportId(pr.getReportId())
                .projectId(pr.getProjectId())
                .createdByUserId(pr.getCreatedByUserId())
                .weekNo(pr.getWeekNo())
                .reportDate(pr.getReportDate())
                .summary(pr.getSummary())
                .nextPlan(pr.getNextPlan())
                .risks(pr.getRisks())
                .createdAt(pr.getCreatedAt())
                .build();
    }

    private StudentSrsResponse toStudentSrsResponse(SRSDocument s) {
        return StudentSrsResponse.builder()
                .srsId(s.getSrsId())
                .projectId(s.getProjectId())
                .uploadedByUserId(s.getUploadedByUserId())
                .fileName(s.getFileName())
                .fileUrl(s.getFileUrl())
                .versionNo(s.getVersionNo())
                .status(s.getStatus())
                .lecturerComment(s.getLecturerComment())
                .score(s.getScore())
                .uploadedAt(s.getUploadedAt())
                .build();
    }

    private Long getSessionUserId(HttpSession session) {
        Object value = session.getAttribute("USER_ID");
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

    private Long asLong(Object value) {
        if (value == null) {
            return 0L;
        }
        if (value instanceof Number number) {
            return number.longValue();
        }
        throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Invalid numeric value");
    }

    private Integer asInt(Object value) {
        if (value == null) {
            return 0;
        }
        if (value instanceof Number number) {
            return number.intValue();
        }
        throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Invalid numeric value");
    }

    @SuppressWarnings("unchecked")
    private Map<String, Long> asStringLongMap(Object value) {
        if (value == null) {
            return Map.of();
        }
        return (Map<String, Long>) value;
    }
}
