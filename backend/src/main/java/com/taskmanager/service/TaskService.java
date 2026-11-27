package com.taskmanager.service;

import com.taskmanager.dto.CreateTaskRequest;
import com.taskmanager.dto.TaskListResponseDto;
import com.taskmanager.dto.TaskSummaryDto;
import com.taskmanager.dto.UpdateTaskRequest;
import com.taskmanager.exception.ResourceNotFoundException;
import com.taskmanager.model.Task;
import com.taskmanager.model.TaskPriority;
import com.taskmanager.model.TaskStatus;
import com.taskmanager.repository.TaskRepository;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class TaskService {

    private final TaskRepository taskRepository;

    public TaskService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    @Transactional(readOnly = true)
    public TaskListResponseDto listTasks(
            Long userId,
            String statusStr,
            String priorityStr,
            String search,
            String sortBy,
            String sortOrder,
            int page,
            int limit
    ) {
        final TaskStatus statusFilter = (statusStr != null && !statusStr.trim().isEmpty())
                ? TaskStatus.fromValue(statusStr)
                : null;

        final TaskPriority priorityFilter = (priorityStr != null && !priorityStr.trim().isEmpty())
                ? TaskPriority.fromValue(priorityStr)
                : null;

        Specification<Task> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.equal(root.get("userId"), userId));

            if (statusFilter != null) {
                predicates.add(cb.equal(root.get("status"), statusFilter));
            }
            if (priorityFilter != null) {
                predicates.add(cb.equal(root.get("priority"), priorityFilter));
            }
            if (search != null && !search.trim().isEmpty()) {
                String pattern = "%" + search.trim().toLowerCase() + "%";
                predicates.add(cb.like(cb.lower(root.get("title")), pattern));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        String sortProp = "createdAt";
        if ("due_date".equalsIgnoreCase(sortBy)) {
            sortProp = "dueDate";
        } else if ("priority".equalsIgnoreCase(sortBy)) {
            sortProp = "priority";
        } else if ("created_at".equalsIgnoreCase(sortBy)) {
            sortProp = "createdAt";
        } else if ("title".equalsIgnoreCase(sortBy)) {
            sortProp = "title";
        }

        Sort.Direction direction = "asc".equalsIgnoreCase(sortOrder) ? Sort.Direction.ASC : Sort.Direction.DESC;
        Sort sort = Sort.by(direction, sortProp);

        int safePage = Math.max(1, page);
        int safeLimit = Math.max(1, Math.min(100, limit));
        Pageable pageable = PageRequest.of(safePage - 1, safeLimit, sort);

        Page<Task> taskPage = taskRepository.findAll(spec, pageable);

        long totalCount = taskRepository.countByUserId(userId);
        long todoCount = taskRepository.countByUserIdAndStatus(userId, TaskStatus.TODO);
        long inProgressCount = taskRepository.countByUserIdAndStatus(userId, TaskStatus.IN_PROGRESS);
        long doneCount = taskRepository.countByUserIdAndStatus(userId, TaskStatus.DONE);
        long overdueCount = taskRepository.countOverdueTasksByUserId(userId, LocalDate.now());

        TaskSummaryDto summary = new TaskSummaryDto(
                totalCount,
                todoCount,
                inProgressCount,
                doneCount,
                overdueCount
        );

        TaskListResponseDto.PaginationMetaDto paginationMeta = new TaskListResponseDto.PaginationMetaDto(
                safePage,
                safeLimit,
                taskPage.getTotalElements(),
                taskPage.getTotalPages() == 0 ? 1 : taskPage.getTotalPages()
        );

        return new TaskListResponseDto(taskPage.getContent(), paginationMeta, summary);
    }

    @Transactional(readOnly = true)
    public Task getTaskById(Long userId, Long id) {
        return taskRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Task with id " + id + " was not found"));
    }

    @Transactional
    public Task createTask(Long userId, CreateTaskRequest request) {
        Task task = new Task(
                request.getTitle().trim(),
                request.getDescription() != null ? request.getDescription().trim() : "",
                request.getStatus(),
                request.getPriority(),
                request.getDueDate(),
                userId
        );
        return taskRepository.save(task);
    }

    @Transactional
    public Task updateTask(Long userId, Long id, UpdateTaskRequest request) {
        Task task = getTaskById(userId, id);

        if (request.getTitle() != null) {
            String trimmed = request.getTitle().trim();
            if (trimmed.isEmpty()) {
                throw new IllegalArgumentException("Title cannot be empty");
            }
            task.setTitle(trimmed);
        }

        if (request.getDescription() != null) {
            task.setDescription(request.getDescription().trim());
        }

        if (request.getStatus() != null) {
            task.setStatus(request.getStatus());
        }

        if (request.getPriority() != null) {
            task.setPriority(request.getPriority());
        }

        if (request.getDueDate() != null) {
            task.setDueDate(request.getDueDate());
        }

        return taskRepository.save(task);
    }

    @Transactional
    public boolean deleteTask(Long userId, Long id) {
        Task task = getTaskById(userId, id);
        taskRepository.delete(task);
        return true;
    }
}
