package com.swp391.projectmonitoring.controller;

import com.swp391.projectmonitoring.dto.CommentOnSRSRequest;
import com.swp391.projectmonitoring.dto.CommitResponse;
import com.swp391.projectmonitoring.dto.CourseResponse;
import com.swp391.projectmonitoring.dto.AssignLeaderRequest;
import com.swp391.projectmonitoring.dto.AssignProjectRequest;
import com.swp391.projectmonitoring.dto.AssignStudentsRequest;
import com.swp391.projectmonitoring.dto.JiraConfigResponse;
import com.swp391.projectmonitoring.dto.MemberResponse;
import com.swp391.projectmonitoring.dto.ProgressReportResponse;
import com.swp391.projectmonitoring.dto.ProjectResponse;
import com.swp391.projectmonitoring.dto.RequirementResponse;
import com.swp391.projectmonitoring.dto.SRSDocumentResponse;
import com.swp391.projectmonitoring.dto.TaskResponse;
import com.swp391.projectmonitoring.dto.TeamResponse;
import com.swp391.projectmonitoring.dto.UpdateTeamMemberRequest;
import com.swp391.projectmonitoring.entity.Course;
import com.swp391.projectmonitoring.entity.GitHubCommit;
import com.swp391.projectmonitoring.entity.JiraConfig;
import com.swp391.projectmonitoring.entity.ProgressReport;
import com.swp391.projectmonitoring.entity.Project;
import com.swp391.projectmonitoring.entity.SRSDocument;
import com.swp391.projectmonitoring.entity.Task;
import com.swp391.projectmonitoring.entity.Team;
import com.swp391.projectmonitoring.entity.User;
import com.swp391.projectmonitoring.service.LecturerService;
import jakarta.servlet.http.HttpSession;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/lecturer")
@RequiredArgsConstructor
public class LecturerController {

    private final LecturerService lecturerService;

    @GetMapping("/courses")
    public List<CourseResponse> getCourses(HttpSession session) {
        Long lecturerId = getSessionUserId(session);
        return lecturerService.getCourses(lecturerId).stream()
                .map(this::toCourseResponse)
                .toList();
    }

    @GetMapping("/courses/{courseId}/teams")
    public List<TeamResponse> getTeams(@PathVariable Long courseId) {
        return lecturerService.getTeams(courseId).stream()
                .map(this::toTeamResponse)
                .toList();
    }

    @PostMapping("/teams")
    public TeamResponse createTeam(@RequestBody Team team) {
        return toTeamResponse(lecturerService.createTeam(team));
    }

    @PutMapping("/teams/{teamId}")
    public TeamResponse updateTeam(@PathVariable Long teamId, @RequestBody Team team) {
        return toTeamResponse(lecturerService.updateTeam(teamId, team));
    }

    @DeleteMapping("/teams/{teamId}")
    public void deleteTeam(@PathVariable Long teamId) {
        lecturerService.deleteTeam(teamId);
    }

    @GetMapping("/teams/{teamId}/members")
    public List<MemberResponse> getMembers(@PathVariable Long teamId) {
        return lecturerService.getMembers(teamId);
    }

    @PostMapping("/teams/{teamId}/members")
    public List<MemberResponse> assignStudents(@PathVariable Long teamId,
                                               @RequestBody AssignStudentsRequest request) {
        return lecturerService.assignStudents(teamId, request.getStudentIds());
    }

    @DeleteMapping("/teams/{teamId}/members/{studentId}")
    public void removeMember(@PathVariable Long teamId, @PathVariable Long studentId) {
        lecturerService.removeMember(teamId, studentId);
    }

    @PutMapping("/teams/{teamId}/leader")
    public List<MemberResponse> assignLeader(@PathVariable Long teamId,
                                             @RequestBody AssignLeaderRequest request) {
        return lecturerService.assignLeader(teamId, request.getStudentId());
    }

    @PutMapping("/teams/{teamId}/members/{studentId}")
    public MemberResponse updateMember(@PathVariable Long teamId,
                                       @PathVariable Long studentId,
                                       @RequestBody UpdateTeamMemberRequest request) {
        return lecturerService.updateMember(teamId, studentId, request.getStatus(), request.getMemberRole());
    }

    @GetMapping("/teams/{teamId}/project")
    public ProjectResponse getProject(@PathVariable Long teamId) {
        return toProjectResponse(lecturerService.getProject(teamId));
    }

    @PutMapping("/teams/{teamId}/project")
    public ProjectResponse assignProject(@PathVariable Long teamId,
                                         @RequestBody AssignProjectRequest request) {
        return toProjectResponse(lecturerService.assignProject(teamId, request.getProjectId()));
    }

