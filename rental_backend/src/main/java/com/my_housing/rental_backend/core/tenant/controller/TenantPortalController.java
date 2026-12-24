package com.my_housing.rental_backend.core.tenant.controller;

import com.my_housing.rental_backend.config.exception.custom.ConflictException;
import com.my_housing.rental_backend.config.response.MessageParameter;
import com.my_housing.rental_backend.core.payment.dto.PaymentDtos;
import com.my_housing.rental_backend.core.room.dto.RoomDtos;
import com.my_housing.rental_backend.core.tenant.dto.TenantDtos;
import com.my_housing.rental_backend.core.tenant.service.TenantPortalService;
import com.my_housing.rental_backend.security.CurrentUser;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

/** Tenant self-service. Identity always comes from the access token. */
@RestController
@RequestMapping("/api/me")
@RequiredArgsConstructor
public class TenantPortalController {

    private final TenantPortalService portalService;
    private final CurrentUser currentUser;

    @GetMapping
    @MessageParameter(message = "User fetched successfully")
    TenantDtos.MeResponse me() {
        return portalService.me(currentUser.require());
    }

    @GetMapping("/rooms")
    @MessageParameter(message = "My rooms fetched successfully")
    List<TenantDtos.MyRoomResponse> myRooms() {
        return portalService.getMyRooms(currentUser.require());
    }

    @GetMapping("/payments")
    @MessageParameter(message = "Payments fetched successfully")
    List<PaymentDtos.PaymentResponse> myPayments(@RequestParam Long tenancyId) {
        return portalService.getMyPayments(currentUser.require(), tenancyId);
    }

    @GetMapping("/price-history")
    @MessageParameter(message = "Price history fetched successfully")
    List<RoomDtos.PriceChangeResponse> myPriceHistory(@RequestParam Long tenancyId) {
        return portalService.getMyPriceHistory(currentUser.require(), tenancyId);
    }

    @GetMapping("/reminders")
    @MessageParameter(message = "Rent reminders fetched successfully")
    List<TenantDtos.RentReminderResponse> myReminders() {
        return portalService.getMyReminders(currentUser.require());
    }

    @GetMapping("/profile")
    @MessageParameter(message = "Profile fetched successfully")
    TenantDtos.TenantAccountResponse myProfile() {
        return portalService.getMyProfile(currentUser.require());
    }

    @PutMapping(value = "/profile", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @MessageParameter(message = "Profile updated successfully")
    TenantDtos.TenantAccountResponse updateMyProfile(
            @RequestParam(value = "fullName", required = false) String fullName,
            @RequestParam(value = "username", required = false) String username,
            @RequestParam(value = "dateOfBirth", required = false) String dateOfBirth,
            @RequestParam(value = "address", required = false) String address,
            @RequestParam(value = "occupation", required = false) String occupation,
            @RequestParam(value = "emergencyName", required = false) String emergencyName,
            @RequestParam(value = "emergencyPhone", required = false) String emergencyPhone,
            @RequestParam(value = "citizenshipNumber", required = false) String citizenshipNumber,
            @RequestParam(value = "newCitizenshipCard", required = false) MultipartFile newCitizenshipCard,
            @RequestParam(value = "citizenshipCard", required = false) MultipartFile citizenshipCard,
            @RequestParam(value = "image", required = false) MultipartFile image) {
        MultipartFile card = newCitizenshipCard != null && !newCitizenshipCard.isEmpty() ? newCitizenshipCard
                : citizenshipCard != null && !citizenshipCard.isEmpty() ? citizenshipCard : image;
        LocalDate dob = null;
        if (dateOfBirth != null && !dateOfBirth.isBlank()) {
            try {
                dob = LocalDate.parse(dateOfBirth.trim());
            } catch (DateTimeParseException e) {
                throw new ConflictException("Enter a valid date of birth.");
            }
        }
        return portalService.updateMyProfile(currentUser.require(),
                fullName != null ? fullName : username, dob, address, occupation,
                emergencyName, emergencyPhone, citizenshipNumber, card);
    }

    @PostMapping("/change-password")
    void changePassword(@RequestBody TenantDtos.ChangePasswordRequest req) {
        portalService.changePassword(currentUser.require(),
                req == null ? null : req.currentPassword(),
                req == null ? null : req.newPassword());
    }
}
