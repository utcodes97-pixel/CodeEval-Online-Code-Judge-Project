package com.oj.judge.config;

import com.oj.judge.user.entity.Role;
import com.oj.judge.user.entity.User;
import com.oj.judge.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Ensures a bootstrap ADMIN account exists on first startup so the platform
 * can be managed immediately. Idempotent: does nothing if the user is present.
 */
@Slf4j
@Component
@Order(1)
@RequiredArgsConstructor
public class AdminBootstrap implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${oj.admin.username}")
    private String adminUsername;
    @Value("${oj.admin.email}")
    private String adminEmail;
    @Value("${oj.admin.password}")
    private String adminPassword;

    @Override
    public void run(String... args) {
        if (userRepository.existsByUsername(adminUsername) || userRepository.existsByEmail(adminEmail)) {
            log.info("Bootstrap admin already present; skipping creation.");
            return;
        }
        User admin = User.builder()
                .username(adminUsername)
                .email(adminEmail)
                .passwordHash(passwordEncoder.encode(adminPassword))
                .role(Role.ADMIN)
                .fullName("Platform Administrator")
                .emailVerified(true)
                .enabled(true)
                .build();
        userRepository.save(admin);
        log.info("Bootstrap admin '{}' created.", adminUsername);
    }
}
