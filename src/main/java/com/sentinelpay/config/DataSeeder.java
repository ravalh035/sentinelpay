package com.sentinelpay.config;

import com.sentinelpay.user.Role;
import com.sentinelpay.user.User;
import com.sentinelpay.user.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Seeds demo users on first boot so the API can be tried immediately.
 * Passwords are BCrypt-hashed here rather than in SQL. Demo credentials only —
 * never ship default accounts to production.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        seed("admin@sentinelpay.dev",   "Admin User",    Role.ADMIN,   "admin12345");
        seed("analyst@sentinelpay.dev", "Fraud Analyst", Role.ANALYST, "analyst12345");
        seed("user@sentinelpay.dev",    "Demo User",     Role.USER,    "user12345");
    }

    private void seed(String email, String name, Role role, String rawPassword) {
        if (userRepository.existsByEmail(email)) {
            return;
        }
        userRepository.save(User.builder()
                .email(email)
                .fullName(name)
                .role(role)
                .enabled(true)
                .passwordHash(passwordEncoder.encode(rawPassword))
                .build());
        log.info("Seeded {} user: {}", role, email);
    }
}
