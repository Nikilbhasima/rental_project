package com.my_housing.rental_backend.core.payment.controller;

import com.my_housing.rental_backend.config.exception.custom.NotFoundException;
import com.my_housing.rental_backend.config.response.MessageParameter;
import com.my_housing.rental_backend.core.payment.dto.PaymentDtos;
import com.my_housing.rental_backend.core.payment.service.PaymentService;
import com.my_housing.rental_backend.core.room.service.RoomService;
import com.my_housing.rental_backend.enums.BillType;
import com.my_housing.rental_backend.security.CurrentUser;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;
    private final RoomService roomService;
    private final CurrentUser currentUser;

    @GetMapping("/api/tenancies/{tenancyId}/payments")
    @MessageParameter(message = "Payments fetched successfully")
    List<PaymentDtos.PaymentResponse> getPayments(@PathVariable Long tenancyId) {
        // Owner only (security chain). Check the tenancy's room belongs to this owner.
        var tenancy = paymentService.requireTenancy(tenancyId);
        roomService.requireVisible(tenancy.getRoom().getId());
        return paymentService.getPayments(tenancyId);
    }

    /** Owner "Current Payment" tab for one tenancy: Summary totals + monthly rent rows + payment rows. */
    @GetMapping("/api/tenancies/{tenancyId}/payment-summary")
    @MessageParameter(message = "Payment summary fetched successfully")
    PaymentDtos.PaymentSummaryResponse getPaymentSummary(@PathVariable Long tenancyId) {
        // Owner only (security chain). Check the tenancy's room belongs to this owner.
        var tenancy = paymentService.requireTenancy(tenancyId);
        roomService.requireVisible(tenancy.getRoom().getId());
        return paymentService.getPaymentSummary(tenancyId);
    }

    @PostMapping("/api/tenancies/{tenancyId}/bills")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void addBill(@PathVariable Long tenancyId, @Valid @RequestBody PaymentDtos.AddBillRequest req) {
        var tenancy = paymentService.requireTenancy(tenancyId);
        roomService.requireVisible(tenancy.getRoom().getId());
        paymentService.addBill(tenancyId, req);
    }

    @PatchMapping("/api/payments/{paymentId}/bills/{type}")
    @MessageParameter(message = "Bill updated successfully")
    PaymentDtos.PaymentResponse updateBill(@PathVariable Long paymentId, @PathVariable String type,
                                           @Valid @RequestBody PaymentDtos.UpdateBillRequest req) {
        BillType billType;
        try {
            billType = BillType.valueOf(type.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new NotFoundException("Bill not found.");
        }
        // Resolve the room inside the service transaction: the payment loaded here
        // would be detached (open-in-view is off) and its lazy tenancy proxy
        // cannot be initialized in the controller.
        roomService.requireVisible(paymentService.requireRoomIdOfPayment(paymentId));
        return paymentService.updateBill(paymentId, billType, req);
    }

    /** Advance money received after move-in: logged, added to the tenancy advance, applied to rent. */
    @PostMapping("/api/tenancies/{tenancyId}/advance-payments")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void recordAdvance(@PathVariable Long tenancyId, @Valid @RequestBody PaymentDtos.RecordAdvanceRequest req) {
        var tenancy = paymentService.requireTenancy(tenancyId);
        roomService.requireVisible(tenancy.getRoom().getId());
        paymentService.recordAdvancePayment(tenancyId, req);
    }

    /** One amount covering multiple months' rent: smallest pending month first. */
    @PostMapping("/api/tenancies/{tenancyId}/rent-payments/bulk")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void recordBulkRent(@PathVariable Long tenancyId, @Valid @RequestBody PaymentDtos.RecordBulkPaymentRequest req) {
        var tenancy = paymentService.requireTenancy(tenancyId);
        roomService.requireVisible(tenancy.getRoom().getId());
        paymentService.recordBulkRentPayment(tenancyId, req);
    }

    /** One amount covering multiple utility bills: smallest pending bill first. */
    @PostMapping("/api/tenancies/{tenancyId}/utility-payments")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void recordBulkUtilities(@PathVariable Long tenancyId, @Valid @RequestBody PaymentDtos.RecordBulkPaymentRequest req) {
        var tenancy = paymentService.requireTenancy(tenancyId);
        roomService.requireVisible(tenancy.getRoom().getId());
        paymentService.recordBulkUtilityPayment(tenancyId, req);
    }

    @PostMapping("/api/tenancies/{tenancyId}/rent-payments")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void recordRent(@PathVariable Long tenancyId, @Valid @RequestBody PaymentDtos.RecordRentRequest req) {
        var tenancy = paymentService.requireTenancy(tenancyId);
        roomService.requireVisible(tenancy.getRoom().getId());
        paymentService.recordRentPayment(tenancyId, req);
    }
}
