package com.dealership.identity.internal.config;

import com.dealership.identity.internal.entity.AppUser;
import com.dealership.identity.internal.entity.UserRole;
import com.dealership.identity.internal.repository.AppUserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Seeds the admin account on startup if it doesn't exist. The password is
 * environment-configurable; the BCrypt hash is computed at runtime instead of
 * baking one into a migration.
 */
@Component
@RequiredArgsConstructor
@Slf4j
class AdminSeeder implements ApplicationRunner {

    static final String ADMIN_EMAIL = "admin@dealership.de";

    private final AppUserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final SecurityProperties properties;

    @Override
    public void run(ApplicationArguments args) {
        if (users.existsByEmail(ADMIN_EMAIL)) {
            return;
        }
        users.save(new AppUser(ADMIN_EMAIL, passwordEncoder.encode(properties.adminPassword()), UserRole.ADMIN));
        log.info("Seeded admin user {}", ADMIN_EMAIL);
    }
}
