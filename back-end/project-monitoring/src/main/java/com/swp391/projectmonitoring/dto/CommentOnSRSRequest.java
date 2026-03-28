package com.swp391.projectmonitoring.dto;

import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CommentOnSRSRequest {
    private String comment;
    private BigDecimal score;
}