    @GetMapping("/projects/{projectId}/requirements")
    public List<RequirementResponse> getRequirements(@PathVariable Long projectId) {
        return lecturerService.getRequirements(projectId);
    }

    @GetMapping("/projects/{projectId}/tasks")
    public List<TaskResponse> getTasks(@PathVariable Long projectId) {
        return lecturerService.getTasks(projectId).stream()
                .map(this::toTaskResponse)
                .toList();
    }

    @GetMapping("/projects/{projectId}/progress-reports")
    public List<ProgressReportResponse> getProgressReports(@PathVariable Long projectId) {
        List<Task> tasks = lecturerService.getTasks(projectId);
        long totalTasks = tasks.size();
        long completedTasks = tasks.stream()
            .filter(task -> "DONE".equalsIgnoreCase(task.getStatus()))
            .count();

        return lecturerService.getProgressReports(projectId).stream()
            .map(report -> toProgressReportResponse(report, completedTasks, totalTasks))
                .toList();
    }

    @GetMapping("/projects/{projectId}/srs")
    public List<SRSDocumentResponse> getSRSDocuments(@PathVariable Long projectId) {
        return lecturerService.getSRSDocuments(projectId).stream()
                .map(this::toSRSDocumentResponse)
                .toList();
    }

    @PutMapping("/srs/{srsId}/comment")
    public SRSDocumentResponse commentOnSRS(@PathVariable Long srsId,
                                             @RequestBody CommentOnSRSRequest request) {
        return toSRSDocumentResponse(
                lecturerService.commentOnSRS(srsId, request.getComment(), request.getScore()));
    }

    @GetMapping("/projects/{projectId}/commits")
    public List<CommitResponse> getCommits(@PathVariable Long projectId) {
        return lecturerService.getCommits(projectId).stream()
                .map(this::toCommitResponse)
                .toList();
    }

    @GetMapping("/projects/{projectId}/jira")
    public JiraConfigResponse getJiraConfig(@PathVariable Long projectId) {
        return toJiraConfigResponse(lecturerService.getJiraConfig(projectId));
    }

    // --- Mapping helpers ---

    private CourseResponse toCourseResponse(Course c) {
        return CourseResponse.builder()
                .courseId(c.getCourseId())
                .code(c.getCode())
                .name(c.getName())
                .build();
    }

    private TeamResponse toTeamResponse(Team t) {
        return TeamResponse.builder()
                .teamId(t.getTeamId())
                .courseId(t.getCourseId())
                .teamName(t.getTeamName())
                .status(t.getStatus())
                .createdAt(t.getCreatedAt())
                .build();
    }


    private ProjectResponse toProjectResponse(Project p) {
        return ProjectResponse.builder()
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

    private TaskResponse toTaskResponse(Task t) {
        return TaskResponse.builder()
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
                .build();
    }

    private ProgressReportResponse toProgressReportResponse(ProgressReport pr,
                                                            long completedTasks,
                                                            long totalTasks) {
        return ProgressReportResponse.builder()
                .reportId(pr.getReportId())
                .projectId(pr.getProjectId())
                .createdByUserId(pr.getCreatedByUserId())
            .completed(completedTasks)
            .total(totalTasks)
                .weekNo(pr.getWeekNo())
                .reportDate(pr.getReportDate())
                .summary(pr.getSummary())
                .nextPlan(pr.getNextPlan())
                .risks(pr.getRisks())
                .createdAt(pr.getCreatedAt())
                .build();
    }

    private SRSDocumentResponse toSRSDocumentResponse(SRSDocument s) {
        return SRSDocumentResponse.builder()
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

    private CommitResponse toCommitResponse(GitHubCommit c) {
        return CommitResponse.builder()
                .commitId(c.getCommitId())
                .repoId(c.getRepoId())
                .sha(c.getSha())
                .authorName(c.getAuthorName())
                .authorEmail(null)
                .commitMessage(c.getCommitMessage())
                .committedAt(c.getCommitDate())
                .additions(c.getAdditions())
                .deletions(c.getDeletions())
                .filesChanged(c.getFilesChanged())
                .mappedStudentId(c.getMappedStudentId())
                .build();
    }

    private JiraConfigResponse toJiraConfigResponse(JiraConfig j) {
        return JiraConfigResponse.builder()
                .jiraConfigId(j.getJiraConfigId())
                .projectId(j.getProjectId())
                .jiraBaseUrl(j.getJiraBaseUrl())
                .jiraProjectKey(j.getJiraProjectKey())
                .email(j.getEmail())
                .status(j.getStatus())
                .lastSyncedAt(j.getLastSyncedAt())
                .build();
    }

    // --- Session helper ---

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
}
