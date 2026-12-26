package com.wbt.taskmanager.exception;

import lombok.Getter;

@Getter
public class TaskNotFoundException extends RuntimeException {
    private final Long taskId;

    public TaskNotFoundException(final Long task) {
        super("Task with ID " + task + " not found.");
        this.taskId = task;
    }
}
