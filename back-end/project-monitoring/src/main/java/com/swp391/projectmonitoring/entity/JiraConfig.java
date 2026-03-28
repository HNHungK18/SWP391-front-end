package com.swp391.projectmonitoring.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "JiraConfig", schema = "dbo")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JiraConfig {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "JiraConfigId")
    private Long jiraConfigId;

    @Column(name = "ProjectId")
    private Long projectId;

    @Column(name = "JiraBaseUrl")
    private String jiraBaseUrl;

    @Column(name = "JiraProjectKey")
    private String jiraProjectKey;

    @Column(name = "Email")
    private String email;

    @Column(name = "ApiToken")
    private String apiToken;

    @Column(name = "LastSyncedAt")
    private LocalDateTime lastSyncedAt;

    @Column(name = "Status")
    private String status;
}
