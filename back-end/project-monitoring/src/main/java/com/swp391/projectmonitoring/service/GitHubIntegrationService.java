package com.swp391.projectmonitoring.service;

import com.swp391.projectmonitoring.dto.GitHubCommitResponse;
import com.swp391.projectmonitoring.dto.GitHubStatsResponse;
import com.swp391.projectmonitoring.entity.GitHubCommit;
import com.swp391.projectmonitoring.entity.GitHubRepo;
import com.swp391.projectmonitoring.entity.User;
import com.swp391.projectmonitoring.repository.GitHubCommitRepository;
import com.swp391.projectmonitoring.repository.GitHubRepoRepository;
import com.swp391.projectmonitoring.repository.UserRepository;
import java.net.URI;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

@Service
@RequiredArgsConstructor
public class GitHubIntegrationService {

    private final GitHubRepoRepository gitHubRepoRepository;
    private final GitHubCommitRepository gitHubCommitRepository;
    private final UserRepository userRepository;
    private final RestTemplate restTemplate = new RestTemplate();

    public GitHubRepo upsertRepo(GitHubRepo repo) {
        GitHubRepo existing = gitHubRepoRepository.findByProjectId(repo.getProjectId()).orElse(null);
        if (existing == null) {
            repo.setLinkedAt(LocalDateTime.now());
            return gitHubRepoRepository.save(repo);
        }
        existing.setRepoUrl(repo.getRepoUrl());
        existing.setDefaultBranch(repo.getDefaultBranch());
        if (repo.getApiToken() != null && !repo.getApiToken().isBlank()) {
            existing.setApiToken(repo.getApiToken());
        }
        return gitHubRepoRepository.save(existing);
    }

    public GitHubRepo updateToken(Long repoId, String token) {
        GitHubRepo repo = getRepo(repoId);
        repo.setApiToken(token);
        return gitHubRepoRepository.save(repo);
    }

    public List<GitHubCommit> syncCommits(Long repoId) {
        GitHubRepo repo = getRepo(repoId);
        RepoInfo info = parseRepo(repo.getRepoUrl());
        String branch = repo.getDefaultBranch() == null ? "main" : repo.getDefaultBranch();
        String url = String.format("https://api.github.com/repos/%s/%s/commits?sha=%s&per_page=100",
                info.owner, info.name, branch);
        HttpHeaders headers = new HttpHeaders();
        headers.add(HttpHeaders.ACCEPT, "application/vnd.github+json");
        if (repo.getApiToken() != null && !repo.getApiToken().isBlank()) {
            headers.add(HttpHeaders.AUTHORIZATION, "Bearer " + repo.getApiToken());
        }
        ResponseEntity<List> response = restTemplate.exchange(url, HttpMethod.GET, new HttpEntity<>(headers), List.class);
        List<Map> commits = response.getBody();
        if (commits == null) {
            return List.of();
        }
        for (Map commit : commits) {
            String sha = (String) commit.get("sha");
            if (sha == null) {
                continue;
            }
            GitHubCommit existingCommit = gitHubCommitRepository.findByRepoIdAndSha(repoId, sha).orElse(null);
            Map commitInfo = (Map) commit.get("commit");
            Map authorInfo = commitInfo == null ? null : (Map) commitInfo.get("author");
            String authorName = authorInfo == null ? null : (String) authorInfo.get("name");
            String authorEmail = authorInfo == null ? null : (String) authorInfo.get("email");
            String message = commitInfo == null ? null : (String) commitInfo.get("message");
            String dateStr = authorInfo == null ? null : (String) authorInfo.get("date");
            LocalDateTime commitDate = dateStr == null ? null : OffsetDateTime.parse(dateStr).toLocalDateTime();
            Long mappedStudentId = resolveStudentIdByEmail(authorEmail);

            CommitStats stats = fetchCommitStats(info, sha, headers);
            if (existingCommit == null) {
                GitHubCommit entity = GitHubCommit.builder()
                        .commitId(UUID.randomUUID())
                        .repoId(repoId)
                        .sha(sha)
                        .authorName(authorName)
                        .authorEmail(authorEmail)
                        .commitMessage(message)
                        .commitDate(commitDate)
                        .additions(stats.additions)
                        .deletions(stats.deletions)
                        .filesChanged(stats.filesChanged)
                        .mappedStudentId(mappedStudentId)
                        .build();
                gitHubCommitRepository.save(entity);
            } else {
                if (existingCommit.getAuthorEmail() == null && authorEmail != null) {
                    existingCommit.setAuthorEmail(authorEmail);
                }
                if (mappedStudentId != null) {
                    existingCommit.setMappedStudentId(mappedStudentId);
                }
                if (existingCommit.getAdditions() == null
                        || existingCommit.getDeletions() == null
                        || existingCommit.getFilesChanged() == null) {
                    existingCommit.setAdditions(stats.additions);
                    existingCommit.setDeletions(stats.deletions);
                    existingCommit.setFilesChanged(stats.filesChanged);
                }
                gitHubCommitRepository.save(existingCommit);
            }
        }
        repo.setLastSyncedAt(LocalDateTime.now());
        gitHubRepoRepository.save(repo);
        return gitHubCommitRepository.findByRepoId(repoId);
    }

