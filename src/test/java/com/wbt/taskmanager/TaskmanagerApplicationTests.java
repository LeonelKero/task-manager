package com.wbt.taskmanager;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.client.RestTestClient;

import com.wbt.taskmanager.model.Task;
import com.wbt.taskmanager.repository.TaskRepository;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("dev")
@AutoConfigureRestTestClient
class TaskmanagerApplicationTests {

	@Autowired
	private RestTestClient restTestClient;

	@Autowired
	private TaskRepository taskRepository;

	@BeforeEach
	void setup() {
		taskRepository.deleteAll();
		taskRepository.save(new Task("Work on integration test"));
	}

	@Test
	void contextLoads() {
	}

	@Test
	void getAllTasks_unauthenticated_returnsOk() {
		restTestClient.get().uri("/api/tasks")
				.exchange()
				.expectStatus().isOk()
				.expectBody()
				.jsonPath("$[0].title").isEqualTo("Work on integration test");
	}

	@Test
	void createTask_unauthenticated_returnsUnauthorized() {
		restTestClient.post().uri("/api/tasks")
				.body(new Task("New Task"))
				.exchange()
				.expectStatus().isUnauthorized();
	}

	@Test
	void createTask_withCorrectCredentials_returnTheCreatedTask() {
		restTestClient.post().uri("/api/tasks")
				.headers(headers -> headers.setBasicAuth("admin", "admin123"))
				.body(new Task("New Task"))
				.exchange()
				.expectStatus().isOk()
				.expectBody()
				.jsonPath("$.title").isEqualTo("New Task")
				.jsonPath("$.status").isEqualTo("PENDING");
	}
}
