package com.primetrade.backend.service;

import com.primetrade.backend.model.Task;
import com.primetrade.backend.model.User;
import com.primetrade.backend.repository.TaskRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Service layer for Task operations with caching support.
 * Provides a microservice-ready abstraction over the repository layer.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class TaskService {

    private final TaskRepository taskRepository;

    /**
     * Get all tasks for a user with caching.
     * Cache key: userId
     * TTL: Configured in CacheConfig (default 5 minutes)
     */
    @Cacheable(value = "tasks", key = "#userId")
    @Transactional(readOnly = true)
    public List<Task> getTasksByUserId(Long userId) {
        log.debug("Fetching tasks from database for user: {}", userId);
        return taskRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    /**
     * Get task by ID.
     */
    @Cacheable(value = "task", key = "#taskId", unless = "#result == null")
    @Transactional(readOnly = true)
    public Optional<Task> getTaskById(Long taskId) {
        log.debug("Fetching task by ID from database: {}", taskId);
        return taskRepository.findById(taskId);
    }

    /**
     * Get tasks by user and status.
     */
    @Transactional(readOnly = true)
    public List<Task> getTasksByUserIdAndStatus(Long userId, Task.TaskStatus status) {
        log.debug("Fetching tasks for user {} with status {}", userId, status);
        return taskRepository.findByUserIdAndStatus(userId, status);
    }

    /**
     * Create a new task.
     * Evicts the user's task list cache.
     */
    @CacheEvict(value = "tasks", key = "#task.user.id")
    @Transactional
    public Task createTask(Task task) {
        log.debug("Creating task for user: {}", task.getUser().getId());
        return taskRepository.save(task);
    }

    /**
     * Update an existing task.
     * Evicts both the task cache and the user's task list cache.
     */
    @Caching(evict = {
        @CacheEvict(value = "tasks", key = "#task.user.id"),
        @CacheEvict(value = "task", key = "#task.id")
    })
    @Transactional
    public Task updateTask(Task task) {
        log.debug("Updating task: {}", task.getId());
        return taskRepository.save(task);
    }

    /**
     * Delete a task.
     * Evicts both the task cache and the user's task list cache.
     */
    @Caching(evict = {
        @CacheEvict(value = "tasks", key = "#userId"),
        @CacheEvict(value = "task", key = "#taskId")
    })
    @Transactional
    public void deleteTask(Long taskId, Long userId) {
        log.debug("Deleting task {} for user {}", taskId, userId);
        taskRepository.deleteById(taskId);
    }

    /**
     * Check if task belongs to user.
     */
    @Transactional(readOnly = true)
    public boolean isTaskOwnedByUser(Long taskId, Long userId) {
        return taskRepository.findById(taskId)
                .map(task -> task.getUser().getId().equals(userId))
                .orElse(false);
    }

    /**
     * Count tasks by user.
     */
    @Transactional(readOnly = true)
    public long countTasksByUserId(Long userId) {
        return taskRepository.findByUserId(userId).size();
    }
}
