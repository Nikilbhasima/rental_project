package com.example.auth_server.user.seeder;

import com.example.auth_server.user.entity.User;
import com.example.auth_server.user.enums.RoleName;
import com.example.auth_server.user.repo.RoleRepository;
import com.example.auth_server.user.repo.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.Instant;

/**
 * @author Anish Shrestha
 * @version 1.0.0
 * @since 2026-04-30
 */
@Component
@Profile("local")
@Order(2)
@RequiredArgsConstructor
public class UserSeeder implements CommandLineRunner {
    private final UserRepository users;
    private final RoleRepository roles;
    private final PasswordEncoder encoder;

    @Override
    public void run(String... args) {
        if (users.existsByUsername("anish")) return;

        User user = new User();
        user.setUsername("anish");
        user.setEmail("anish@example.com");
        user.setPassword(encoder.encode("password"));
        user.setEmailVerified(true);
        user.setPasswordChangedAt(Instant.now());
        user.addRole(roles.findByName(RoleName.USER).orElseThrow());
        users.save(user);
    }
}

