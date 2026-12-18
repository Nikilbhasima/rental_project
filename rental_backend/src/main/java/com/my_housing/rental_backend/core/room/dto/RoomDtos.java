package com.my_housing.rental_backend.core.room.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.my_housing.rental_backend.enums.RoomStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDate;
import java.util.List;

public final class RoomDtos {
    private RoomDtos() {}

    /** Tenant snapshot shown on a rented room (Room.tenant in the frontend types). */
    public record RoomTenantResponse(Long id, String fullName, String phone, String email,
                                     LocalDate moveInDate, Long advancePaid, String citizenshipCardUrl) {}

    public record RoomResponse(Long id, Long flatId, String name, String description,
                               Long monthlyRent, RoomStatus status, List<String> photos,
                               RoomTenantResponse tenant) {}

    public record RoomOverviewResponse(Long id, Long flatId, String name, String description,
                                       Long monthlyRent, RoomStatus status, List<String> photos,
                                       RoomTenantResponse tenant,
                                       Long houseId, String houseName, String flatName) {}

    /** Price change. {@code amount} is the new price; monthlyRent/newPrice are accepted aliases. */
    public record UpdatePriceRequest(
            @NotNull @Positive(message = "Enter an amount greater than zero.")
            @JsonAlias({"monthlyRent", "newPrice", "price"}) Long amount
    ) {}

    public record BulkPriceRequest(
            @NotNull List<Long> roomIds,
            @NotNull @Positive(message = "Enter an amount greater than zero.")
            @JsonAlias({"monthlyRent", "newPrice", "price"}) Long amount
    ) {}

    public record BulkPriceResponse(long changed, long unchanged) {}

    public record PriceChangeResponse(Long id, Long roomId, LocalDate date, Long oldPrice, Long newPrice) {}
}
