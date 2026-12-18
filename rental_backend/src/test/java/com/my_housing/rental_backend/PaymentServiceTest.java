package com.my_housing.rental_backend;

import com.my_housing.rental_backend.config.exception.custom.ConflictException;
import com.my_housing.rental_backend.core.payment.dto.PaymentDtos;
import com.my_housing.rental_backend.core.payment.entity.Payment;
import com.my_housing.rental_backend.core.payment.repo.PaymentRepository;
import com.my_housing.rental_backend.core.payment.service.PaymentService;
import com.my_housing.rental_backend.core.room.repo.PriceChangeRepository;
import com.my_housing.rental_backend.core.tenancy.entity.Tenancy;
import com.my_housing.rental_backend.core.tenancy.repo.TenancyRepository;
import com.my_housing.rental_backend.enums.BillType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {

    @Mock PaymentRepository paymentRepository;
    @Mock TenancyRepository tenancyRepository;
    @Mock PriceChangeRepository priceChangeRepository;

    private PaymentService service;
    private Tenancy tenancy;

    @BeforeEach
    void setUp() {
        Clock clock = Clock.fixed(Instant.parse("2026-11-24T00:00:00Z"), ZoneOffset.UTC);
        service = new PaymentService(paymentRepository, tenancyRepository, priceChangeRepository, clock);
        ReflectionTestUtils.setField(service, "rentDueDay", 5);
        tenancy = Tenancy.builder().id(7L).startDate(java.time.LocalDate.of(2026, 3, 1)).advancePaid(0L).build();
    }

    @Test
    void recordRentPayment_rejectsAmountAbovePending() {
        Payment row = Payment.builder().id(1L).tenancy(tenancy).month("2026-11")
                .rentAmount(12000L).rentPaidAmount(5000L).build();
        when(tenancyRepository.findById(7L)).thenReturn(Optional.of(tenancy));
        // ensureRentRows probes every month Mar..Nov; only Nov has a row.
        org.mockito.Mockito.lenient().when(paymentRepository.findByTenancyAndMonth(
                        org.mockito.ArgumentMatchers.eq(tenancy), org.mockito.ArgumentMatchers.anyString()))
                .thenAnswer(inv -> "2026-11".equals(inv.getArgument(1)) ? Optional.of(row) : Optional.empty());
        var room = com.my_housing.rental_backend.core.room.entity.Room.builder().id(3L).monthlyRent(12000L).build();
        tenancy.setRoom(room);
        org.mockito.Mockito.lenient().when(priceChangeRepository.findByRoomOrderByDateAscIdAsc(room)).thenReturn(java.util.List.of());

        assertThatThrownBy(() -> service.recordRentPayment(7L,
                new PaymentDtos.RecordRentRequest("2026-11", 8000L)))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("Only Rs. 7000 is pending");
    }

    @Test
    void addBill_rejectsDuplicateBillForMonth() {
        Payment row = Payment.builder().id(1L).tenancy(tenancy).month("2026-11")
                .electricityAmount(3000L).electricityPaid(false).build();
        when(tenancyRepository.findById(7L)).thenReturn(Optional.of(tenancy));
        when(paymentRepository.findByTenancyAndMonth(tenancy, "2026-11")).thenReturn(Optional.of(row));

        assertThatThrownBy(() -> service.addBill(7L,
                new PaymentDtos.AddBillRequest("2026-11", BillType.ELECTRICITY, 2500L, false)))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("already added");
    }

    @Test
    void addBill_createsRowWhenMonthMissing() {
        when(tenancyRepository.findById(7L)).thenReturn(Optional.of(tenancy));
        when(paymentRepository.findByTenancyAndMonth(tenancy, "2026-11")).thenReturn(Optional.empty());

        service.addBill(7L, new PaymentDtos.AddBillRequest("2026-11", BillType.WATER, 2000L, true));

        verify(paymentRepository).save(any(Payment.class));
    }
}
