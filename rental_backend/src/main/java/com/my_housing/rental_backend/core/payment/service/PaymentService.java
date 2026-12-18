package com.my_housing.rental_backend.core.payment.service;

import com.my_housing.rental_backend.config.exception.custom.ConflictException;
import com.my_housing.rental_backend.config.exception.custom.NotFoundException;
import com.my_housing.rental_backend.core.payment.dto.PaymentDtos;
import com.my_housing.rental_backend.core.payment.entity.Payment;
import com.my_housing.rental_backend.core.payment.repo.PaymentRepository;
import com.my_housing.rental_backend.core.room.entity.PriceChange;
import com.my_housing.rental_backend.core.room.entity.Room;
import com.my_housing.rental_backend.core.room.repo.PriceChangeRepository;
import com.my_housing.rental_backend.core.tenancy.entity.Tenancy;
import com.my_housing.rental_backend.core.tenancy.repo.TenancyRepository;
import com.my_housing.rental_backend.enums.BillType;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Monthly payment rows for a tenancy.
 * Mirrors the rules the frontend mock implemented: rent rows are created for every
 * month from move-in until now at the price in effect that month; past months never
 * change when the room price changes.
 */
@Service
@RequiredArgsConstructor
public class PaymentService {

    private static final DateTimeFormatter MONTH_FMT = DateTimeFormatter.ofPattern("yyyy-MM");

    private final PaymentRepository paymentRepository;
    private final TenancyRepository tenancyRepository;
    private final PriceChangeRepository priceChangeRepository;
    private final Clock clock;

    @Value("${app.rental.rent-due-day:5}")
    private int rentDueDay;

    // ---------- helpers ----------

    public static void assertAmount(Long amount) {
        if (amount == null || amount <= 0) {
            throw new ConflictException("Enter an amount greater than zero.");
        }
    }

    public static YearMonth parseMonth(String month) {
        try {
            return YearMonth.parse(month, MONTH_FMT);
        } catch (RuntimeException e) {
            throw new ConflictException("Choose a valid month.");
        }
    }

    public String currentMonth() {
        return YearMonth.from(LocalDate.now(clock)).format(MONTH_FMT);
    }

    public LocalDate today() {
        return LocalDate.now(clock);
    }

    /** The room's price in effect on {@code date} (latest price change on/before it). */
    public Long priceAt(Room room, LocalDate date) {
        List<PriceChange> changes = priceChangeRepository.findByRoomOrderByDateAscIdAsc(room);
        Long price = room.getMonthlyRent();
        for (PriceChange change : changes) {
            if (!change.getDate().isAfter(date)) {
                price = change.getNewPrice();
            }
        }
        return price;
    }

    /**
     * Makes sure the tenancy has a rent row for every month from move-in until now,
     * using the price in effect in that month. Called on read, like the mock did.
     */
    @Transactional
    public void ensureRentRows(Tenancy tenancy) {
        if (!tenancy.isActive()) {
            return;
        }
        Room room = tenancy.getRoom();
        YearMonth last = YearMonth.from(today());
        for (YearMonth m = YearMonth.from(tenancy.getStartDate()); !m.isAfter(last); m = m.plusMonths(1)) {
            String month = m.format(MONTH_FMT);
            LocalDate monthStart = m.atDay(1).isBefore(tenancy.getStartDate()) ? tenancy.getStartDate() : m.atDay(1);
            Long price = priceAt(room, monthStart);
            var existing = paymentRepository.findByTenancyAndMonth(tenancy, month);
            if (existing.isEmpty()) {
                paymentRepository.save(Payment.builder()
                        .tenancy(tenancy).month(month)
                        .rentAmount(price).rentPaidAmount(0L)
                        .build());
            } else if (existing.get().getRentAmount() == null) {
                existing.get().setRentAmount(price);
                existing.get().setRentPaidAmount(0L);
            }
        }
    }

    public Tenancy requireTenancy(Long tenancyId) {
        return tenancyRepository.findById(tenancyId)
                .orElseThrow(() -> new NotFoundException("Tenancy not found."));
    }

    // ---------- mapping ----------

    public static PaymentDtos.PaymentResponse toResponse(Payment p) {
        PaymentDtos.RentResponse rent = p.getRentAmount() == null ? null
                : new PaymentDtos.RentResponse(p.getRentAmount(), p.getRentPaidAmount() == null ? 0L : p.getRentPaidAmount());
        PaymentDtos.BillResponse electricity = p.getElectricityAmount() == null ? null
                : new PaymentDtos.BillResponse(p.getElectricityAmount(), p.isElectricityPaid());
        PaymentDtos.BillResponse water = p.getWaterAmount() == null ? null
                : new PaymentDtos.BillResponse(p.getWaterAmount(), p.isWaterPaid());
        return new PaymentDtos.PaymentResponse(p.getId(), p.getTenancy().getId(), p.getMonth(), rent, electricity, water);
    }

