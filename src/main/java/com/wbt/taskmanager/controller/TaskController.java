package com.wbt.taskmanager.controller;

import java.util.List;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.wbt.taskmanager.config.TaskManagerProperties;
import com.wbt.taskmanager.exception.TaskNotFoundException;
import com.wbt.taskmanager.model.Task;
import com.wbt.taskmanager.repository.TaskRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@RestController
@RequestMapping(path = "/api/tasks")
public class TaskController {

    private final TaskManagerProperties properties;
    private final TaskRepository repository;

    public TaskController(final TaskManagerProperties properties, final TaskRepository repository) {
        this.properties = properties;
        this.repository = repository;
    }

    @GetMapping
    public List<Task> getAllTasks() {
        return this.repository.findAll();
    }

    @PostMapping
    public Task createTask(final @RequestBody Task entity) {
        return this.repository.save(entity);
    }

    @GetMapping(path = "/status/{status}")
    public List<Task> getTasksbyStatus(final @PathVariable String status) {
        return this.repository.findByStatus(status);
    }

    @GetMapping(path = "/{id}")
    public Task getTaskById(final @PathVariable Long id) {
        return this.repository.findById(id).orElseThrow(() -> new TaskNotFoundException(id));
    }

    @GetMapping(path = "/info")
    public Map<String, String> getTaskManagerInfo() {
        return Map.of(
                "Version", this.properties.apiVersion(),
                "Max Tasks", this.properties.maxTasks().toString());
    }
}
