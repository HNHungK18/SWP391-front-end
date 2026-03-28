package com.swp391.projectmonitoring.dto;

import com.swp391.projectmonitoring.entity.Task;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JiraFullSyncResult {
    private JiraEpicImportResult epicImport;
    private int syncedTaskCount;
    private List<Task> tasks;
}

