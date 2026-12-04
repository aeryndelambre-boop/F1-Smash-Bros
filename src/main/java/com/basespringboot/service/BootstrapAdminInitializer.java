package com.basespringboot.service;

import com.basespringboot.entity.AppRole;
import com.basespringboot.entity.AppUser;
import com.basespringboot.repository.AppUserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;

@Component
public class BootstrapAdminInitializer implements ApplicationRunner {

    private static final Logger logger = LoggerFactory.getLogger(BootstrapAdminInitializer.class);

    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final String username;
    private final String password;

    public BootstrapAdminInitializer(
            AppUserRepository appUserRepository,
            PasswordEncoder passwordEncoder,
            @Value("${app.bootstrap-admin.username:}") String username,
            @Value("${app.bootstrap-admin.password:}") String password) {
        this.appUserRepository = appUserRepository;
        this.passwordEncoder = passwordEncoder;
        this.username = username;
        this.password = password;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (username.isBlank() && password.isBlank()) {
            logger.warn("No bootstrap admin configured; set BOOTSTRAP_ADMIN_USERNAME and BOOTSTRAP_ADMIN_PASSWORD");
            return;
        }
        if (username.isBlank() || password.isBlank()) {
            throw new IllegalStateException("Both bootstrap admin username and password must be configured");
        }
        if (password.length() < 12 || password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalStateException(
                    "Bootstrap admin password must be at least 12 characters and at most 72 UTF-8 bytes");
        }

        String normalizedUsername = AuthService.normalizeUsername(username);
        appUserRepository.findByUsername(normalizedUsername).ifPresentOrElse(
                existing -> {
                    if (existing.getRole() != AppRole.ADMIN) {
                        throw new IllegalStateException(
                                "Bootstrap admin username is already assigned to a non-admin user");
                    }
                },
                () -> {
                    appUserRepository.save(new AppUser(
                            normalizedUsername, passwordEncoder.encode(password), AppRole.ADMIN));
                    logger.info("Created bootstrap administrator '{}'", normalizedUsername);
                });
    }
}
