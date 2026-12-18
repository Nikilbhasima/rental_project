package com.my_housing.rental_backend.core.tenant.dto;

import java.time.LocalDate;
import java.util.List;

public final class TenantDtos {
    private TenantDtos() {}

    public record RoomRefResponse(Long id, Long houseId, String name, String flatName, String houseName) {}

    /** Tenant login account as the owner sees it. */
    public record TenantAccountResponse(Long id, String phone, String email, String username, String fullName,
                                        String citizenshipCardUrl, String image,
                                        boolean active, boolean mustChangePassword,
                                        LocalDate dateOfBirth, String address, String occupation,
                                        String emergencyName, String emergencyPhone, String citizenshipNumber) {}

    public record TenantListItemResponse(Long id, String phone, String email, String username, String fullName,
                                         String citizenshipCardUrl, String image,
                                         boolean active, boolean mustChangePassword,
                                         LocalDate dateOfBirth, String address, String occupation,
                                         String emergencyName, String emergencyPhone, String citizenshipNumber,
                                         List<RoomRefResponse> rooms) {}

    /** Shape returned by the legacy POST /user/register used by oid_frontend. */
    public record TenantDetailResponse(Long id, String phone, String username, String email, String image, boolean isActive) {}

    /** Returned once when an owner creates a tenant account. The password is never stored or returned again. */
    public record CreatedTenantResponse(TenantAccountResponse tenant, String defaultPassword) {}

    public record SetActiveRequest(Boolean active) {}

    /** What a tenant sees about a room they rent. Nothing about earlier tenants. */
    public record MyRoomResponse(Long tenancyId, Long roomId, String roomName, String flatName, String houseName,
                                 String houseAddress, String description, List<String> photos,
                                 Long monthlyRent, LocalDate startDate, Long advancePaid) {}

    /** Rent unpaid or partly paid, for this month and earlier. */
    public record RentReminderResponse(Long id, Long tenancyId, String level, String month, LocalDate dueDate,
                                       Long pending, String roomName, String houseName) {}

    /** One item in the owner's notification panel. */
    public record OwnerNotificationResponse(String id, String kind, String title, String detail, String link) {}

    /** GET /api/me — who is logged in (TenantLayout uses mustChangePassword from here). */
    public record MeResponse(Long id, String tenantId, String username, String email, String fullName,
                             String role, boolean mustChangePassword) {}

    public record ChangePasswordRequest(String currentPassword, String newPassword) {}
}
