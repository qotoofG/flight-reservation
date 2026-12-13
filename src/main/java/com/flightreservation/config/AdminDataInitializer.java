
package com.flightreservation.config;

import com.flightreservation.entity.AdminUser;
import com.flightreservation.repository.AdminUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@Profile("!test")
@RequiredArgsConstructor
public class AdminDataInitializer implements CommandLineRunner {

    private final AdminUserRepository repo;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {

        String email = requireEnv("INITIAL_ADMIN_EMAIL");

        // Check whether the initial admin already exists.
        if (repo.findByEmail(email).isPresent()) {
            System.out.println("Initial admin already exists. Skipping creation.");
            return;
        }

        // Read the remaining admin details.
        String firstName = requireEnv("INITIAL_ADMIN_FIRST_NAME");
        String lastName = requireEnv("INITIAL_ADMIN_LAST_NAME");
        String rawPassword = requireEnv("INITIAL_ADMIN_PASSWORD");

        // Encode the password before saving.
        String encodedPassword = passwordEncoder.encode(rawPassword);

        AdminUser admin = AdminUser.builder()
                .firstName(firstName)
                .lastName(lastName)
                .email(email)
                .passwordHash(encodedPassword)
                .build();

        repo.save(admin);

        System.out.println("Initial admin account created successfully.");
    }

    private String requireEnv(String name) {
        String value = System.getenv(name);

        if (value == null || value.isBlank()) {
            throw new IllegalStateException(
                    "Missing required environment variable: " + name
            );
        }

        return value;
    }
}
