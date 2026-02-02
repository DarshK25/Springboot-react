package com.primetrade.backend.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.actuate.health.HealthEndpoint;
import org.springframework.boot.actuate.health.Status;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.sql.DataSource;
import java.sql.Connection;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Health check endpoints for container orchestration and load balancing.
 * Provides liveness and readiness probes compatible with Kubernetes/Docker.
 */
@RestController
@RequestMapping("/api/health")
@Tag(name = "Health", description = "Health Check APIs for monitoring and load balancing")
public class HealthController {

    @Autowired(required = false)
    private HealthEndpoint healthEndpoint;

    @Autowired
    private DataSource dataSource;

    /**
     * Basic health check - returns UP if application is running.
     * Used by load balancers for routing decisions.
     */
    @GetMapping
    @Operation(summary = "Get application health status")
    public ResponseEntity<Map<String, Object>> health() {
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("status", "UP");
        response.put("timestamp", Instant.now().toString());
        response.put("service", "backend-api");
        
        // Include detailed health if actuator is available
        if (healthEndpoint != null) {
            Status status = healthEndpoint.health().getStatus();
            response.put("status", status.getCode());
        }
        
        return ResponseEntity.ok(response);
    }

    /**
     * Liveness probe - checks if the application is alive.
     * Kubernetes uses this to know when to restart a container.
     */
    @GetMapping("/live")
    @Operation(summary = "Liveness probe for container orchestration")
    public ResponseEntity<Map<String, String>> liveness() {
        Map<String, String> response = new LinkedHashMap<>();
        response.put("status", "UP");
        response.put("timestamp", Instant.now().toString());
        return ResponseEntity.ok(response);
    }

    /**
     * Readiness probe - checks if the application is ready to serve traffic.
     * Kubernetes uses this to know when to add the container to load balancer.
     * Checks database connectivity.
     */
    @GetMapping("/ready")
    @Operation(summary = "Readiness probe for container orchestration")
    public ResponseEntity<Map<String, Object>> readiness() {
        Map<String, Object> response = new LinkedHashMap<>();
        
        boolean dbHealthy = checkDatabaseHealth();
        
        response.put("status", dbHealthy ? "UP" : "DOWN");
        response.put("timestamp", Instant.now().toString());
        
        Map<String, String> components = new LinkedHashMap<>();
        components.put("database", dbHealthy ? "UP" : "DOWN");
        response.put("components", components);
        
        if (!dbHealthy) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(response);
        }
        
        return ResponseEntity.ok(response);
    }

    /**
     * Detailed health with component status.
     */
    @GetMapping("/detailed")
    @Operation(summary = "Detailed health with component status")
    public ResponseEntity<Map<String, Object>> detailedHealth() {
        Map<String, Object> response = new LinkedHashMap<>();
        
        boolean dbHealthy = checkDatabaseHealth();
        boolean overallHealthy = dbHealthy;
        
        response.put("status", overallHealthy ? "UP" : "DOWN");
        response.put("timestamp", Instant.now().toString());
        
        Map<String, Object> components = new LinkedHashMap<>();
        
        // Database health
        Map<String, String> dbStatus = new LinkedHashMap<>();
        dbStatus.put("status", dbHealthy ? "UP" : "DOWN");
        components.put("database", dbStatus);
        
        // JVM health
        Map<String, Object> jvmStatus = new LinkedHashMap<>();
        jvmStatus.put("status", "UP");
        jvmStatus.put("freeMemory", Runtime.getRuntime().freeMemory() / (1024 * 1024) + " MB");
        jvmStatus.put("maxMemory", Runtime.getRuntime().maxMemory() / (1024 * 1024) + " MB");
        jvmStatus.put("totalMemory", Runtime.getRuntime().totalMemory() / (1024 * 1024) + " MB");
        components.put("jvm", jvmStatus);
        
        response.put("components", components);
        
        return ResponseEntity.ok(response);
    }

    private boolean checkDatabaseHealth() {
        try (Connection connection = dataSource.getConnection()) {
            return connection.isValid(5);
        } catch (Exception e) {
            return false;
        }
    }
}
