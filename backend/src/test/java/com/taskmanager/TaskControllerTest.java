package com.taskmanager;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.taskmanager.dto.CreateTaskRequest;
import com.taskmanager.model.TaskPriority;
import com.taskmanager.model.TaskStatus;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class TaskControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void listTasksReturnsSeededDataAndSummary() throws Exception {
        mockMvc.perform(get("/api/tasks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tasks", hasSize(greaterThanOrEqualTo(1))))
                .andExpect(jsonPath("$.summary.total", greaterThanOrEqualTo(1)))
                .andExpect(jsonPath("$.pagination.page", is(1)));
    }

    @Test
    void createGetUpdateDeleteTaskLifecycle() throws Exception {
        CreateTaskRequest req = new CreateTaskRequest();
        req.setTitle("Integration test task");
        req.setDescription("Verify CRUD lifecycle");
        req.setStatus(TaskStatus.TODO);
        req.setPriority(TaskPriority.HIGH);
        req.setDueDate(LocalDate.now().plusDays(2));

        String responseBody = mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.task.title", is("Integration test task")))
                .andExpect(jsonPath("$.task.status", is("todo")))
                .andExpect(jsonPath("$.task.priority", is("high")))
                .andReturn()
                .getResponse()
                .getContentAsString();

        Long id = objectMapper.readTree(responseBody).path("task").path("id").asLong();

        mockMvc.perform(get("/api/tasks/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.task.id", is(id.intValue())));

        mockMvc.perform(patch("/api/tasks/" + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"done\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.task.status", is("done")));

        mockMvc.perform(delete("/api/tasks/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.deleted", is(true)));

        mockMvc.perform(get("/api/tasks/" + id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error.message", containsString("not found")));
    }

    @Test
    void createTaskWithInvalidInputReturnsBadRequest() throws Exception {
        String badPayload = "{\"title\":\"\",\"status\":\"invalid_status\",\"due_date\":\"2026-12-01\"}";
        mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(badPayload))
                .andExpect(status().isBadRequest());
    }
}
