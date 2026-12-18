package com.my_housing.rental_backend.core.user.service;

import com.my_housing.rental_backend.core.tenant.service.TenantService;
import com.my_housing.rental_backend.core.user.dto.UserRequestDto;

public interface UserService {

    TenantService.CreatedTenant registerTenant(UserRequestDto dto);

}
