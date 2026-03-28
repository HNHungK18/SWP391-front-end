package com.swp391.projectmonitoring.controller;

import com.swp391.projectmonitoring.dto.GitHubCommitResponse;
import com.swp391.projectmonitoring.dto.GitHubStatsResponse;
import com.swp391.projectmonitoring.entity.GitHubCommit;
import com.swp391.projectmonitoring.entity.GitHubRepo;
import com.swp391.projectmonitoring.entity.Project;
import com.swp391.projectmonitoring.entity.Team;
import com.swp391.projectmonitoring.repository.GitHubRepoRepository;
import com.swp391.projectmonitoring.service.GitHubIntegrationService;
import com.swp391.projectmonitoring.service.TeamLeaderService;
import jakarta.servlet.http.HttpSession;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/leader/github")
@RequiredArgsConstructor
public class LeaderGitHubIntegrationController {

    private static final String SESSION_USER_ID = "USER_ID";

    private final GitHubIntegrationService gitHubIntegrationService;
    private final GitHubRepoRepository gitHubRepoRepository;
    private final TeamLeaderService teamLeaderService;

    @PostMapping("/repos/{repoId}/sync")
    @ResponseStatus(HttpStatus.CREATED)
    public List<GitHubCommitResponse> syncCommits(@PathVariable Long repoId, HttpSession session) {
        ensureLeaderRepo(session, repoId);
        return gitHubIntegrationService.syncCommits(repoId)
                .stream()
                .map(this::toCommitResponse)
                .collect(Collectors.toList());
    }

    @GetMapping("/repos/{repoId}/commits")
    public List<GitHubCommitResponse> listCommits(@PathVariable Long repoId, HttpSession session) {
        ensureLeaderRepo(session, repoId);
        return gitHubIntegrationService.getCommits(repoId)
                .stream()
                .map(this::toCommitResponse)
                .collect(Collectors.toList());
    }

    @GetMapping("/repos/{repoId}/stats")
    public GitHubStatsResponse stats(@PathVariable Long repoId, HttpSession session) {
        ensureLeaderRepo(session, repoId);
        return gitHubIntegrationService.getStats(repoId);
    }

    private void ensureLeaderRepo(HttpSession session, Long repoId) {
        Long userId = getSessionUserId(session);
        Team team = teamLeaderService.getLeaderTeam(userId);
        Project project = teamLeaderService.getAssignedProject(team.getTeamId());
        GitHubRepo repo = gitHubRepoRepository.findById(repoId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "GitHub repo not found"));
        if (!repo.getProjectId().equals(project.getProjectId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Not allowed for this repo");
        }
    }

    private GitHubCommitResponse toCommitResponse(GitHubCommit commit) {
        return GitHubCommitResponse.builder()
                .sha(commit.getSha())
                .authorName(commit.getAuthorName())
                .commitMessage(commit.getCommitMessage())
                .commitDate(commit.getCommitDate())
                .additions(commit.getAdditions())
                .deletions(commit.getDeletions())
                .filesChanged(commit.getFilesChanged())
                .build();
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
