package com.my_housing.rental_backend.core.tenant.controller;

import com.my_housing.rental_backend.core.tenancy.dto.TenancyDtos;
import com.my_housing.rental_backend.core.tenancy.service.TenancyService;
import com.my_housing.rental_backend.core.tenant.dto.TenantDtos;
import com.my_housing.rental_backend.core.tenant.service.TenantService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.net.URI;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/tenants")
@RequiredArgsConstructor
public class TenantController {

    private final TenantService tenantService;
    private final TenancyService tenancyService;

    /**
     * Owner creates a tenant login account (multipart: phone, email, username/fullName, image).
     * The generated password is returned once in {@code defaultPassword}.
     */
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    ResponseEntity<TenantDtos.CreatedTenantResponse> create(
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
        var body = new TenantDtos.CreatedTenantResponse(TenantService.toAccount(created.user()), created.defaultPassword());
        return ResponseEntity.created(URI.create("/api/tenants/" + created.user().getId())).body(body);
    }

    @GetMapping
    List<TenantDtos.TenantListItemResponse> list() {
        return tenantService.listTenants();
    }

    @GetMapping("/{id}")
    TenantDtos.TenantAccountResponse get(@PathVariable Long id) {
        return tenantService.getTenant(id);
    }

    @PatchMapping("/{id}/active")
    ResponseEntity<Void> setActive(@PathVariable Long id, @RequestBody TenantDtos.SetActiveRequest req) {
        if (req == null || req.active() == null) {
            return ResponseEntity.badRequest().build();
        }
        tenantService.setActive(id, req.active());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/assign-rooms")
    TenancyDtos.AssignRoomsResponse assignRooms(@PathVariable Long id,
                                                @Valid @RequestBody TenancyDtos.AssignRoomsRequest req) {
        return tenancyService.assignRooms(id, req.startDate(), req.items());
    }

    @PatchMapping("/tenancies/{tenancyId}/end")
    TenancyDtos.TenancyResponse endTenancy(@PathVariable Long tenancyId,
                                           @RequestBody(required = false) EndTenancyRequest req) {
        LocalDate endDate = req != null && req.endDate() != null ? req.endDate() : null;
        return tenancyService.endTenancy(tenancyId, endDate);
    }

    public record EndTenancyRequest(LocalDate endDate) {}
}
