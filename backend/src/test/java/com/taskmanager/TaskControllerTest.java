package com.taskmanager;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.taskmanager.dto.CreateTaskRequest;
import com.taskmanager.dto.LoginRequest;
import com.taskmanager.dto.RegisterRequest;
import com.taskmanager.model.TaskPriority;
import com.taskmanager.model.TaskStatus;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.UUID;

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

    private String registerAndGetToken(String name, String email, String password) throws Exception {
        RegisterRequest reg = new RegisterRequest();
        reg.setName(name);
        reg.setEmail(email);
        reg.setPassword(password);

        String body = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(reg)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token", not(emptyOrNullString())))
                .andExpect(jsonPath("$.user.email", is(email.toLowerCase())))
                .andReturn()
                .getResponse()
                .getContentAsString();

        JsonNode node = objectMapper.readTree(body);
        return node.path("token").asText();
    }

    @Test
    void healthEndpointIsPublicAndUnauthenticatedTasksReturn401() throws Exception {
        mockMvc.perform(get("/api/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("ok")));

        mockMvc.perform(get("/api/tasks"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void registerLoginAndMeFlow() throws Exception {
        String email = "alice-" + UUID.randomUUID() + "@example.com";
        String token = registerAndGetToken("Alice", email, "secret123");

        // Duplicate registration fails
        RegisterRequest dup = new RegisterRequest();
        dup.setName("Alice 2");
        dup.setEmail(email);
        dup.setPassword("secret123");
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dup)))
                .andExpect(status().isBadRequest());

        // Login succeeds
        LoginRequest login = new LoginRequest();
        login.setEmail(email);
        login.setPassword("secret123");
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(login)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token", not(emptyOrNullString())));

        // Wrong password returns 401
        login.setPassword("wrongpass");
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(login)))
                .andExpect(status().isUnauthorized());

        // /api/auth/me returns authenticated user
        mockMvc.perform(get("/api/auth/me")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.user.name", is("Alice")));
    }

    @Test
    void authenticatedCrudLifecycleAndUserIsolation() throws Exception {
        String tokenA = registerAndGetToken("User A", "usera-" + UUID.randomUUID() + "@example.com", "pass1234");
        String tokenB = registerAndGetToken("User B", "userb-" + UUID.randomUUID() + "@example.com", "pass1234");

        // User A creates a task
        CreateTaskRequest req = new CreateTaskRequest();
        req.setTitle("Private task A");
        req.setDescription("Only User A should see this");
        req.setStatus(TaskStatus.TODO);
        req.setPriority(TaskPriority.HIGH);
        req.setDueDate(LocalDate.now().plusDays(2));

        String responseBody = mockMvc.perform(post("/api/tasks")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.task.title", is("Private task A")))
                .andReturn()
                .getResponse()
                .getContentAsString();

        Long id = objectMapper.readTree(responseBody).path("task").path("id").asLong();

        // User B cannot access User A's task
        mockMvc.perform(get("/api/tasks/" + id)
                        .header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isNotFound());

        // User A can read, update, and delete
        mockMvc.perform(get("/api/tasks/" + id)
                        .header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.task.id", is(id.intValue())));

        mockMvc.perform(patch("/api/tasks/" + id)
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"done\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.task.status", is("done")));

        mockMvc.perform(delete("/api/tasks/" + id)
                        .header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.deleted", is(true)));
    }
}
