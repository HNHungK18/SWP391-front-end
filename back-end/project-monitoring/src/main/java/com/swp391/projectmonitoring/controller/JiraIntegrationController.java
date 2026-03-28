package com.swp391.projectmonitoring.controller;

import com.swp391.projectmonitoring.dto.JiraConfigRequest;
import com.swp391.projectmonitoring.dto.JiraConfigResponse;
import com.swp391.projectmonitoring.entity.JiraConfig;
import com.swp391.projectmonitoring.service.JiraIntegrationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/jira")
@RequiredArgsConstructor
public class JiraIntegrationController {

    private final JiraIntegrationService jiraIntegrationService;

    @PostMapping("/config")
    public JiraConfigResponse upsertConfig(@RequestBody JiraConfigRequest request) {
        JiraConfig config = JiraConfig.builder()
                .projectId(request.getProjectId())
                .jiraBaseUrl(request.getJiraBaseUrl())
                .jiraProjectKey(request.getJiraProjectKey())
                .email(request.getEmail())
                .apiToken(request.getApiToken())
                .status(request.getStatus())
                .build();
        return toResponse(jiraIntegrationService.upsertConfig(config));
    }

    private JiraConfigResponse toResponse(JiraConfig config) {
        return JiraConfigResponse.builder()
                .jiraConfigId(config.getJiraConfigId())
                .projectId(config.getProjectId())
                .jiraBaseUrl(config.getJiraBaseUrl())
                .jiraProjectKey(config.getJiraProjectKey())
                .email(config.getEmail())
                .status(config.getStatus())
                .lastSyncedAt(config.getLastSyncedAt())
                .build();
    }
}
