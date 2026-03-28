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
@Table(name = "ProgressReport", schema = "dbo")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProgressReport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ReportId")
    private Long reportId;

    @Column(name = "ProjectId")
    private Long projectId;

    @Column(name = "CreatedByUserId")
    private Long createdByUserId;

    // Nullable — use Integer, not int
    @Column(name = "WeekNo")
    private Integer weekNo;

    @Column(name = "ReportDate")
    private LocalDate reportDate;

    @Column(name = "Summary")
    private String summary;

    @Column(name = "NextPlan")
    private String nextPlan;

    @Column(name = "Risks")
    private String risks;

    @Column(name = "CreatedAt")
    private LocalDateTime createdAt;
}
