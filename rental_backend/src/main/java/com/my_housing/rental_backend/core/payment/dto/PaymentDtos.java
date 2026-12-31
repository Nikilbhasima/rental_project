package com.my_housing.rental_backend.core.payment.dto;

import com.my_housing.rental_backend.enums.BillType;
import com.my_housing.rental_backend.enums.PaymentLogType;
import com.my_housing.rental_backend.enums.RentPaymentStatus;
import com.my_housing.rental_backend.enums.RoomStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;

import java.time.LocalDate;
import java.util.List;

public final class PaymentDtos {
    private PaymentDtos() {}

    /** Utility bill. Serialized as {amount, paidAmount, paid}; null when not set for the month. */
    public record BillResponse(Long amount, Long paidAmount, Boolean paid) {}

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
            Boolean paid,
            @Positive(message = "Enter an amount greater than zero.") Long paidAmount
    ) {}

    /**
     * One payment received covering several months/bills at once. Applied to the
     * smallest pending amount first, then the next smallest (ties oldest month first).
     */
    public record RecordBulkPaymentRequest(
            @NotNull @Positive(message = "Enter an amount greater than zero.") Long amount
    ) {}

    public record RecordRentRequest(
            @NotBlank @Pattern(regexp = "^\\d{4}-(0[1-9]|1[0-2])$", message = "Month must be yyyy-MM.")
            String month,
            @NotNull @Positive(message = "Enter an amount greater than zero.") Long amount
    ) {}

    /**
     * Advance money received from the tenant after move-in (the initial advance is
     * recorded at assign time). {@code date} (yyyy-MM-dd) is when it was received;
     * null means today. It is applied to rent oldest-first, creating covered months.
     */
    public record RecordAdvanceRequest(
            @NotNull @Positive(message = "Enter an amount greater than zero.") Long amount,
            @Pattern(regexp = "^\\d{4}-(0[1-9]|1[0-2])-(0[1-9]|[12]\\d|3[01])$", message = "Date must be yyyy-MM-dd.")
            String date
    ) {}

    /** One month of one tenant's stay in a room (owner room payment history). */
    public record RoomPaymentRowResponse(Long id, String month, Long tenancyId, String tenantName, String tenantPhone,
                                         RentResponse rent, BillResponse electricity, BillResponse water) {}

    /** One summary-table line: everything billed / paid / pending since move-in. */
    public record SummaryLineResponse(Long totalBilled, Long paid, Long pending) {}

    /** One row of the "Room rent" table: rent due for the month, paid so far, and its status. */
    public record MonthlyRentRowResponse(Long id, String month, Long rentDue, Long paid, Long pending,
                                         RentPaymentStatus status) {}

    /**
     * Everything the owner's room "Current Payment" tab shows for one tenancy, in one call:
     * the header (room, tenant, since {@code startDate}), the Summary totals, the monthly
     * rent rows, and the full monthly payment rows (rent + electricity + water) for the
     * bills table below. {@code endDate} is null while the tenant still lives there.
     */
    public record PaymentSummaryResponse(Long tenancyId, Long roomId, String roomName, RoomStatus roomStatus,
                                         Long tenantId, String tenantName,
                                         LocalDate startDate, LocalDate endDate, Long advancePaid,
                                         SummaryLineResponse rent, SummaryLineResponse electricity,
                                         SummaryLineResponse water, SummaryLineResponse total,
                                         List<MonthlyRentRowResponse> monthlyRent,
                                         List<PaymentResponse> payments,
                                         List<PaymentLogResponse> paymentLog) {}

    /**
     * One entry of the tenancy's payment log, newest first in lists. {@code month} is the
     * rent/bill month the entry belongs to (null for advance receipts), {@code billType}
     * is set only for electricity/water entries.
     */
    public record PaymentLogResponse(Long id, LocalDate date, PaymentLogType type, Long amount,
                                     String month, BillType billType, Long paymentId) {}
}
