package com.example.hotelbookingsystem.security;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private static final String ADMIN_EMAIL = "admin@hotel.com";
    private static final String ADMIN_PASSWORD = "admin123";

    private final UserService userService;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (userService.findByEmail(ADMIN_EMAIL) != null) {
            return;
        }

        User admin = new User();
        admin.setName("Admin");
        admin.setEmail(ADMIN_EMAIL);
        admin.setPassword(passwordEncoder.encode(ADMIN_PASSWORD));
        admin.getRoles().add("ROLE_ADMIN");
        userService.signup(admin);

        log.info("Default admin account created: {}", ADMIN_EMAIL);
    }
}
