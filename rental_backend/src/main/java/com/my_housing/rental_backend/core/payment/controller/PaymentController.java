package com.my_housing.rental_backend.core.payment.controller;

import com.my_housing.rental_backend.config.exception.custom.NotFoundException;
import com.my_housing.rental_backend.config.response.MessageParameter;
import com.my_housing.rental_backend.core.payment.dto.PaymentDtos;
import com.my_housing.rental_backend.core.payment.repo.PaymentRepository;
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
    private final PaymentRepository paymentRepository;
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
        var payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new NotFoundException("Bill not found."));
        roomService.requireVisible(payment.getTenancy().getRoom().getId());
        return paymentService.updateBill(paymentId, billType, req);
    }

    @PostMapping("/api/tenancies/{tenancyId}/rent-payments")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void recordRent(@PathVariable Long tenancyId, @Valid @RequestBody PaymentDtos.RecordRentRequest req) {
        var tenancy = paymentService.requireTenancy(tenancyId);
        roomService.requireVisible(tenancy.getRoom().getId());
        paymentService.recordRentPayment(tenancyId, req);
    }
}
