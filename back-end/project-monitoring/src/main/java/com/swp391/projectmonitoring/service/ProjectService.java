package com.swp391.projectmonitoring.service;

import com.swp391.projectmonitoring.entity.Project;
import com.swp391.projectmonitoring.repository.ProjectRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProjectService {

    private final ProjectRepository projectRepository;

    public List<Project> getAllProjects() {
        return projectRepository.findAll();
    }

    public Project getProjectById(Long projectId) {
        return projectRepository.findById(projectId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Project not found"));
    }

    public Project createProject(Project project) {
        project.setProjectId(null);
        return projectRepository.save(project);
    }

    public Project updateProject(Long projectId, Project project) {
        Project existing = getProjectById(projectId);
        existing.setTitle(project.getTitle());
        existing.setDescription(project.getDescription());
        existing.setTeamId(project.getTeamId());
        return projectRepository.save(existing);
    }

    public void deleteProject(Long projectId) {
        Project existing = getProjectById(projectId);
        projectRepository.delete(existing);
    }
}
