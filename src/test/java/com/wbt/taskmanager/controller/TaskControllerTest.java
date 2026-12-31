package com.wbt.taskmanager.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import org.springframework.security.test.context.support.WithMockUser;
import com.wbt.taskmanager.config.TaskManagerProperties;
import com.wbt.taskmanager.model.Task;
import com.wbt.taskmanager.repository.TaskRepository;
import com.wbt.taskmanager.security.SecurityConfig;

import tools.jackson.databind.ObjectMapper;

@WebMvcTest({ TaskController.class })
@Import({ SecurityConfig.class })
public class TaskControllerTest {

    @MockitoBean
    private TaskRepository repository;

    @MockitoBean
    private TaskManagerProperties properties;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private MockMvc mockMvc;

    @Test
    public void whenGettingAllTasks_returnsAllTasksAsListWithStatus200() throws Exception {
        // Given
        final var task = Task.builder().title("Write test").status("PENDING").build();
        // When
        when(this.repository.findAll()).thenReturn(List.of(task));
        // Then
        this.mockMvc.perform(MockMvcRequestBuilders.get("/api/tasks"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(MockMvcResultMatchers.jsonPath("$[0].title").value("Write test"))
                .andExpect(MockMvcResultMatchers.jsonPath("$[0].status").value("PENDING"));
    }

    @Test
    public void gettingTaskById_withValidId_returnsTaskWithStatus200() throws Exception {
        // Given
        final var task = Task.builder().title("Write test").status("PENDING").build();
        // When
        when(this.repository.findById(1L)).thenReturn(Optional.of(task));
        // Then
        this.mockMvc.perform(MockMvcRequestBuilders.get("/api/tasks/1"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(MockMvcResultMatchers.jsonPath("$.title").value("Write test"))
                .andExpect(MockMvcResultMatchers.jsonPath("$.status").value("PENDING"));
    }

    @Test
    public void gettingTaskById_withInvalidId_returnsStatus404() throws Exception {
        // When
        when(this.repository.findById(99L)).thenReturn(Optional.empty());
        // Then
        this.mockMvc.perform(MockMvcRequestBuilders.get("/api/tasks/99"))
                .andExpect(MockMvcResultMatchers.status().isNotFound())
                .andExpect(MockMvcResultMatchers.jsonPath("$.detail").value("Task with ID 99 not found."))
                .andExpect(MockMvcResultMatchers.jsonPath("$.title").value("Task Not Found"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    public void createTask_withAdminRole_returnsCreatedTaskWithStatus201() throws Exception {
        // Given
        final var task = Task.builder().title("Write test").status("PENDING").build();
        // When
        when(this.repository.save(any(Task.class))).thenReturn(task);
        // Then
        this.mockMvc.perform(MockMvcRequestBuilders.post("/api/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content(this.objectMapper.writeValueAsString(task)))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(MockMvcResultMatchers.jsonPath("$.title").value("Write test"));
    }

    @Test
    public void createTask_withoutAdminRole_returnsUnauthorized() throws Exception {
        // Given
        final var task = Task.builder().title("Write test").status("PENDING").build();
        // Then
        this.mockMvc.perform(MockMvcRequestBuilders.post("/api/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content(this.objectMapper.writeValueAsString(task)))
                .andExpect(MockMvcResultMatchers.status().isUnauthorized());
    }
}
