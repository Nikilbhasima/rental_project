package com.my_housing.rental_backend.core.user.service;

import com.my_housing.rental_backend.core.user.dto.UserRequestDto;

public interface UserService {

    void registerTenant(UserRequestDto dto);

}
