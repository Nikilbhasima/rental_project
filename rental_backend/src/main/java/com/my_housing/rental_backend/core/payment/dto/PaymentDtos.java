package com.my_housing.rental_backend.core.payment.dto;

import com.my_housing.rental_backend.enums.BillType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;

public final class PaymentDtos {
    private PaymentDtos() {}

    /** Utility bill. Serialized as {amount, paid}; null when not set for the month. */
    public record BillResponse(Long amount, Boolean paid) {}

    /** Rent due for the month; paidAmount can be partial. */
    public record RentResponse(Long amount, Long paidAmount) {}

    public record PaymentResponse(Long id, Long tenancyId, String month,
                                  RentResponse rent, BillResponse electricity, BillResponse water) {}

    public record AddBillRequest(
            @NotBlank(message = "Choose a valid month.") @Pattern(regexp = "^\\d{4}-(0[1-9]|1[0-2])$", message = "Month must be yyyy-MM.")
            String month,
            @NotNull(message = "Choose electricity or water.") BillType type,
            @NotNull @Positive(message = "Enter an amount greater than zero.") Long amount,
            Boolean paid
    ) {}

    public record UpdateBillRequest(
            @Positive(message = "Enter an amount greater than zero.") Long amount,
            Boolean paid
    ) {}

    public record RecordRentRequest(
            @NotBlank @Pattern(regexp = "^\\d{4}-(0[1-9]|1[0-2])$", message = "Month must be yyyy-MM.")
            String month,
            @NotNull @Positive(message = "Enter an amount greater than zero.") Long amount
    ) {}

    /** One month of one tenant's stay in a room (owner room payment history). */
    public record RoomPaymentRowResponse(Long id, String month, Long tenancyId, String tenantName, String tenantPhone,
                                         RentResponse rent, BillResponse electricity, BillResponse water) {}
}
