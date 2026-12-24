package com.my_housing.rental_backend.core.user.service.impl;

import com.my_housing.rental_backend.core.tenant.service.TenantService;
import com.my_housing.rental_backend.core.user.dto.UserRequestDto;
import com.my_housing.rental_backend.core.user.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Legacy entry point used by oid_frontend: POST /user/register and
 * POST /user/register-client (both multipart/form-data).
 * Delegates to TenantService so the account gets the TENANT role and the shared
 * default password "password" (returned once; the tenant must change it at first
 * login). Previously this created an OWNER account instead.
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
