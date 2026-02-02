package com.primetrade.backend.service;

import com.primetrade.backend.model.User;
import com.primetrade.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Service layer for User operations with caching support.
 * Provides a microservice-ready abstraction over the repository layer.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    /**
     * Find user by email with caching.
     * Cache key: email address
     * TTL: Configured in CacheConfig (default 30 minutes)
     */
    @Cacheable(value = "users", key = "#email", unless = "#result == null")
    @Transactional(readOnly = true)
    public Optional<User> findByEmail(String email) {
        log.debug("Fetching user from database: {}", email);
        return userRepository.findByEmail(email);
    }

    /**
     * Find user by ID.
     */
    @Cacheable(value = "users", key = "'id-' + #id", unless = "#result == null")
    @Transactional(readOnly = true)
    public Optional<User> findById(Long id) {
        log.debug("Fetching user by ID from database: {}", id);
        return userRepository.findById(id);
    }

    /**
     * Check if user exists by email.
     */
    @Transactional(readOnly = true)
    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }

    /**
     * Save user and evict cache.
     */
    @CacheEvict(value = "users", key = "#user.email")
    @Transactional
    public User save(User user) {
        log.debug("Saving user: {}", user.getEmail());
        return userRepository.save(user);
    }

    /**
     * Get all users (Admin only).
     */
    @Transactional(readOnly = true)
    public List<User> findAll() {
        log.debug("Fetching all users");
        return userRepository.findAll();
    }

    /**
     * Delete user and evict cache.
     */
    @CacheEvict(value = "users", allEntries = true)
    @Transactional
    public void deleteById(Long id) {
        log.debug("Deleting user by ID: {}", id);
        userRepository.deleteById(id);
    }

    /**
     * Update user active status.
     */
    @CacheEvict(value = "users", key = "#email")
    @Transactional
    public void updateActiveStatus(String email, boolean active) {
        userRepository.findByEmail(email).ifPresent(user -> {
            user.setActive(active);
            userRepository.save(user);
            log.info("Updated user {} active status to: {}", email, active);
        });
    }
}
