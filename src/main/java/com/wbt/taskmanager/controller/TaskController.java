package com.wbt.taskmanager.controller;

import java.util.List;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.wbt.taskmanager.config.TaskManagerProperties;
import com.wbt.taskmanager.model.Task;

@RestController
@RequestMapping(path = "/api/tasks")
public class TaskController {

    private final TaskManagerProperties properties;

    public TaskController(final TaskManagerProperties properties) {
        this.properties = properties;
    }

    @GetMapping
    public List<Task> getAllTasks() {
        return List.of(
                new Task(1L, "Set up my development environment", "COMPLETED"),
                new Task(2L, "Building my first endpoint", "IN_PROGRESS"),
                new Task(3L, "Integrate Spring Data JPA", this.properties.defaultStatus()));
    }

    @GetMapping(path = "/info")
    public Map<String, String> getTaskManagerInfo() {
        return Map.of(
                "Version", this.properties.apiVersion(),
                "Max Tasks", this.properties.maxTasks().toString());
    }
}
