package com.dealership.identity.internal.config;

import com.dealership.identity.internal.entity.AppUser;
import com.dealership.identity.internal.entity.UserRole;
import com.dealership.identity.internal.repository.AppUserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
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
class AdminSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminSeeder.class);

    static final String ADMIN_EMAIL = "admin@dealership.de";

    private final AppUserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final String adminPassword;

    AdminSeeder(AppUserRepository users, PasswordEncoder passwordEncoder,
            @Value("${app.security.admin-password}") String adminPassword) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.adminPassword = adminPassword;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (users.existsByEmail(ADMIN_EMAIL)) {
            return;
        }
        users.save(new AppUser(ADMIN_EMAIL, passwordEncoder.encode(adminPassword), UserRole.ADMIN));
        log.info("Seeded admin user {}", ADMIN_EMAIL);
    }
}
