package com.my_housing.rental_backend.core.user.controller;

import com.my_housing.rental_backend.core.tenant.dto.TenantDtos;
import com.my_housing.rental_backend.core.tenant.service.TenantService;
import com.my_housing.rental_backend.core.user.dto.UserRequestDto;
import com.my_housing.rental_backend.core.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

/**
 * Legacy tenant registration used by oid_frontend's AddTenantForm.
 * New code should use POST /api/tenants.
 */
@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @PostMapping(
            value = "/register",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    ResponseEntity<TenantDtos.CreatedTenantResponse> registerUser(@ModelAttribute UserRequestDto userRequestDto) {
        TenantService.CreatedTenant created = userService.registerTenant(userRequestDto);
        var body = new TenantDtos.CreatedTenantResponse(TenantService.toAccount(created.user()), created.defaultPassword());
        return ResponseEntity.created(URI.create("/api/tenants/" + created.user().getId())).body(body);
    }
}
