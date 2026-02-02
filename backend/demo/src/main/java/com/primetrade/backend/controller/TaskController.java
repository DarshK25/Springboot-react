package com.primetrade.backend.controller;

import com.primetrade.backend.dto.ApiResponse;
import com.primetrade.backend.dto.TaskDto;
import com.primetrade.backend.model.Task;
import com.primetrade.backend.model.User;
import com.primetrade.backend.service.TaskService;
import com.primetrade.backend.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * REST controller for Task management.
 * Supports full CRUD operations with caching via service layer.
 */
@RestController
@RequestMapping("/api/v1/tasks")
@Tag(name = "Tasks", description = "Task Management APIs")
@SecurityRequirement(name = "bearerAuth")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class TaskController {

    private final TaskService taskService;
    private final UserService userService;

    @PostMapping
    @Operation(summary = "Create a new task")
    public ResponseEntity<ApiResponse<TaskDto.TaskResponse>> createTask(
            @Valid @RequestBody TaskDto.TaskRequest request,
            Authentication authentication) {

        User user = getUserFromAuth(authentication);

        Task task = new Task();
        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        task.setStatus(request.getStatus() != null ? request.getStatus() : Task.TaskStatus.PENDING);
        task.setPriority(request.getPriority() != null ? request.getPriority() : Task.TaskPriority.MEDIUM);
        task.setUser(user);

        Task savedTask = taskService.createTask(task);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Task created successfully", mapToResponse(savedTask)));
    }

    @GetMapping
    @Operation(summary = "Get all tasks for current user")
    public ResponseEntity<ApiResponse<List<TaskDto.TaskResponse>>> getAllTasks(Authentication authentication) {
        User user = getUserFromAuth(authentication);
        
        List<TaskDto.TaskResponse> tasks = taskService.getTasksByUserId(user.getId())
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());

        return ResponseEntity.ok(ApiResponse.success("Tasks retrieved successfully", tasks));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get task by ID")
    public ResponseEntity<ApiResponse<TaskDto.TaskResponse>> getTaskById(
            @PathVariable Long id,
            Authentication authentication) {

        User user = getUserFromAuth(authentication);
        
        Task task = taskService.getTaskById(id)
                .orElseThrow(() -> new RuntimeException("Task not found"));

        // Check if task belongs to current user
        if (!task.getUser().getId().equals(user.getId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(ApiResponse.error("You don't have permission to access this task"));
        }

        return ResponseEntity.ok(ApiResponse.success("Task retrieved successfully", mapToResponse(task)));
    }

    @GetMapping("/status/{status}")
    @Operation(summary = "Get tasks by status")
    public ResponseEntity<ApiResponse<List<TaskDto.TaskResponse>>> getTasksByStatus(
            @PathVariable String status,
            Authentication authentication) {

        User user = getUserFromAuth(authentication);
        Task.TaskStatus taskStatus = Task.TaskStatus.valueOf(status.toUpperCase());
        
        List<TaskDto.TaskResponse> tasks = taskService.getTasksByUserIdAndStatus(user.getId(), taskStatus)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());

        return ResponseEntity.ok(ApiResponse.success("Tasks retrieved successfully", tasks));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update task")
    public ResponseEntity<ApiResponse<TaskDto.TaskResponse>> updateTask(
            @PathVariable Long id,
            @Valid @RequestBody TaskDto.TaskRequest request,
            Authentication authentication) {

        User user = getUserFromAuth(authentication);
        
        Task task = taskService.getTaskById(id)
                .orElseThrow(() -> new RuntimeException("Task not found"));

        // Check if task belongs to current user
        if (!task.getUser().getId().equals(user.getId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(ApiResponse.error("You don't have permission to update this task"));
        }

        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        if (request.getStatus() != null) {
            task.setStatus(request.getStatus());
        }
        if (request.getPriority() != null) {
            task.setPriority(request.getPriority());
        }

        Task updatedTask = taskService.updateTask(task);

        return ResponseEntity.ok(ApiResponse.success("Task updated successfully", mapToResponse(updatedTask)));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete task")
    public ResponseEntity<ApiResponse<Void>> deleteTask(
            @PathVariable Long id,
            Authentication authentication) {

        User user = getUserFromAuth(authentication);
        
        Task task = taskService.getTaskById(id)
                .orElseThrow(() -> new RuntimeException("Task not found"));

        // Check if task belongs to current user
        if (!task.getUser().getId().equals(user.getId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(ApiResponse.error("You don't have permission to delete this task"));
        }

        taskService.deleteTask(id, user.getId());

        return ResponseEntity.ok(ApiResponse.success("Task deleted successfully", null));
    }

    private User getUserFromAuth(Authentication authentication) {
        String email = authentication.getName();
        return userService.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    private TaskDto.TaskResponse mapToResponse(Task task) {
        return new TaskDto.TaskResponse(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.getStatus().name(),
                task.getPriority().name(),
                task.getUser().getId(),
                task.getUser().getName(),
                task.getCreatedAt(),
                task.getUpdatedAt()
        );
    }
}
