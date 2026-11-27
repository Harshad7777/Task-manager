package com.taskmanager.service;

import com.taskmanager.dto.AuthResponse;
import com.taskmanager.dto.LoginRequest;
import com.taskmanager.dto.RegisterRequest;
import com.taskmanager.model.Task;
import com.taskmanager.model.TaskPriority;
import com.taskmanager.model.TaskStatus;
import com.taskmanager.model.User;
import com.taskmanager.repository.TaskRepository;
import com.taskmanager.repository.UserRepository;
import com.taskmanager.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final TaskRepository taskRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(
            UserRepository userRepository,
            TaskRepository taskRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService
    ) {
        this.userRepository = userRepository;
        this.taskRepository = taskRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String email = request.getEmail().trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new IllegalArgumentException("An account with this email already exists");
        }

        String hash = passwordEncoder.encode(request.getPassword());
        User user = new User(request.getName().trim(), email, hash);
        User saved = userRepository.save(user);

        seedStarterTasks(saved.getId());

        String token = jwtService.generateToken(saved.getId(), saved.getEmail());
        return new AuthResponse(token, toUserDto(saved));
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        String email = request.getEmail().trim().toLowerCase();
        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new SecurityException("Invalid email or password"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new SecurityException("Invalid email or password");
        }

        String token = jwtService.generateToken(user.getId(), user.getEmail());
        return new AuthResponse(token, toUserDto(user));
    }

    public AuthResponse.UserDto toUserDto(User user) {
        return new AuthResponse.UserDto(user.getId(), user.getName(), user.getEmail());
    }

    private void seedStarterTasks(Long userId) {
        LocalDate today = LocalDate.now();
        List<Task> starters = List.of(
                new Task("Plan your daily priorities", "Review top goals and set due dates for the week.", TaskStatus.TODO, TaskPriority.HIGH, today.plusDays(1), userId),
                new Task("Explore status and priority filters", "Use the filter bar above to search by title or sort tasks.", TaskStatus.IN_PROGRESS, TaskPriority.MEDIUM, today.plusDays(2), userId),
                new Task("Complete your first task", "Use the status dropdown on any task card to mark it Done.", TaskStatus.DONE, TaskPriority.LOW, today, userId)
        );
        taskRepository.saveAll(starters);
    }
}
