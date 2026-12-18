package com.my_housing.rental_backend.core.user.service.impl;

import com.my_housing.rental_backend.core.tenant.service.TenantService;
import com.my_housing.rental_backend.core.user.dto.UserRequestDto;
import com.my_housing.rental_backend.core.user.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Legacy entry point used by oid_frontend: POST /user/register (multipart).
 * Delegates to TenantService so the account gets the TENANT role and a generated
 * password (previously this created an OWNER with the hard-coded password "password").
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class UserServiceImpl implements UserService {

    private final TenantService tenantService;

    @Override
    public TenantService.CreatedTenant registerTenant(UserRequestDto dto) {
        log.info("Register tenant with mail: {}", dto.getEmail());
        var created = tenantService.createTenant(dto.getPhone(), dto.getEmail(), dto.getUsername(), dto.getImage());
        log.info("Tenant registration successful with mail: {}", dto.getEmail());
        return created;
    }
}
