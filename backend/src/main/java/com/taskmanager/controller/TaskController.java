package com.taskmanager.controller;

import com.taskmanager.dto.CreateTaskRequest;
import com.taskmanager.dto.TaskListResponseDto;
import com.taskmanager.dto.UpdateTaskRequest;
import com.taskmanager.model.Task;
import com.taskmanager.service.TaskService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/tasks")
@CrossOrigin(origins = "*")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @GetMapping
    public ResponseEntity<TaskListResponseDto> listTasks(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String priority,
            @RequestParam(required = false) String search,
            @RequestParam(required = false, defaultValue = "created_at") String sortBy,
            @RequestParam(required = false, defaultValue = "desc") String sortOrder,
            @RequestParam(required = false, defaultValue = "1") int page,
            @RequestParam(required = false, defaultValue = "10") int limit
    ) {
        TaskListResponseDto response = taskService.listTasks(
                status, priority, search, sortBy, sortOrder, page, limit
        );
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getTaskById(@PathVariable Long id) {
        Task task = taskService.getTaskById(id);
        return ResponseEntity.ok(Map.of("task", task));
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> createTask(@Valid @RequestBody CreateTaskRequest request) {
        Task created = taskService.createTask(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("task", created));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> updateTaskFull(
            @PathVariable Long id,
            @Valid @RequestBody CreateTaskRequest request
    ) {
        UpdateTaskRequest updateReq = new UpdateTaskRequest();
        updateReq.setTitle(request.getTitle());
        updateReq.setDescription(request.getDescription());
        updateReq.setStatus(request.getStatus());
        updateReq.setPriority(request.getPriority());
        updateReq.setDueDate(request.getDueDate());

        Task updated = taskService.updateTask(id, updateReq);
        return ResponseEntity.ok(Map.of("task", updated));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<Map<String, Object>> updateTaskPartial(
            @PathVariable Long id,
            @RequestBody UpdateTaskRequest request
    ) {
        Task updated = taskService.updateTask(id, request);
        return ResponseEntity.ok(Map.of("task", updated));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteTask(@PathVariable Long id) {
        taskService.deleteTask(id);
        return ResponseEntity.ok(Map.of("deleted", true, "id", id));
    }
}
