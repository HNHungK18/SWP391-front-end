package com.swp391.projectmonitoring.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SRSDocumentResponse {
    private Long srsId;
    private Long projectId;
    private Long uploadedByUserId;
    private String fileName;
    private String fileUrl;
    private Integer versionNo;
    private String status;
    private String lecturerComment;
    private BigDecimal score;
    private LocalDateTime uploadedAt;
}
