package com.my_housing.rental_backend.core.tenancy.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.time.LocalDate;
import java.util.List;

public final class TenancyDtos {
    private TenancyDtos() {}

    public record RoomAssignment(
            @NotNull Long roomId,
            @NotNull @PositiveOrZero(message = "Advance cannot be negative.") Long advancePaid
    ) {}

    /** Gives one tenant one or more vacant rooms, all in one house. All or nothing. */
    public record AssignRoomsRequest(
            @NotBlank(message = "Choose a move-in date.") String startDate,
            @NotEmpty(message = "Select at least one room.") @Valid List<RoomAssignment> items
    ) {}

    public record AssignRoomsResponse(int assigned) {}

    public record TenancyResponse(Long id, Long roomId, Long tenantId, String tenantName,
                                  String phone, String email, LocalDate startDate, LocalDate endDate) {}
}
