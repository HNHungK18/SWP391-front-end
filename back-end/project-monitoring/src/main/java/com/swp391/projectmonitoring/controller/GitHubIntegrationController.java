package com.swp391.projectmonitoring.controller;

import com.swp391.projectmonitoring.dto.GitHubRepoRequest;
import com.swp391.projectmonitoring.dto.GitHubRepoResponse;
import com.swp391.projectmonitoring.dto.GitHubTokenRequest;
import com.swp391.projectmonitoring.entity.GitHubRepo;
import com.swp391.projectmonitoring.service.GitHubIntegrationService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/admin/github")
@RequiredArgsConstructor
public class GitHubIntegrationController {

    private static final String SESSION_USER_ID = "USER_ID";

    private final GitHubIntegrationService gitHubIntegrationService;

    @PostMapping("/repos")
    public GitHubRepoResponse linkRepository(@RequestBody GitHubRepoRequest request, HttpSession session) {
        Long userId = getSessionUserId(session);
        GitHubRepo repo = GitHubRepo.builder()
                .projectId(request.getProjectId())
                .repoUrl(request.getRepoUrl())
                .defaultBranch(request.getDefaultBranch())
                .apiToken(request.getApiToken())
                .linkedByUserId(userId)
                .build();
        return toResponse(gitHubIntegrationService.upsertRepo(repo));
    }

    @PutMapping("/repos/{repoId}/token")
    public GitHubRepoResponse updateToken(@PathVariable Long repoId, @RequestBody GitHubTokenRequest request) {
        return toResponse(gitHubIntegrationService.updateToken(repoId, request.getApiToken()));
    }

    private GitHubRepoResponse toResponse(GitHubRepo repo) {
        return GitHubRepoResponse.builder()
                .repoId(repo.getRepoId())
                .projectId(repo.getProjectId())
                .repoUrl(repo.getRepoUrl())
                .defaultBranch(repo.getDefaultBranch())
                .linkedByUserId(repo.getLinkedByUserId())
                .linkedAt(repo.getLinkedAt())
                .lastSyncedAt(repo.getLastSyncedAt())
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
