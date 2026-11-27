package com.example.auth_server.user.seeder;

import com.example.auth_server.user.entity.Role;
import com.example.auth_server.user.enums.RoleName;
import com.example.auth_server.user.repo.RoleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.Arrays;

/**
 * @author Anish Shrestha
 * @version 1.0.0
 * @since 10/9/26
 */
@Component
@Order(1)
@RequiredArgsConstructor
public class RoleSeeder implements CommandLineRunner {
    private final RoleRepository roles;

    @Override
    public void run(String... args) {
        Arrays.stream(RoleName.values())
                .filter(name -> !roles.existsByName(name))
                .forEach(name -> roles.save(
                        Role.builder()
                                .name(name)
                                .build()
                ));
    }
}