package com.example.backend.config;

import com.example.backend.model.User;
import com.example.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Collections;

/**
 * seeds initial data into the database on startup.
 * specifically creates a default administrator if one doesn't exist.
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        String adminEmail = "admin@example.com";
        
        if (!userRepository.existsByEmail(adminEmail)) {
            log.info("Seeding initial administrator account: {}", adminEmail);
            
            User admin = new User();
            admin.setName("System Admin");
            admin.setEmail(adminEmail);
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setRoles(Collections.singleton("ROLE_ADMIN"));
            admin.setActive(true);
            
            userRepository.save(admin);
            log.info("Administrator account created with email: {}", adminEmail);
        } else {
            log.debug("Administrator account already exists. Skipping initialization.");
        }
    }
}
