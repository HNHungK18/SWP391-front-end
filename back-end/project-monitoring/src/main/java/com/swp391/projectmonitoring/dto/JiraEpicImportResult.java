package com.swp391.projectmonitoring.dto;

import com.swp391.projectmonitoring.entity.Requirement;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JiraEpicImportResult {
    private int importedCount;
    private int skippedCount;
    private List<Requirement> importedRequirements;
}

