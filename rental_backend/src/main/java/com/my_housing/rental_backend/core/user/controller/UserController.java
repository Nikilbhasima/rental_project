package com.my_housing.rental_backend.core.user.controller;

import com.my_housing.rental_backend.config.response.MessageParameter;
import com.my_housing.rental_backend.core.tenant.dto.TenantDtos;
import com.my_housing.rental_backend.core.tenant.service.TenantService;
import com.my_housing.rental_backend.core.user.dto.UserRequestDto;
import com.my_housing.rental_backend.core.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/**
 * Tenant registration used by oid_frontend's AddTenantForm.
 * New code should use POST /api/tenants.
 *
 * <p>Both endpoints take one {@code multipart/form-data} request with every
 * field in the form — no separate JSON part. Field names come from the
 * frontend ({@code AddTenantForm.tsx} / {@code api.ts}): {@code phone},
 * {@code email}, {@code username} (full name) and the citizenship card photo
 * as {@code image} (aliases {@code citizenshipCard}, {@code file}).</p>
 * Every tenant created here gets the default password {@code "password"}
 * (returned once as {@code defaultPassword}); they must change it at first login.
 * Responses are wrapped by MyResponseInterceptor into {@code {message, data}}.
 */
@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final TenantService tenantService;

    @PostMapping(
            value = "/register",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    @ResponseStatus(HttpStatus.CREATED)
    @MessageParameter(message = "Tenant added successfully")
    TenantDtos.CreatedTenantResponse registerUser(
            @ModelAttribute UserRequestDto userRequestDto,
            @RequestParam(value = "citizenshipCard", required = false) MultipartFile citizenshipCard,
            @RequestParam(value = "file", required = false) MultipartFile file) {
        return createdTenant(userRequestDto, citizenshipCard, file);
    }

    @PostMapping(
            value = "/register-client",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    @ResponseStatus(HttpStatus.CREATED)
    @MessageParameter(message = "Tenant added successfully")
    TenantDtos.CreatedTenantResponse registerClient(
            @ModelAttribute UserRequestDto userRequestDto,
            @RequestParam(value = "citizenshipCard", required = false) MultipartFile citizenshipCard,
            @RequestParam(value = "file", required = false) MultipartFile file) {
        // All data arrives in the one form; only fall back to the photo aliases.
        return createdTenant(userRequestDto, citizenshipCard, file);
    }

    private TenantDtos.CreatedTenantResponse createdTenant(UserRequestDto userRequestDto,
                                                           MultipartFile citizenshipCard,
                                                           MultipartFile file) {
        if (userRequestDto.getImage() == null || userRequestDto.getImage().isEmpty()) {
            userRequestDto.setImage(firstPresent(citizenshipCard, file));
        }
        TenantService.CreatedTenant created = userService.registerTenant(userRequestDto);
        return new TenantDtos.CreatedTenantResponse(tenantService.toAccount(created.user()), created.defaultPassword());
    }

    private static MultipartFile firstPresent(MultipartFile... files) {
        for (MultipartFile file : files) {
            if (file != null && !file.isEmpty()) {
                return file;
            }
        }
        return null;
    }
}
