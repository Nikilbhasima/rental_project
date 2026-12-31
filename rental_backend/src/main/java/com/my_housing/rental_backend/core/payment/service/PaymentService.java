package com.my_housing.rental_backend.core.payment.service;

import com.my_housing.rental_backend.config.exception.custom.ConflictException;
import com.my_housing.rental_backend.config.exception.custom.NotFoundException;
import com.my_housing.rental_backend.core.payment.dto.PaymentDtos;
import com.my_housing.rental_backend.core.payment.entity.Payment;
import com.my_housing.rental_backend.core.payment.entity.PaymentLog;
import com.my_housing.rental_backend.core.payment.repo.PaymentLogRepository;
import com.my_housing.rental_backend.core.payment.repo.PaymentRepository;
import com.my_housing.rental_backend.core.room.entity.PriceChange;
import com.my_housing.rental_backend.core.room.entity.Room;
import com.my_housing.rental_backend.core.room.repo.PriceChangeRepository;
import com.my_housing.rental_backend.core.tenancy.entity.Tenancy;
import com.my_housing.rental_backend.core.tenancy.repo.TenancyRepository;
import com.my_housing.rental_backend.enums.BillType;
import com.my_housing.rental_backend.enums.PaymentLogType;
import com.my_housing.rental_backend.enums.RentPaymentStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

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
    private final PaymentLogRepository paymentLogRepository;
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
     * using the price in effect in that month. Called on read, like the mock did,
     * and at assign time so a new tenant's monthly payment exists straight away.
     * A future move-in still gets its move-in month row right away, so the
     * upcoming rent and the advance applied to it are visible in the Current
     * Payment tab before the tenant arrives.
     * <p>
     * The move-in month is pro-rated per day when the tenant moves in mid-month
     * (days from move-in to month-end, inclusive, at that month's price, rounded
     * to whole rupees). The tenancy's advance is then applied automatically,
     * oldest month first; any leftover advance is applied to later months as
     * their rows are created ({@code advanceAppliedAmount} tracks how much of
     * each row's paid amount came from the advance, so it is never applied twice).
     * While advance remains, future months it covers are created ahead of time
     * too (e.g. Rs 3,000 advance at Rs 1,000/month shows Jan–Mar as paid); the
     * first future month it only partly covers is created as partly paid, and
     * creation stops there. Future months with no advance left are created when
     * their month arrives — i.e. after the previous month ends, on the next
     * payments/summary read — so each new month's rent and bills rows appear
     * automatically.
     */
    @Transactional
    public void ensureRentRows(Tenancy tenancy) {
        ensureRentRowsInternal(tenancy, today());
    }

    private void ensureRentRowsInternal(Tenancy tenancy, LocalDate advanceLogDate) {
        if (!tenancy.isActive()) {
            return;
        }
        backfillLegacyAdvanceLogs(tenancy, advanceLogDate);
        Room room = tenancy.getRoom();
        long advancePaid = tenancy.getAdvancePaid() == null ? 0L : tenancy.getAdvancePaid();
        Long alreadyApplied = paymentRepository.sumAdvanceAppliedByTenancy(tenancy);
        long remainingAdvance = Math.max(0L, advancePaid - (alreadyApplied == null ? 0L : alreadyApplied));
        YearMonth startMonth = YearMonth.from(tenancy.getStartDate());
        YearMonth currentMonth = YearMonth.from(today());
        YearMonth last = currentMonth.isBefore(startMonth) ? startMonth : currentMonth;
        YearMonth m = startMonth;
        while (!m.isAfter(last)) {
            String month = m.format(MONTH_FMT);
            LocalDate monthStart = m.atDay(1).isBefore(tenancy.getStartDate()) ? tenancy.getStartDate() : m.atDay(1);
            Long rentDue = rentDueFor(tenancy, m, priceAt(room, monthStart));
            var existing = paymentRepository.findByTenancyAndMonth(tenancy, month);
            if (existing.isEmpty()) {
                long applied = rentDue == null ? 0L : Math.min(rentDue, remainingAdvance);
                remainingAdvance -= applied;
                Payment savedRow = paymentRepository.save(Payment.builder()
                        .tenancy(tenancy).month(month)
                        .rentAmount(rentDue).rentPaidAmount(applied).advanceAppliedAmount(applied)
                        .build());
                if (applied > 0) {
                    saveLog(tenancy, savedRow, PaymentLogType.ADVANCE_APPLIED, applied, month, null, advanceLogDate);
                }
            } else if (existing.get().getRentAmount() == null) {
                long applied = rentDue == null ? 0L : Math.min(rentDue, remainingAdvance);
                remainingAdvance -= applied;
                existing.get().setRentAmount(rentDue);
                existing.get().setRentPaidAmount(applied);
                existing.get().setAdvanceAppliedAmount(applied);
                if (applied > 0) {
                    saveLog(tenancy, existing.get(), PaymentLogType.ADVANCE_APPLIED, applied, month, null, advanceLogDate);
                }
            } else if (remainingAdvance > 0) {
                // Existing rent row with advance still unapplied (e.g. created before
                // advance application, or a month the remaining advance now reaches):
                // top it up oldest-first. Already-applied advance was subtracted above.
                Payment row = existing.get();
                long paid = row.getRentPaidAmount() == null ? 0L : row.getRentPaidAmount();
                long pending = row.getRentAmount() - paid;
                if (pending > 0) {
                    long applied = Math.min(pending, remainingAdvance);
                    remainingAdvance -= applied;
                    row.setRentPaidAmount(paid + applied);
                    long prevApplied = row.getAdvanceAppliedAmount() == null ? 0L : row.getAdvanceAppliedAmount();
                    row.setAdvanceAppliedAmount(prevApplied + applied);
                    if (applied > 0) {
                        saveLog(tenancy, row, PaymentLogType.ADVANCE_APPLIED, applied, month, null, advanceLogDate);
                    }
                }
            }
            // Advance still left at the current bound: create the next month too
            // (it is covered, partly or fully, by the advance). Uncovered future
            // months are not created here; they appear when their month arrives.
            if (m.equals(last) && remainingAdvance > 0 && rentDue != null && rentDue > 0) {
                last = last.plusMonths(1);
            }
            m = m.plusMonths(1);
        }
    }

    /**
     * Tenancies created before the payment log existed have an advance applied to
     * rent rows but no log entries. Backfill once, from the tenancy's own advance
     * figures: one receipt (dated when the tenancy was created) and one applied
     * entry per row that already carries applied advance. No-op when either kind
     * of entry already exists (new tenancies log at assign/record time).
     */
    private void backfillLegacyAdvanceLogs(Tenancy tenancy, LocalDate fallbackDate) {
        long advancePaid = tenancy.getAdvancePaid() == null ? 0L : tenancy.getAdvancePaid();
        if (advancePaid <= 0) {
            return;
        }
        LocalDate receiptDate = tenancy.getCreatedAt() != null
                ? LocalDate.ofInstant(tenancy.getCreatedAt(), clock.getZone())
                : fallbackDate;
        if (paymentLogRepository.countByTenancyAndType(tenancy, PaymentLogType.ADVANCE_RECEIVED) == 0) {
            saveLog(tenancy, null, PaymentLogType.ADVANCE_RECEIVED, advancePaid, null, null, receiptDate);
        }
        if (paymentLogRepository.countByTenancyAndType(tenancy, PaymentLogType.ADVANCE_APPLIED) == 0) {
            for (Payment row : paymentRepository.findByTenancyOrderByMonthDesc(tenancy)) {
                long applied = row.getAdvanceAppliedAmount() == null ? 0L : row.getAdvanceAppliedAmount();
                if (applied > 0) {
                    saveLog(tenancy, row, PaymentLogType.ADVANCE_APPLIED, applied, row.getMonth(), null, receiptDate);
                }
            }
        }
    }

    private PaymentLog saveLog(Tenancy tenancy, Payment payment, PaymentLogType type, Long amount,
                               String month, BillType billType, LocalDate date) {
        return paymentLogRepository.save(PaymentLog.builder()
                .tenancy(tenancy).payment(payment).type(type).amount(amount)
                .month(month).billType(billType).date(date)
                .build());
    }

    /** Log an advance receipt (at assign time, via TenancyService). No-op for a zero advance. */
    @Transactional
    public void logAdvanceReceived(Tenancy tenancy, Long amount, LocalDate date) {
        if (amount != null && amount > 0) {
            saveLog(tenancy, null, PaymentLogType.ADVANCE_RECEIVED, amount, null, null,
                    date == null ? today() : date);
        }
    }

    /** Rent due for one month: the month's price, pro-rated per day in the move-in month. */
    private static Long rentDueFor(Tenancy tenancy, YearMonth month, Long price) {
        if (price == null) {
            return null;
        }
        if (!month.equals(YearMonth.from(tenancy.getStartDate()))) {
            return price;
        }
        int daysInMonth = month.lengthOfMonth();
        int remainingDays = daysInMonth - tenancy.getStartDate().getDayOfMonth() + 1;
        if (remainingDays >= daysInMonth) {
            return price;
        }
        // Round half up to whole rupees: floor((2 * price * remainingDays + daysInMonth) / (2 * daysInMonth)).
        return (price * remainingDays * 2 + daysInMonth) / (2L * daysInMonth);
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
                : new PaymentDtos.BillResponse(p.getElectricityAmount(), p.electricityPaidTotal(), p.isElectricityPaid());
        PaymentDtos.BillResponse water = p.getWaterAmount() == null ? null
                : new PaymentDtos.BillResponse(p.getWaterAmount(), p.waterPaidTotal(), p.isWaterPaid());
        return new PaymentDtos.PaymentResponse(p.getId(), p.getTenancy().getId(), p.getMonth(), rent, electricity, water);
    }

    public static PaymentDtos.PaymentLogResponse toLogResponse(PaymentLog log) {
        return new PaymentDtos.PaymentLogResponse(log.getId(), log.getDate(), log.getType(), log.getAmount(),
                log.getMonth(), log.getBillType(),
                log.getPayment() == null ? null : log.getPayment().getId());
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

    /** Summary for the owner's room "Current Payment" tab, for any tenancy (current or past). */
    @Transactional
    public PaymentDtos.PaymentSummaryResponse getPaymentSummary(Long tenancyId) {
        return toPaymentSummary(requireTenancy(tenancyId));
    }

    /** Same summary, started from the room: uses the room's current tenant. 404 when the room is vacant. */
    @Transactional
    public PaymentDtos.PaymentSummaryResponse getCurrentPaymentSummary(Room room) {
        Tenancy tenancy = tenancyRepository.findByRoomAndEndDateIsNull(room)
                .orElseThrow(() -> new NotFoundException("No current tenant for this room."));
        return toPaymentSummary(tenancy);
    }

    private PaymentDtos.PaymentSummaryResponse toPaymentSummary(Tenancy tenancy) {
        ensureRentRows(tenancy);
        List<Payment> rows = paymentRepository.findByTenancyOrderByMonthDesc(tenancy);

        // Totals since move-in: a bill counts its amount paid when marked paid, or its
        // partial paid amount otherwise; unset bills (null amount) count as 0.
        long rentBilled = 0, rentPaid = 0;
        long electricityBilled = 0, electricityPaid = 0;
        long waterBilled = 0, waterPaid = 0;
        List<PaymentDtos.MonthlyRentRowResponse> monthlyRent = new ArrayList<>();
        for (Payment p : rows) {
            if (p.getRentAmount() != null) {
                long paid = p.getRentPaidAmount() == null ? 0L : p.getRentPaidAmount();
                long pending = p.getRentAmount() - paid;
                rentBilled += p.getRentAmount();
                rentPaid += paid;
                RentPaymentStatus status = pending <= 0 ? RentPaymentStatus.PAID
                        : paid > 0 ? RentPaymentStatus.PARTLY_PAID : RentPaymentStatus.UNPAID;
                monthlyRent.add(new PaymentDtos.MonthlyRentRowResponse(
                        p.getId(), p.getMonth(), p.getRentAmount(), paid, pending, status));
            }
            if (p.getElectricityAmount() != null) {
                electricityBilled += p.getElectricityAmount();
                electricityPaid += p.electricityPaidTotal();
            }
            if (p.getWaterAmount() != null) {
                waterBilled += p.getWaterAmount();
                waterPaid += p.waterPaidTotal();
            }
        }

        var tenantName = tenancy.getTenant().getFullName() != null
                ? tenancy.getTenant().getFullName() : "Name not added yet";
        return new PaymentDtos.PaymentSummaryResponse(
                tenancy.getId(), tenancy.getRoom().getId(), tenancy.getRoom().getName(), tenancy.getRoom().getStatus(),
                tenancy.getTenant().getId(), tenantName, tenancy.getStartDate(), tenancy.getEndDate(),
                tenancy.getAdvancePaid(),
                summaryLine(rentBilled, rentPaid),
                summaryLine(electricityBilled, electricityPaid),
                summaryLine(waterBilled, waterPaid),
                summaryLine(rentBilled + electricityBilled + waterBilled, rentPaid + electricityPaid + waterPaid),
                monthlyRent,
                rows.stream().map(PaymentService::toResponse).toList(),
                paymentLogRepository.findByTenancyOrderByDateDescIdDesc(tenancy).stream()
                        .map(PaymentService::toLogResponse).toList());
    }

    private static PaymentDtos.SummaryLineResponse summaryLine(long billed, long paid) {
        return new PaymentDtos.SummaryLineResponse(billed, paid, billed - paid);
    }

    @Transactional
    public void addBill(Long tenancyId, PaymentDtos.AddBillRequest req) {
        assertAmount(req.amount());
        YearMonth month = parseMonth(req.month());
        // A month's electricity/water amount is only known at the end of that
        // month (meter reading), so it can be added only after the month ends.
        // Rent for the month exists from its start; utilities do not.
        if (!month.isBefore(YearMonth.from(today()))) {
            throw new ConflictException("Utility bills for " + month.format(MONTH_FMT)
                    + " can be added only after the month ends.");
        }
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
            row.applyElectricityPayment(paid ? req.amount() : 0L);
        } else {
            row.setWaterAmount(req.amount());
            row.applyWaterPayment(paid ? req.amount() : 0L);
        }
        Payment savedRow = paymentRepository.save(row);
        saveLog(tenancy, savedRow, PaymentLogType.BILL_ADDED, req.amount(), req.month(), req.type(), today());
        if (paid) {
            saveLog(tenancy, savedRow, PaymentLogType.BILL_PAID, req.amount(), req.month(), req.type(), today());
        }
    }

    /**
     * Room id for a payment, for the controller's visibility check. Must run inside a
     * transaction: with open-in-view off, the payment loaded by the controller is
     * detached and its lazy tenancy proxy cannot be initialized there
     * ("Could not initialize proxy [Tenancy#..] - no session").
     */
    @Transactional(readOnly = true)
    public Long requireRoomIdOfPayment(Long paymentId) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new NotFoundException("Bill not found."));
        return payment.getTenancy().getRoom().getId();
    }

    @Transactional
    public PaymentDtos.PaymentResponse updateBill(Long paymentId, BillType type, PaymentDtos.UpdateBillRequest req) {
        Payment row = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new NotFoundException("Bill not found."));
        boolean isElectricity = type == BillType.ELECTRICITY;
        Long oldAmount = isElectricity ? row.getElectricityAmount() : row.getWaterAmount();
        if (oldAmount == null) throw new NotFoundException("Bill not found.");
        long oldPaidAmount = isElectricity ? row.electricityPaidTotal() : row.waterPaidTotal();
        boolean oldPaid = oldPaidAmount >= oldAmount;
        if (req.amount() != null) assertAmount(req.amount());
        long newAmount = req.amount() != null ? req.amount() : oldAmount;

        // paidAmount = payment received now (added to what was already paid);
        // it takes precedence over the paid flag.
        long newPaidAmount;
        if (req.paidAmount() != null) {
            newPaidAmount = Math.min(oldPaidAmount + req.paidAmount(), newAmount);
        } else if (req.paid() != null) {
            newPaidAmount = req.paid() ? newAmount : 0L;
        } else {
            newPaidAmount = Math.min(oldPaidAmount, newAmount);
        }
        boolean newPaid = newPaidAmount >= newAmount;
        if (isElectricity) {
            row.setElectricityAmount(newAmount);
            row.applyElectricityPayment(newPaidAmount);
        } else {
            row.setWaterAmount(newAmount);
            row.applyWaterPayment(newPaidAmount);
        }
        paymentRepository.save(row);
        if (newAmount != oldAmount) {
            saveLog(row.getTenancy(), row, PaymentLogType.BILL_UPDATED, newAmount, row.getMonth(), type, today());
        }
        if (newPaid && !oldPaid) {
            saveLog(row.getTenancy(), row, PaymentLogType.BILL_PAID, newAmount, row.getMonth(), type, today());
        } else if (!newPaid && oldPaid) {
            saveLog(row.getTenancy(), row, PaymentLogType.BILL_UNPAID, newAmount, row.getMonth(), type, today());
        } else if (newPaidAmount != oldPaidAmount) {
            saveLog(row.getTenancy(), row, PaymentLogType.BILL_PAYMENT, newPaidAmount - oldPaidAmount,
                    row.getMonth(), type, today());
        }
        return toResponse(row);
    }

    /**
     * One payment covering several months' rent at once: the smallest pending
     * amounts are cleared first, and the remainder goes to the next month (so a
     * part-payment always lands on the last month reached). Every month's slice
     * is logged separately. Month-specific part payments still use {@link #recordRentPayment}.
     */
    @Transactional
    public void recordBulkRentPayment(Long tenancyId, PaymentDtos.RecordBulkPaymentRequest req) {
        assertAmount(req.amount());
        Tenancy tenancy = requireTenancy(tenancyId);
        ensureRentRows(tenancy);
        List<Payment> rows = paymentRepository.findByTenancyOrderByMonthDesc(tenancy).stream()
                .filter(p -> p.getRentAmount() != null)
                .filter(p -> rentPending(p) > 0)
                .sorted(pendingFirstOrder())
                .toList();
        long totalPending = rows.stream().mapToLong(PaymentService::rentPending).sum();
        if (totalPending == 0) {
            throw new ConflictException("No rent is pending.");
        }
        if (req.amount() > totalPending) {
            throw new ConflictException("Only Rs. " + totalPending + " rent is pending.");
        }
        long left = req.amount();
        for (Payment row : rows) {
            if (left <= 0) break;
            long applied = Math.min(rentPending(row), left);
            row.setRentPaidAmount((row.getRentPaidAmount() == null ? 0L : row.getRentPaidAmount()) + applied);
            left -= applied;
            saveLog(tenancy, row, PaymentLogType.RENT_PAYMENT, applied, row.getMonth(), null, today());
        }
        paymentRepository.saveAll(rows);
    }

    /**
     * One payment covering several utility bills (water/electricity across months):
     * smallest pending bill first, remainder on the next bill — e.g. water Rs 200 +
     * electricity Rs 300 paid with Rs 400 clears water and leaves Rs 100 due on electricity.
     */
    @Transactional
    public void recordBulkUtilityPayment(Long tenancyId, PaymentDtos.RecordBulkPaymentRequest req) {
        assertAmount(req.amount());
        Tenancy tenancy = requireTenancy(tenancyId);
        record BulkItem(Payment row, BillType type, long pending) {}
        List<BulkItem> items = new ArrayList<>();
        for (Payment row : paymentRepository.findByTenancyOrderByMonthDesc(tenancy)) {
            if (row.getElectricityAmount() != null && row.getElectricityAmount() - row.electricityPaidTotal() > 0) {
                items.add(new BulkItem(row, BillType.ELECTRICITY, row.getElectricityAmount() - row.electricityPaidTotal()));
            }
            if (row.getWaterAmount() != null && row.getWaterAmount() - row.waterPaidTotal() > 0) {
                items.add(new BulkItem(row, BillType.WATER, row.getWaterAmount() - row.waterPaidTotal()));
            }
        }
        long totalPending = items.stream().mapToLong(BulkItem::pending).sum();
        if (totalPending == 0) {
            throw new ConflictException("No utility bill is pending.");
        }
        if (req.amount() > totalPending) {
            throw new ConflictException("Only Rs. " + totalPending + " utility bills are pending.");
        }
        items.sort(Comparator.comparingLong(BulkItem::pending)
                .thenComparing(item -> item.row().getMonth())
                .thenComparing(item -> item.type().name()));
        long left = req.amount();
        Set<Payment> touched = new LinkedHashSet<>();
        for (BulkItem item : items) {
            if (left <= 0) break;
            Payment row = item.row();
            long applied = Math.min(item.pending(), left);
            if (item.type() == BillType.ELECTRICITY) {
                row.applyElectricityPayment(row.electricityPaidTotal() + applied);
            } else {
                row.applyWaterPayment(row.waterPaidTotal() + applied);
            }
            touched.add(row);
            left -= applied;
            long pendingAfter = item.pending() - applied;
            saveLog(tenancy, row, pendingAfter == 0 ? PaymentLogType.BILL_PAID : PaymentLogType.BILL_PAYMENT,
                    applied, row.getMonth(), item.type(), today());
        }
        paymentRepository.saveAll(touched);
    }

    private static long rentPending(Payment p) {
        return p.getRentAmount() - (p.getRentPaidAmount() == null ? 0L : p.getRentPaidAmount());
    }

    /** Smallest pending amount first; equal amounts go to the oldest month first. */
    private static Comparator<Payment> pendingFirstOrder() {
        return Comparator.comparingLong(PaymentService::rentPending).thenComparing(Payment::getMonth);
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
        saveLog(tenancy, row, PaymentLogType.RENT_PAYMENT, req.amount(), req.month(), null, today());
    }

    /**
     * Advance money received after move-in (e.g. tenant pays several months ahead
     * in April). Adds to the tenancy's advance total, logs the receipt, then
     * applies it oldest-first — creating advance-covered future months — with
     * each application logged on the receipt date.
     */
    @Transactional
    public void recordAdvancePayment(Long tenancyId, PaymentDtos.RecordAdvanceRequest req) {
        assertAmount(req.amount());
        LocalDate paidDate = parseAdvanceDate(req.date());
        Tenancy tenancy = requireTenancy(tenancyId);
        long current = tenancy.getAdvancePaid() == null ? 0L : tenancy.getAdvancePaid();
        tenancy.setAdvancePaid(current + req.amount());
        tenancyRepository.save(tenancy);
        saveLog(tenancy, null, PaymentLogType.ADVANCE_RECEIVED, req.amount(), null, null, paidDate);
        ensureRentRowsInternal(tenancy, paidDate);
    }

    private LocalDate parseAdvanceDate(String raw) {
        if (raw == null || raw.isBlank()) {
            return today();
        }
        LocalDate date;
        try {
            date = LocalDate.parse(raw.trim());
        } catch (DateTimeParseException e) {
            throw new ConflictException("Enter a valid advance date.");
        }
        if (date.isAfter(today())) {
            throw new ConflictException("Advance date cannot be in the future.");
        }
        return date;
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
