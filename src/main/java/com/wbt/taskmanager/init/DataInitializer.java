package com.wbt.taskmanager.init;

import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.wbt.taskmanager.config.TaskManagerProperties;
import com.wbt.taskmanager.model.Task;
import com.wbt.taskmanager.repository.TaskRepository;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final TaskRepository repository;
    private final TaskManagerProperties properties;

    @Override
    public void run(String... args) throws Exception {
        final var tasks = List.of(
                new Task(1L, "Set up my development environment", "COMPLETED"),
                new Task(2L, "Building my first endpoint", "IN_PROGRESS"),
                new Task(3L, "Integrate Spring Data JPA", this.properties.defaultStatus()));

        // * only if there are no tasks in the database, we will save the default tasks
        if (this.repository.count() == 0)
            this.repository.saveAll(tasks);
    }

}
