package com.my_housing.rental_backend.seeder;

import com.my_housing.rental_backend.core.role.entity.Role;
import com.my_housing.rental_backend.core.role.repo.RoleRepository;
import com.my_housing.rental_backend.enums.RoleName;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.Arrays;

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