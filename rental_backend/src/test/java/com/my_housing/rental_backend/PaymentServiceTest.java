package com.my_housing.rental_backend;

import com.my_housing.rental_backend.config.exception.custom.ConflictException;
import com.my_housing.rental_backend.config.exception.custom.NotFoundException;
import com.my_housing.rental_backend.core.payment.dto.PaymentDtos;
import com.my_housing.rental_backend.core.payment.entity.Payment;
import com.my_housing.rental_backend.core.payment.entity.PaymentLog;
import com.my_housing.rental_backend.core.payment.repo.PaymentLogRepository;
import com.my_housing.rental_backend.core.payment.repo.PaymentRepository;
import com.my_housing.rental_backend.core.payment.service.PaymentService;
import com.my_housing.rental_backend.core.room.entity.Room;
import com.my_housing.rental_backend.core.room.repo.PriceChangeRepository;
import com.my_housing.rental_backend.core.tenancy.entity.Tenancy;
import com.my_housing.rental_backend.core.tenancy.repo.TenancyRepository;
import com.my_housing.rental_backend.core.userInfo.entity.User;
import com.my_housing.rental_backend.enums.BillType;
import com.my_housing.rental_backend.enums.PaymentLogType;
import com.my_housing.rental_backend.enums.RentPaymentStatus;
import com.my_housing.rental_backend.enums.RoomStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {

    @Mock PaymentRepository paymentRepository;
    @Mock PaymentLogRepository paymentLogRepository;
    @Mock TenancyRepository tenancyRepository;
    @Mock PriceChangeRepository priceChangeRepository;

    private PaymentService service;
    private Tenancy tenancy;

    @BeforeEach
    void setUp() {
        Clock clock = Clock.fixed(Instant.parse("2026-11-24T00:00:00Z"), ZoneOffset.UTC);
        service = new PaymentService(paymentRepository, paymentLogRepository, tenancyRepository, priceChangeRepository, clock);
        ReflectionTestUtils.setField(service, "rentDueDay", 5);
        tenancy = Tenancy.builder().id(7L).startDate(java.time.LocalDate.of(2026, 3, 1)).advancePaid(0L).build();
    }

    private void stubRowsForBulk(List<Payment> rows) {
        when(tenancyRepository.findById(7L)).thenReturn(Optional.of(tenancy));
        org.mockito.Mockito.lenient().when(paymentRepository.findByTenancyAndMonth(
                        org.mockito.ArgumentMatchers.eq(tenancy), org.mockito.ArgumentMatchers.anyString()))
                .thenAnswer(inv -> rows.stream()
                        .filter(r -> r.getMonth().equals(inv.getArgument(1)))
                        .findFirst());
        org.mockito.Mockito.lenient().when(paymentRepository.findByTenancyOrderByMonthDesc(tenancy))
                .thenReturn(rows);
        var room = Room.builder().id(3L).monthlyRent(1500L).build();
        tenancy.setRoom(room);
        org.mockito.Mockito.lenient().when(priceChangeRepository.findByRoomOrderByDateAscIdAsc(room)).thenReturn(List.of());
        org.mockito.Mockito.lenient().when(paymentLogRepository.save(any(PaymentLog.class)))
                .thenAnswer(inv -> inv.getArgument(0));
    }

    @Test
    void recordBulkRentPayment_paysTwoMonthsTogetherAndPaysSmallerFirst() {
        // Nov and Dec rent Rs 1,500 each; tenant pays Rs 2,000 in one payment:
        // November is marked paid and December gets Rs 500 (Rs 1,000 pending).
        Payment nov = Payment.builder().id(1L).tenancy(tenancy).month("2026-11")
                .rentAmount(1500L).rentPaidAmount(0L).build();
        Payment dec = Payment.builder().id(2L).tenancy(tenancy).month("2026-12")
                .rentAmount(1500L).rentPaidAmount(0L).build();
        stubRowsForBulk(List.of(nov, dec));

        service.recordBulkRentPayment(7L, new PaymentDtos.RecordBulkPaymentRequest(2000L));

        assertThat(nov.getRentPaidAmount()).isEqualTo(1500L);
        assertThat(dec.getRentPaidAmount()).isEqualTo(500L);
        assertThat(dec.getRentAmount() - dec.getRentPaidAmount()).isEqualTo(1000L);

        // Different pending amounts: the smaller one is paid first.
        Payment oct = Payment.builder().id(3L).tenancy(tenancy).month("2026-10")
                .rentAmount(1000L).rentPaidAmount(0L).build();
        Payment sep = Payment.builder().id(4L).tenancy(tenancy).month("2026-09")
                .rentAmount(2500L).rentPaidAmount(0L).build();
        stubRowsForBulk(List.of(oct, sep));
        service.recordBulkRentPayment(7L, new PaymentDtos.RecordBulkPaymentRequest(1500L));

        assertThat(oct.getRentPaidAmount()).isEqualTo(1000L); // smaller (1,000) paid in full
        assertThat(sep.getRentPaidAmount()).isEqualTo(500L);  // remaining 500 goes to the larger

        assertThatThrownBy(() -> service.recordBulkRentPayment(7L,
                new PaymentDtos.RecordBulkPaymentRequest(10000L)))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void recordBulkUtilityPayment_paysSmallerWaterBillFirst() {
        Payment row = Payment.builder().id(1L).tenancy(tenancy).month("2026-10")
                .electricityAmount(300L).waterAmount(200L).build();
        when(tenancyRepository.findById(7L)).thenReturn(Optional.of(tenancy));
        when(paymentRepository.findByTenancyOrderByMonthDesc(tenancy)).thenReturn(List.of(row));
        when(paymentRepository.findById(1L)).thenReturn(Optional.of(row));
        List<PaymentLog> logs = new ArrayList<>();
        when(paymentLogRepository.save(any(PaymentLog.class))).thenAnswer(inv -> {
            logs.add(inv.getArgument(0));
            return inv.getArgument(0);
        });

        // Water Rs 200 + electricity Rs 300 = Rs 500 total; tenant pays Rs 400:
        // water is marked paid, Rs 100 remains for electricity.
        service.recordBulkUtilityPayment(7L, new PaymentDtos.RecordBulkPaymentRequest(400L));

        assertThat(row.isWaterPaid()).isTrue();
        assertThat(row.waterPaidTotal()).isEqualTo(200L);
        assertThat(row.isElectricityPaid()).isFalse();
        assertThat(row.electricityPaidTotal()).isEqualTo(200L);
        assertThat(row.getElectricityAmount() - row.electricityPaidTotal()).isEqualTo(100L);

        // Paying the remaining Rs 100 on electricity alone marks it fully paid.
        service.updateBill(1L, BillType.ELECTRICITY,
                new PaymentDtos.UpdateBillRequest(null, null, 100L));
        assertThat(row.isElectricityPaid()).isTrue();
        assertThat(row.electricityPaidTotal()).isEqualTo(300L);
        assertThat(logs).extracting(PaymentLog::getType).contains(PaymentLogType.BILL_PAYMENT, PaymentLogType.BILL_PAID);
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
        // Oct 2026 is a past month at the fixed Nov clock, so the month-end rule allows it.
        Payment row = Payment.builder().id(1L).tenancy(tenancy).month("2026-10")
                .electricityAmount(3000L).electricityPaid(false).build();
        when(tenancyRepository.findById(7L)).thenReturn(Optional.of(tenancy));
        when(paymentRepository.findByTenancyAndMonth(tenancy, "2026-10")).thenReturn(Optional.of(row));

        assertThatThrownBy(() -> service.addBill(7L,
                new PaymentDtos.AddBillRequest("2026-10", BillType.ELECTRICITY, 2500L, false)))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("already added");
    }

    @Test
    void addBill_createsRowWhenMonthMissing() {
        when(tenancyRepository.findById(7L)).thenReturn(Optional.of(tenancy));
        when(paymentRepository.findByTenancyAndMonth(tenancy, "2026-10")).thenReturn(Optional.empty());

        service.addBill(7L, new PaymentDtos.AddBillRequest("2026-10", BillType.WATER, 2000L, true));

        verify(paymentRepository).save(any(Payment.class));
    }

    @Test
    void addBill_currentOrFutureMonth_rejectsUntilMonthEnds() {
        // Fixed clock is during 2026-11: November's and later bills cannot be added yet.
        assertThatThrownBy(() -> service.addBill(7L,
                new PaymentDtos.AddBillRequest("2026-11", BillType.ELECTRICITY, 2500L, false)))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("after the month ends");
        assertThatThrownBy(() -> service.addBill(7L,
                new PaymentDtos.AddBillRequest("2026-12", BillType.WATER, 2000L, false)))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("after the month ends");
        verify(paymentRepository, org.mockito.Mockito.never()).save(any(Payment.class));
    }

    @Test
    void recordRentPayment_partialPayment_logsRentPayment() {
        Payment row = Payment.builder().id(1L).tenancy(tenancy).month("2026-11")
                .rentAmount(12000L).rentPaidAmount(5000L).build();
        when(tenancyRepository.findById(7L)).thenReturn(Optional.of(tenancy));
        org.mockito.Mockito.lenient().when(paymentRepository.findByTenancyAndMonth(
                        org.mockito.ArgumentMatchers.eq(tenancy), org.mockito.ArgumentMatchers.anyString()))
                .thenAnswer(inv -> "2026-11".equals(inv.getArgument(1)) ? Optional.of(row) : Optional.empty());
        var room = Room.builder().id(3L).monthlyRent(12000L).build();
        tenancy.setRoom(room);
        org.mockito.Mockito.lenient().when(priceChangeRepository.findByRoomOrderByDateAscIdAsc(room)).thenReturn(List.of());
        when(paymentRepository.save(any(Payment.class))).thenAnswer(inv -> inv.getArgument(0));
        List<PaymentLog> logs = new ArrayList<>();
        when(paymentLogRepository.save(any(PaymentLog.class))).thenAnswer(inv -> {
            PaymentLog log = inv.getArgument(0);
            logs.add(log);
            return log;
        });

        service.recordRentPayment(7L, new PaymentDtos.RecordRentRequest("2026-11", 3000L));

        assertThat(row.getRentPaidAmount()).isEqualTo(8000L);
        assertThat(logs).filteredOn(log -> log.getType() == PaymentLogType.RENT_PAYMENT).singleElement()
                .satisfies(log -> {
                    assertThat(log.getAmount()).isEqualTo(3000L);
                    assertThat(log.getMonth()).isEqualTo("2026-11");
                    assertThat(log.getDate()).isEqualTo(LocalDate.of(2026, 11, 24));
                    assertThat(log.getPayment().getId()).isEqualTo(1L);
                });
    }

    @Test
    void recordAdvancePayment_logsReceiptAndAppliesToCoveredMonths() {
        Room room = Room.builder().id(3L).name("Room 101").monthlyRent(1000L).build();
        tenancy.setRoom(room);
        tenancy.setStartDate(LocalDate.of(2027, 1, 1));
        tenancy.setAdvancePaid(0L);
        when(tenancyRepository.findById(7L)).thenReturn(Optional.of(tenancy));
        when(tenancyRepository.save(any(Tenancy.class))).thenAnswer(inv -> inv.getArgument(0));
        // The receipt logged by recordAdvancePayment itself counts, so the legacy
        // backfill in ensureRentRows must not add a second one.
        when(paymentLogRepository.countByTenancyAndType(tenancy, PaymentLogType.ADVANCE_RECEIVED)).thenReturn(1L);
        when(paymentLogRepository.countByTenancyAndType(tenancy, PaymentLogType.ADVANCE_APPLIED)).thenReturn(0L);
        when(paymentRepository.findByTenancyAndMonth(
                        org.mockito.ArgumentMatchers.eq(tenancy), org.mockito.ArgumentMatchers.anyString()))
                .thenReturn(Optional.empty());
        when(paymentRepository.sumAdvanceAppliedByTenancy(tenancy)).thenReturn(0L);
        when(priceChangeRepository.findByRoomOrderByDateAscIdAsc(room)).thenReturn(List.of());
        List<Payment> savedPayments = new ArrayList<>();
        when(paymentRepository.save(any(Payment.class))).thenAnswer(inv -> {
            Payment row = inv.getArgument(0);
            savedPayments.add(row);
            return row;
        });
        List<PaymentLog> logs = new ArrayList<>();
        when(paymentLogRepository.save(any(PaymentLog.class))).thenAnswer(inv -> {
            PaymentLog log = inv.getArgument(0);
            logs.add(log);
            return log;
        });

        service.recordAdvancePayment(7L, new PaymentDtos.RecordAdvanceRequest(3000L, null));

        assertThat(tenancy.getAdvancePaid()).isEqualTo(3000L);
        assertThat(savedPayments).extracting(Payment::getMonth)
                .containsExactly("2027-01", "2027-02", "2027-03");
        assertThat(logs).extracting(PaymentLog::getType).containsExactly(
                PaymentLogType.ADVANCE_RECEIVED,
                PaymentLogType.ADVANCE_APPLIED, PaymentLogType.ADVANCE_APPLIED, PaymentLogType.ADVANCE_APPLIED);
        assertThat(logs).extracting(PaymentLog::getAmount).containsExactly(3000L, 1000L, 1000L, 1000L);
        assertThat(logs).extracting(PaymentLog::getMonth)
                .containsExactly(null, "2027-01", "2027-02", "2027-03");
        assertThat(logs).allSatisfy(log -> assertThat(log.getDate()).isEqualTo(LocalDate.of(2026, 11, 24)));
    }

    /** ensureRentRows probes Mar..Nov (clock is fixed in Nov); pretend no rows exist yet. */
    private void stubEnsureRentRows(Room room) {
        org.mockito.Mockito.lenient().when(paymentRepository.findByTenancyAndMonth(
                        org.mockito.ArgumentMatchers.eq(tenancy), org.mockito.ArgumentMatchers.anyString()))
                .thenReturn(Optional.empty());
        org.mockito.Mockito.lenient().when(priceChangeRepository.findByRoomOrderByDateAscIdAsc(room))
                .thenReturn(List.of());
    }

    @Test
    void ensureRentRows_midMonthMoveIn_proRatesFirstMonthAndAppliesAdvanceOldestFirst() {
        Room room = Room.builder().id(3L).name("Room 101").monthlyRent(12000L).build();
        tenancy.setRoom(room);
        tenancy.setStartDate(LocalDate.of(2026, 3, 16));
        tenancy.setAdvancePaid(10000L);
        when(paymentRepository.sumAdvanceAppliedByTenancy(tenancy)).thenReturn(0L);
        when(paymentRepository.findByTenancyAndMonth(
                        org.mockito.ArgumentMatchers.eq(tenancy), org.mockito.ArgumentMatchers.anyString()))
                .thenReturn(Optional.empty());
        when(priceChangeRepository.findByRoomOrderByDateAscIdAsc(room)).thenReturn(List.of());
        List<Payment> saved = new ArrayList<>();
        when(paymentRepository.save(any(Payment.class))).thenAnswer(inv -> {
            Payment row = inv.getArgument(0);
            saved.add(row);
            return row;
        });

        service.ensureRentRows(tenancy);

        // Mar: 16 of 31 days at Rs 12,000 = 6,193.54 -> Rs 6,194 due, paid from advance.
        // Apr: remaining advance 10,000 - 6,194 = 3,806 applied. May: advance fully used.
        assertThat(saved).hasSize(9); // Mar..Nov 2026 (fixed clock)
        assertThat(saved.get(0).getMonth()).isEqualTo("2026-03");
        assertThat(saved.get(0).getRentAmount()).isEqualTo(6194L);
        assertThat(saved.get(0).getRentPaidAmount()).isEqualTo(6194L);
        assertThat(saved.get(0).getAdvanceAppliedAmount()).isEqualTo(6194L);
        assertThat(saved.get(1).getMonth()).isEqualTo("2026-04");
        assertThat(saved.get(1).getRentAmount()).isEqualTo(12000L);
        assertThat(saved.get(1).getRentPaidAmount()).isEqualTo(3806L);
        assertThat(saved.get(1).getAdvanceAppliedAmount()).isEqualTo(3806L);
        assertThat(saved.get(2).getRentPaidAmount()).isEqualTo(0L);
        assertThat(saved.get(2).getAdvanceAppliedAmount()).isEqualTo(0L);
    }

    @Test
    void ensureRentRows_futureMoveIn_createsMoveInMonthAndAppliesAdvance() {
        // Fixed clock is 2026-11-24; this tenant moves in on 2027-01-01 with Rs 3,000 advance.
        Room room = Room.builder().id(3L).name("Room 101").monthlyRent(12000L).build();
        tenancy.setRoom(room);
        tenancy.setStartDate(LocalDate.of(2027, 1, 1));
        tenancy.setAdvancePaid(3000L);
        when(paymentRepository.sumAdvanceAppliedByTenancy(tenancy)).thenReturn(0L);
        when(paymentRepository.findByTenancyAndMonth(
                        org.mockito.ArgumentMatchers.eq(tenancy), org.mockito.ArgumentMatchers.anyString()))
                .thenReturn(Optional.empty());
        when(priceChangeRepository.findByRoomOrderByDateAscIdAsc(room)).thenReturn(List.of());
        List<Payment> saved = new ArrayList<>();
        when(paymentRepository.save(any(Payment.class))).thenAnswer(inv -> {
            Payment row = inv.getArgument(0);
            saved.add(row);
            return row;
        });

        service.ensureRentRows(tenancy);

        // Only the move-in month is created ahead of time, with the advance applied to it.
        assertThat(saved).hasSize(1);
        assertThat(saved.get(0).getMonth()).isEqualTo("2027-01");
        assertThat(saved.get(0).getRentAmount()).isEqualTo(12000L);
        assertThat(saved.get(0).getRentPaidAmount()).isEqualTo(3000L);
        assertThat(saved.get(0).getAdvanceAppliedAmount()).isEqualTo(3000L);
    }

    @Test
    void ensureRentRows_futureMonthsCoveredByAdvance_createsThemAsPaid() {
        // Rs 1,000/month, Rs 3,000 advance, move-in 2027-01-01: Jan-Mar are covered.
        Room room = Room.builder().id(3L).name("Room 101").monthlyRent(1000L).build();
        tenancy.setRoom(room);
        tenancy.setStartDate(LocalDate.of(2027, 1, 1));
        tenancy.setAdvancePaid(3000L);
        when(paymentRepository.sumAdvanceAppliedByTenancy(tenancy)).thenReturn(0L);
        when(paymentRepository.findByTenancyAndMonth(
                        org.mockito.ArgumentMatchers.eq(tenancy), org.mockito.ArgumentMatchers.anyString()))
                .thenReturn(Optional.empty());
        when(priceChangeRepository.findByRoomOrderByDateAscIdAsc(room)).thenReturn(List.of());
        List<Payment> saved = new ArrayList<>();
        when(paymentRepository.save(any(Payment.class))).thenAnswer(inv -> {
            Payment row = inv.getArgument(0);
            saved.add(row);
            return row;
        });

        service.ensureRentRows(tenancy);

        assertThat(saved).extracting(Payment::getMonth)
                .containsExactly("2027-01", "2027-02", "2027-03");
        assertThat(saved).allSatisfy(row -> {
            assertThat(row.getRentAmount()).isEqualTo(1000L);
            assertThat(row.getRentPaidAmount()).isEqualTo(1000L);
            assertThat(row.getAdvanceAppliedAmount()).isEqualTo(1000L);
        });
    }

    @Test
    void ensureRentRows_existingMoveInRowPaidByAdvance_extendsToRemainingCoveredMonths() {
        // Mikesh's current DB state: Jan 2027 row exists, Rs 1,000 of the Rs 3,000
        // advance already applied to it; Feb and Mar do not exist yet.
        Room room = Room.builder().id(3L).name("Room 101").monthlyRent(1000L).build();
        tenancy.setRoom(room);
        tenancy.setStartDate(LocalDate.of(2027, 1, 1));
        tenancy.setAdvancePaid(3000L);
        Payment january = Payment.builder().id(50L).tenancy(tenancy).month("2027-01")
                .rentAmount(1000L).rentPaidAmount(1000L).advanceAppliedAmount(1000L).build();
        when(paymentRepository.sumAdvanceAppliedByTenancy(tenancy)).thenReturn(1000L);
        when(paymentRepository.findByTenancyAndMonth(
                        org.mockito.ArgumentMatchers.eq(tenancy), org.mockito.ArgumentMatchers.anyString()))
                .thenAnswer(inv -> "2027-01".equals(inv.getArgument(1)) ? Optional.of(january) : Optional.empty());
        when(priceChangeRepository.findByRoomOrderByDateAscIdAsc(room)).thenReturn(List.of());
        List<Payment> saved = new ArrayList<>();
        when(paymentRepository.save(any(Payment.class))).thenAnswer(inv -> {
            Payment row = inv.getArgument(0);
            saved.add(row);
            return row;
        });

        service.ensureRentRows(tenancy);

        assertThat(saved).extracting(Payment::getMonth).containsExactly("2027-02", "2027-03");
        assertThat(saved).allSatisfy(row -> {
            assertThat(row.getRentPaidAmount()).isEqualTo(1000L);
            assertThat(row.getAdvanceAppliedAmount()).isEqualTo(1000L);
        });
        assertThat(january.getRentPaidAmount()).isEqualTo(1000L);
        assertThat(january.getAdvanceAppliedAmount()).isEqualTo(1000L);
    }

    @Test
    void getPaymentSummary_totalsAndMonthlyRentMatchCurrentPaymentSection() {
        Room room = Room.builder().id(3L).name("Room 101").monthlyRent(12000L).status(RoomStatus.RENTED).build();
        tenancy.setRoom(room);
        tenancy.setTenant(User.builder().id(9L).fullName("Ram Sharma").build());
        tenancy.setAdvancePaid(24000L);
        when(tenancyRepository.findById(7L)).thenReturn(Optional.of(tenancy));
        stubEnsureRentRows(room);

        // Mar..Dec 2026 at Rs 12,000: Dec unpaid, Nov partly paid (6,000), the rest paid in full.
        // Electricity: 7,780 billed / 7,000 paid. Water: 2,400 billed / 2,400 paid.
        String[] months = {"2026-12", "2026-11", "2026-10", "2026-09", "2026-08",
                "2026-07", "2026-06", "2026-05", "2026-04", "2026-03"};
        List<Payment> rows = new ArrayList<>();
        for (int i = 0; i < months.length; i++) {
            long paid = i == 0 ? 0L : i == 1 ? 6000L : 12000L;
            Payment row = Payment.builder().id((long) (i + 1)).tenancy(tenancy).month(months[i])
                    .rentAmount(12000L).rentPaidAmount(paid).build();
            if (i == 0) { row.setElectricityAmount(780L); row.setElectricityPaid(false); }
            if (i == 1) { row.setElectricityAmount(7000L); row.setElectricityPaid(true); }
            if (i == 2) { row.setWaterAmount(2400L); row.setWaterPaid(true); }
            rows.add(row);
        }
        when(paymentRepository.findByTenancyOrderByMonthDesc(tenancy)).thenReturn(rows);

        PaymentDtos.PaymentSummaryResponse summary = service.getPaymentSummary(7L);

        assertThat(summary.tenancyId()).isEqualTo(7L);
        assertThat(summary.roomName()).isEqualTo("Room 101");
        assertThat(summary.roomStatus()).isEqualTo(RoomStatus.RENTED);
        assertThat(summary.tenantName()).isEqualTo("Ram Sharma");
        assertThat(summary.startDate()).isEqualTo(LocalDate.of(2026, 3, 1));
        assertThat(summary.endDate()).isNull();
        assertThat(summary.advancePaid()).isEqualTo(24000L);

        assertThat(summary.rent()).isEqualTo(new PaymentDtos.SummaryLineResponse(120000L, 102000L, 18000L));
        assertThat(summary.electricity()).isEqualTo(new PaymentDtos.SummaryLineResponse(7780L, 7000L, 780L));
        assertThat(summary.water()).isEqualTo(new PaymentDtos.SummaryLineResponse(2400L, 2400L, 0L));
        assertThat(summary.total()).isEqualTo(new PaymentDtos.SummaryLineResponse(130180L, 111400L, 18780L));

        assertThat(summary.monthlyRent()).hasSize(10);
        assertThat(summary.monthlyRent().get(0)).isEqualTo(new PaymentDtos.MonthlyRentRowResponse(
                1L, "2026-12", 12000L, 0L, 12000L, RentPaymentStatus.UNPAID));
        assertThat(summary.monthlyRent().get(1)).isEqualTo(new PaymentDtos.MonthlyRentRowResponse(
                2L, "2026-11", 12000L, 6000L, 6000L, RentPaymentStatus.PARTLY_PAID));
        assertThat(summary.monthlyRent().get(2).status()).isEqualTo(RentPaymentStatus.PAID);
        assertThat(summary.payments()).hasSize(10);
        assertThat(summary.paymentLog()).isEmpty();
    }

    @Test
    void getPaymentSummary_billOnlyRow_countsInTotalsButNotInMonthlyRent() {
        Room room = Room.builder().id(3L).name("Room 101").monthlyRent(12000L).status(RoomStatus.RENTED).build();
        tenancy.setRoom(room);
        tenancy.setTenant(User.builder().id(9L).fullName("Ram Sharma").build());
        when(tenancyRepository.findById(7L)).thenReturn(Optional.of(tenancy));
        stubEnsureRentRows(room);
        when(paymentRepository.findByTenancyOrderByMonthDesc(tenancy)).thenReturn(List.of(
                Payment.builder().id(1L).tenancy(tenancy).month("2026-11")
                        .electricityAmount(500L).electricityPaid(false).build()));

        PaymentDtos.PaymentSummaryResponse summary = service.getPaymentSummary(7L);

        assertThat(summary.rent()).isEqualTo(new PaymentDtos.SummaryLineResponse(0L, 0L, 0L));
        assertThat(summary.electricity()).isEqualTo(new PaymentDtos.SummaryLineResponse(500L, 0L, 500L));
        assertThat(summary.monthlyRent()).isEmpty();
        assertThat(summary.payments()).singleElement()
                .satisfies(p -> assertThat(p.rent()).isNull());
    }

    @Test
    void requireRoomIdOfPayment_returnsRoomIdThroughTenancy() {
        Room room = Room.builder().id(3L).name("Room 101").monthlyRent(1000L).build();
        tenancy.setRoom(room);
        Payment payment = Payment.builder().id(50L).tenancy(tenancy).month("2027-01")
                .electricityAmount(500L).electricityPaid(false).build();
        when(paymentRepository.findById(50L)).thenReturn(Optional.of(payment));

        assertThat(service.requireRoomIdOfPayment(50L)).isEqualTo(3L);
    }

    @Test
    void requireRoomIdOfPayment_unknownPayment_throwsNotFound() {
        when(paymentRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.requireRoomIdOfPayment(99L))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("Bill not found");
    }

    @Test
    void getCurrentPaymentSummary_vacantRoom_throwsNotFound() {
        Room room = Room.builder().id(3L).name("Room 101").monthlyRent(12000L).status(RoomStatus.VACANT).build();
        when(tenancyRepository.findByRoomAndEndDateIsNull(room)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getCurrentPaymentSummary(room))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("No current tenant");
    }
}
