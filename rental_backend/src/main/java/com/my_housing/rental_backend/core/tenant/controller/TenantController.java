package com.my_housing.rental_backend.core.tenant.controller;

import com.my_housing.rental_backend.config.response.MessageParameter;
import com.my_housing.rental_backend.core.tenancy.dto.TenancyDtos;
import com.my_housing.rental_backend.core.tenancy.service.TenancyService;
import com.my_housing.rental_backend.core.tenant.dto.TenantDtos;
import com.my_housing.rental_backend.core.tenant.service.TenantService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/tenants")
@RequiredArgsConstructor
public class TenantController {

    private final TenantService tenantService;
    private final TenancyService tenancyService;

    /**
     * Owner creates a tenant login account (multipart/form-data: {@code phone}, {@code email},
     * {@code username}/{@code fullName}, and the citizenship card photo as {@code image}
     * — aliases {@code citizenshipCard}, {@code file}).
     * The tenant starts with the default password {@code "password"}, returned once in
     * {@code defaultPassword}; they must change it at first login.
     */
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    @MessageParameter(message = "Tenant added successfully")
    TenantDtos.CreatedTenantResponse create(
            @RequestParam String phone,
            @RequestParam String email,
            @RequestParam(value = "username", required = false) String username,
            @RequestParam(value = "fullName", required = false) String fullName,
            @RequestParam(value = "image", required = false) MultipartFile image,
            @RequestParam(value = "citizenshipCard", required = false) MultipartFile citizenshipCard,
            @RequestParam(value = "file", required = false) MultipartFile file) {
        MultipartFile card = image != null && !image.isEmpty() ? image
                : citizenshipCard != null && !citizenshipCard.isEmpty() ? citizenshipCard : file;
        var created = tenantService.createTenant(phone, email, fullName != null ? fullName : username, card);
        return new TenantDtos.CreatedTenantResponse(tenantService.toAccount(created.user()), created.defaultPassword());
    }

    @GetMapping
    @MessageParameter(message = "Tenants fetched successfully")
    List<TenantDtos.TenantListItemResponse> list() {
        return tenantService.listTenants();
    }

    @GetMapping("/{id}")
    @MessageParameter(message = "Tenant fetched successfully")
    TenantDtos.TenantAccountResponse get(@PathVariable Long id) {
        return tenantService.getTenant(id);
    }

    @PatchMapping("/{id}/active")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void setActive(@PathVariable Long id, @RequestBody TenantDtos.SetActiveRequest req) {
        if (req == null || req.active() == null) {
            throw new IllegalArgumentException("active is required.");
        }
        tenantService.setActive(id, req.active());
    }

    @PostMapping("/{id}/assign-rooms")
    @MessageParameter(message = "Rooms assigned successfully")
    TenancyDtos.AssignRoomsResponse assignRooms(@PathVariable Long id,
                                                @Valid @RequestBody TenancyDtos.AssignRoomsRequest req) {
        return tenancyService.assignRooms(id, req.startDate(), req.items());
    }

    @PatchMapping("/tenancies/{tenancyId}/end")
    @MessageParameter(message = "Tenancy ended successfully")
    TenancyDtos.TenancyResponse endTenancy(@PathVariable Long tenancyId,
                                           @RequestBody(required = false) EndTenancyRequest req) {
        LocalDate endDate = req != null && req.endDate() != null ? req.endDate() : null;
        return tenancyService.endTenancy(tenancyId, endDate);
    }

    public record EndTenancyRequest(LocalDate endDate) {}
}
