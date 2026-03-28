package com.swp391.projectmonitoring.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "Task", schema = "dbo")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Task {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "TaskId")
    private Long taskId;

    @Column(name = "ProjectId")
    private Long projectId;

    @Column(name = "RequirementId")
    private Long requirementId;

    @Column(name = "Title")
    private String title;

    @Column(name = "Description")
    private String description;

    @Column(name = "AssigneeStudentId")
    private Long assigneeStudentId;

    @Column(name = "Status")
    private String status;

    @Column(name = "StartDate")
    private LocalDate startDate;

    @Column(name = "DueDate")
    private LocalDate dueDate;

    @Column(name = "StoryPoint")
    private Double storyPoint;

    @Column(name = "CreatedByUserId")
    private Long createdByUserId;

    @Column(name = "CreatedAt")
    private LocalDateTime createdAt;

    @Column(name = "JiraIssueKey")
    private String jiraIssueKey;

    @Column(name = "JiraIssueId")
    private String jiraIssueId;

    @Column(name = "JiraUrl")
    private String jiraUrl;

    @Column(name = "JiraStatus")
    private String jiraStatus;

    @Column(name = "SyncedAt")
    private LocalDateTime syncedAt;
}
