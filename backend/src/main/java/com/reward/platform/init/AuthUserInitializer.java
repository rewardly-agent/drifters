package com.reward.platform.init;

import com.reward.platform.entity.AuthUser;
import com.reward.platform.enums.Role;
import com.reward.platform.repository.AuthUserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@RequiredArgsConstructor
@Order(1)
public class AuthUserInitializer implements CommandLineRunner {

    private final AuthUserRepository authUserRepository;
    private final PasswordEncoder    passwordEncoder;

    @Value("${admin.username:admin}")
    private String defaultUsername;

    @Value("${admin.password:Admin@123}")
    private String defaultPassword;

    @Override
    public void run(String... args) {
        if (authUserRepository.count() > 0) {
            log.info("Auth users already exist — skipping seed.");
            return;
        }

        AuthUser admin = new AuthUser(
                defaultUsername,
                passwordEncoder.encode(defaultPassword),
                "admin@rewardly.local",
                Role.ADMIN);
        authUserRepository.save(admin);

        log.info("========================================");
        log.info("  Default admin account created:");
        log.info("  Username : {}", defaultUsername);
        log.info("  Password : {}", defaultPassword);
        log.info("  Role     : ADMIN");
        log.info("  Change this via PUT /api/auth/users/{username}/password");
        log.info("========================================");
    }
}
