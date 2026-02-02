package com.primetrade.backend.dto;

import com.primetrade.backend.model.Task;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

public class TaskDto {

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TaskRequest {
        @NotBlank(message = "Title is required")
        @Size(min = 3, max = 100)
        private String title;

        @NotBlank(message = "Description is required")
        @Size(min = 10, max = 500)
        private String description;

        private Task.TaskStatus status;
        private Task.TaskPriority priority;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TaskResponse {
        private Long id;
        private String title;
        private String description;
        private String status;
        private String priority;
        private Long userId;
        private String userName;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
    }
}
