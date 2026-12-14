package com.my_housing.rental_backend.core.user.service.impl;

import com.my_housing.rental_backend.core.role.repo.RoleRepository;
import com.my_housing.rental_backend.core.user.dto.UserRequestDto;
import com.my_housing.rental_backend.core.user.service.UserService;
import com.my_housing.rental_backend.core.userInfo.entity.User;
import com.my_housing.rental_backend.core.userInfo.repo.UserRepository;
import com.my_housing.rental_backend.enums.RoleName;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    private final PasswordEncoder passwordEncoder;

    private final RoleRepository roleRepository;

    @Override
    public void registerTenant(UserRequestDto dto) {
        log.info("Register user with mail:{}",dto.getEmail());
        User user=User.builder()
                .email(dto.getEmail())
                .username(dto.getUsername())
                .password(passwordEncoder.encode("password"))
                .phone(dto.getPhone())
                .build();

        user.addRole(roleRepository.findByName(RoleName.OWNER).orElseThrow());


        userRepository.save(user);

        log.info("User registration Successful with mail:{}",dto.getEmail());

    }

}
