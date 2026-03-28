package com.swp391.projectmonitoring.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "SRSDocument", schema = "dbo")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SRSDocument {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "SRSId")
    private Long srsId;

    @Column(name = "ProjectId")
    private Long projectId;

    @Column(name = "UploadedByUserId")
    private Long uploadedByUserId;

    @Column(name = "FileName")
    private String fileName;

    @Column(name = "FileUrl")
    private String fileUrl;

    @Column(name = "VersionNo")
    private Integer versionNo;

    @Column(name = "Status")
    private String status;

    @Column(name = "LecturerComment")
    private String lecturerComment;

    // decimal(5,2) — BigDecimal prevents floating-point precision loss
    @Column(name = "Score", precision = 5, scale = 2)
    private BigDecimal score;

    @Column(name = "UploadedAt")
    private LocalDateTime uploadedAt;
}
