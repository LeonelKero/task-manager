package com.wbt.taskmanager.exception;

import java.net.URI;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(exception = { TaskNotFoundException.class })
    public ProblemDetail handleTaskNotFoundException(final TaskNotFoundException ex) {
        final var problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        problem.setTitle("Task Not Found");
        problem.setProperty("taskId", ex.getTaskId());
        problem.setType(URI.create("https://api.taskmanager.com/errors/task-not-found"));

        return problem;
    }

}
