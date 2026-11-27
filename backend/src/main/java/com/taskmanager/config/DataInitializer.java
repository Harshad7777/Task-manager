package com.taskmanager.config;

import com.taskmanager.dto.CreateTaskRequest;
import com.taskmanager.model.TaskPriority;
import com.taskmanager.model.TaskStatus;
import com.taskmanager.repository.TaskRepository;
import com.taskmanager.service.TaskService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.LocalDate;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initDatabase(TaskRepository repository, TaskService taskService) {
        return args -> {
            if (repository.count() == 0) {
                LocalDate today = LocalDate.now();

                CreateTaskRequest t1 = new CreateTaskRequest();
                t1.setTitle("Design system architecture diagram");
                t1.setDescription("Draft component boundaries, REST endpoints, and database schema for team review.");
                t1.setStatus(TaskStatus.DONE);
                t1.setPriority(TaskPriority.HIGH);
                t1.setDueDate(today.minusDays(2));
                taskService.createTask(t1);

                CreateTaskRequest t2 = new CreateTaskRequest();
                t2.setTitle("Implement task filtering and sorting");
                t2.setDescription("Add status, priority, and date sorting filters on frontend and backend.");
                t2.setStatus(TaskStatus.IN_PROGRESS);
                t2.setPriority(TaskPriority.HIGH);
                t2.setDueDate(today.plusDays(1));
                taskService.createTask(t2);

                CreateTaskRequest t3 = new CreateTaskRequest();
                t3.setTitle("Write unit and integration tests");
                t3.setDescription("Cover API endpoints with Spring Boot Test and edge case validations.");
                t3.setStatus(TaskStatus.TODO);
                t3.setPriority(TaskPriority.MEDIUM);
                t3.setDueDate(today.plusDays(3));
                taskService.createTask(t3);

                CreateTaskRequest t4 = new CreateTaskRequest();
                t4.setTitle("Configure Docker and production profile");
                t4.setDescription("Set up multi-stage Docker build and compose configuration for local deployment.");
                t4.setStatus(TaskStatus.TODO);
                t4.setPriority(TaskPriority.LOW);
                t4.setDueDate(today.plusDays(5));
                taskService.createTask(t4);

                CreateTaskRequest t5 = new CreateTaskRequest();
                t5.setTitle("Submit project repository and documentation");
                t5.setDescription("Complete README instructions, record screenshots, and verify public repo access.");
                t5.setStatus(TaskStatus.TODO);
                t5.setPriority(TaskPriority.HIGH);
                t5.setDueDate(today.minusDays(1)); // Overdue example
                taskService.createTask(t5);
            }
        };
    }
}
