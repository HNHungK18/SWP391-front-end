package com.swp391.projectmonitoring.service;

import com.swp391.projectmonitoring.entity.Task;
import com.swp391.projectmonitoring.repository.TaskRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TaskService {

    private final TaskRepository taskRepository;

    public List<Task> getAllTasks() {
        return taskRepository.findAll();
    }

    public Task getTaskById(Long taskId) {
        return taskRepository.findById(taskId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Task not found"));
    }

    public Task createTask(Task task) {
        task.setTaskId(null);
        return taskRepository.save(task);
    }

    public Task updateTask(Long taskId, Task task) {
        Task existing = getTaskById(taskId);
        existing.setTitle(task.getTitle());
        existing.setStatus(task.getStatus());
        existing.setProjectId(task.getProjectId());
        existing.setAssigneeStudentId(task.getAssigneeStudentId());
        existing.setRequirementId(task.getRequirementId());
        existing.setStoryPoint(task.getStoryPoint());
        return taskRepository.save(existing);
    }

    public void deleteTask(Long taskId) {
        Task existing = getTaskById(taskId);
        taskRepository.delete(existing);
    }
}
