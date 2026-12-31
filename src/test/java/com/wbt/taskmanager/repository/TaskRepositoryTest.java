package com.wbt.taskmanager.repository;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;

import com.wbt.taskmanager.model.Task;

@DataJpaTest
public class TaskRepositoryTest {

    @Autowired
    private TaskRepository underTest;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    public void findTasksByStatus_returnsMatchingTasks() {
        // Given
        final var task1 = Task.builder().title("Task 1").status("PENDING").build();
        final var task2 = Task.builder().title("Task 2").status("COMPLETED").build();
        final var task3 = Task.builder().title("Task 3").status("PENDING").build();

        entityManager.persist(task1);
        entityManager.persist(task2);
        entityManager.persist(task3);
        entityManager.flush();

        // When
        final var pendingTasks = this.underTest.findByStatus("PENDING");

        // Then
        assertThat(pendingTasks).hasSize(2);
        assertThat(pendingTasks).containsExactlyInAnyOrder(task1, task3);
        assertThat(pendingTasks).extracting(Task::getTitle).containsExactlyInAnyOrder("Task 1", "Task 3");
    }

    @Test
    public void findByStatus_withNoMatchingTasks_returnsEmptyList() {
        // Given
        final var task1 = Task.builder().title("Task 1").status("PENDING").build();
        final var task2 = Task.builder().title("Task 2").status("COMPLETED").build();

        entityManager.persist(task1);
        entityManager.persist(task2);
        entityManager.flush();

        // When
        final var inProgressTasks = this.underTest.findByStatus("IN_PROGRESS");

        // Then
        assertThat(inProgressTasks).isEmpty();
    }

    @Test
    public void saveTask_persistsTaskSuccessfully() {
        // Given
        final var task = Task.builder().title("New Task").status("PENDING").build();

        // When
        final var savedTask = this.underTest.save(task);

        // Then
        assertThat(savedTask.getId()).isNotNull();
        assertThat(savedTask.getTitle()).isEqualTo("New Task");
        assertThat(savedTask.getStatus()).isEqualTo("PENDING");
    }
}
