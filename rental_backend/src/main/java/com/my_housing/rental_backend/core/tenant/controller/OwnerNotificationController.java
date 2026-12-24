package com.my_housing.rental_backend.core.tenant.controller;

import com.my_housing.rental_backend.config.response.MessageParameter;
import com.my_housing.rental_backend.core.tenant.dto.TenantDtos;
import com.my_housing.rental_backend.core.tenant.service.TenantPortalService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/owner")
@RequiredArgsConstructor
public class OwnerNotificationController {

    private final TenantPortalService portalService;

    @GetMapping("/notifications")
    @MessageParameter(message = "Notifications fetched successfully")
    List<TenantDtos.OwnerNotificationResponse> notifications() {
        return portalService.getOwnerNotifications();
    }
}