    // ---------- owner endpoints ----------

    /** Write transaction on purpose: ensuring this month's rent row may create rows. */
    @Transactional
    public List<PaymentDtos.PaymentResponse> getPayments(Long tenancyId) {
        Tenancy tenancy = requireTenancy(tenancyId);
        return paymentsWithEnsuredRows(tenancy);
    }

    public List<PaymentDtos.PaymentResponse> paymentsWithEnsuredRows(Tenancy tenancy) {
        ensureRentRows(tenancy);
        return paymentRepository.findByTenancyOrderByMonthDesc(tenancy).stream()
                .map(PaymentService::toResponse)
                .toList();
    }

    @Transactional
    public void addBill(Long tenancyId, PaymentDtos.AddBillRequest req) {
        assertAmount(req.amount());
        YearMonth month = parseMonth(req.month());
        Tenancy tenancy = requireTenancy(tenancyId);
        var existing = paymentRepository.findByTenancyAndMonth(tenancy, month.format(MONTH_FMT));
        Payment row;
        if (existing.isPresent()) {
            row = existing.get();
            if (req.type() == BillType.ELECTRICITY && row.getElectricityAmount() != null
                    || req.type() == BillType.WATER && row.getWaterAmount() != null) {
                throw new ConflictException("This bill is already added for this month. Click its amount in the table to update it.");
            }
        } else {
            row = Payment.builder().tenancy(tenancy).month(month.format(MONTH_FMT)).rentPaidAmount(0L).build();
        }
        boolean paid = Boolean.TRUE.equals(req.paid());
        if (req.type() == BillType.ELECTRICITY) {
            row.setElectricityAmount(req.amount());
            row.setElectricityPaid(paid);
        } else {
            row.setWaterAmount(req.amount());
            row.setWaterPaid(paid);
        }
        paymentRepository.save(row);
    }

    @Transactional
    public PaymentDtos.PaymentResponse updateBill(Long paymentId, BillType type, PaymentDtos.UpdateBillRequest req) {
        Payment row = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new NotFoundException("Bill not found."));
        if (type == BillType.ELECTRICITY) {
            if (row.getElectricityAmount() == null) throw new NotFoundException("Bill not found.");
            if (req.amount() != null) { assertAmount(req.amount()); row.setElectricityAmount(req.amount()); }
            if (req.paid() != null) row.setElectricityPaid(req.paid());
        } else {
            if (row.getWaterAmount() == null) throw new NotFoundException("Bill not found.");
            if (req.amount() != null) { assertAmount(req.amount()); row.setWaterAmount(req.amount()); }
            if (req.paid() != null) row.setWaterPaid(req.paid());
        }
        return toResponse(row);
    }

    @Transactional
    public void recordRentPayment(Long tenancyId, PaymentDtos.RecordRentRequest req) {
        assertAmount(req.amount());
        parseMonth(req.month());
        Tenancy tenancy = requireTenancy(tenancyId);
        ensureRentRows(tenancy);
        Payment row = paymentRepository.findByTenancyAndMonth(tenancy, req.month())
                .orElseThrow(() -> new ConflictException("No rent is set for this month."));
        if (row.getRentAmount() == null) {
            throw new ConflictException("No rent is set for this month.");
        }
        long paid = row.getRentPaidAmount() == null ? 0L : row.getRentPaidAmount();
        long pending = row.getRentAmount() - paid;
        if (req.amount() > pending) {
            throw new ConflictException("Only Rs. " + pending + " is pending for this month.");
        }
        row.setRentPaidAmount(paid + req.amount());
    }

    // ---------- room history / reminders ----------

    @Transactional
    public List<PaymentDtos.RoomPaymentRowResponse> getRoomPaymentHistory(Room room) {
        List<Tenancy> stays = tenancyRepository.findByRoomOrderByStartDateDescIdDesc(room);
        stays.forEach(this::ensureRentRows);
        Long roomId = room.getId();
        return paymentRepository.findAllByRoomIdOrderByMonthDesc(roomId).stream()
                .map(p -> {
                    Tenancy stay = p.getTenancy();
                    var r = toResponse(p);
                    String tenantName = stay.getTenant().getFullName() != null
                            ? stay.getTenant().getFullName() : "Name not added yet";
                    return new PaymentDtos.RoomPaymentRowResponse(p.getId(), p.getMonth(), stay.getId(),
                            tenantName, stay.getTenant().getPhone(), r.rent(), r.electricity(), r.water());
                })
                .toList();
    }

    public int rentDueDay() {
        return rentDueDay;
    }

    /** Due date for a month's rent: the usual due day, or move-in day if later. */
    public LocalDate dueDate(Tenancy tenancy, String month) {
        YearMonth ym = parseMonth(month);
        LocalDate usual = ym.atDay(Math.min(rentDueDay, ym.lengthOfMonth()));
        return usual.isBefore(tenancy.getStartDate()) ? tenancy.getStartDate() : usual;
    }
}
