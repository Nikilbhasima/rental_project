package com.my_housing.rental_backend.seeder;

import com.my_housing.rental_backend.core.role.repo.RoleRepository;
import com.my_housing.rental_backend.core.userInfo.entity.User;
import com.my_housing.rental_backend.core.userInfo.repo.UserRepository;
import com.my_housing.rental_backend.enums.RoleName;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
@Order(2)
@RequiredArgsConstructor
public class UserSeeder implements CommandLineRunner {
    private final UserRepository users;
    private final RoleRepository roles;
    private final PasswordEncoder encoder;

    @Override
    public void run(String... args) {
        if (users.existsByUsername("nikil")) return;

        User user = new User();
        user.setUsername("nikil");
        user.setEmail("nikil@yopmail.com");
        user.setPassword(encoder.encode("password"));
        user.setEmailVerified(true);
        user.setPasswordChangedAt(Instant.now());
        user.addRole(roles.findByName(RoleName.OWNER).orElseThrow());
        users.save(user);
    }

}