    public List<GitHubCommit> getCommits(Long repoId) {
        return gitHubCommitRepository.findByRepoId(repoId);
    }

    public GitHubStatsResponse getStats(Long repoId) {
        List<GitHubCommit> commits = gitHubCommitRepository.findByRepoId(repoId);
        Map<String, Long> byAuthor = new HashMap<>();
        for (GitHubCommit commit : commits) {
            String author = commit.getAuthorName() == null ? "Unknown" : commit.getAuthorName();
            byAuthor.put(author, byAuthor.getOrDefault(author, 0L) + 1);
        }
        long totalCommits = commits.size();
        long totalAdditions = commits.stream().map(GitHubCommit::getAdditions).filter(v -> v != null).mapToLong(Integer::longValue).sum();
        long totalDeletions = commits.stream().map(GitHubCommit::getDeletions).filter(v -> v != null).mapToLong(Integer::longValue).sum();
        long totalFilesChanged = commits.stream().map(GitHubCommit::getFilesChanged).filter(v -> v != null).mapToLong(Integer::longValue).sum();
        return GitHubStatsResponse.builder()
                .totalCommits(totalCommits)
                .totalAdditions(totalAdditions)
                .totalDeletions(totalDeletions)
                .totalFilesChanged(totalFilesChanged)
                .commitsByAuthor(byAuthor)
                .build();
    }

    private GitHubRepo getRepo(Long repoId) {
        return gitHubRepoRepository.findById(repoId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "GitHub repo not found"));
    }

    private RepoInfo parseRepo(String repoUrl) {
        if (repoUrl == null || repoUrl.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "repoUrl is required");
        }
        String path = URI.create(repoUrl).getPath();
        String[] parts = path.split("/");
        if (parts.length < 3) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid repoUrl");
        }
        String owner = parts[1];
        String name = parts[2].replace(".git", "");
        return new RepoInfo(owner, name);
    }

    private CommitStats fetchCommitStats(RepoInfo info, String sha, HttpHeaders headers) {
        String url = String.format("https://api.github.com/repos/%s/%s/commits/%s", info.owner, info.name, sha);
        ResponseEntity<Map> response = restTemplate.exchange(url, HttpMethod.GET, new HttpEntity<>(headers), Map.class);
        Map body = response.getBody();
        if (body == null) {
            return new CommitStats(null, null, null);
        }
        Map stats = (Map) body.get("stats");
        Integer additions = stats == null ? null : toInteger(stats.get("additions"));
        Integer deletions = stats == null ? null : toInteger(stats.get("deletions"));
        List files = (List) body.get("files");
        Integer filesChanged = files == null ? null : files.size();
        return new CommitStats(additions, deletions, filesChanged);
    }

    private Integer toInteger(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof Number number) {
            return number.intValue();
        }
        return null;
    }

    private Long resolveStudentIdByEmail(String email) {
        if (email == null || email.isBlank()) {
            return null;
        }
        return userRepository.findByEmail(email)
                .map(User::getUserId)
                .orElse(null);
    }

    private static class RepoInfo {
        private final String owner;
        private final String name;

        private RepoInfo(String owner, String name) {
            this.owner = owner;
            this.name = name;
        }
    }

    private static class CommitStats {
        private final Integer additions;
        private final Integer deletions;
        private final Integer filesChanged;

        private CommitStats(Integer additions, Integer deletions, Integer filesChanged) {
            this.additions = additions;
            this.deletions = deletions;
            this.filesChanged = filesChanged;
        }
    }
}
