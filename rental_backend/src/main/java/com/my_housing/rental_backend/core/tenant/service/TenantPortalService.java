package com.my_housing.rental_backend.core.tenant.service;

import com.my_housing.rental_backend.config.exception.custom.ConflictException;
import com.my_housing.rental_backend.config.exception.custom.NotFoundException;
import com.my_housing.rental_backend.core.complaint.repo.ComplaintRepository;
import com.my_housing.rental_backend.core.file.service.FileStorageService;
import com.my_housing.rental_backend.core.payment.dto.PaymentDtos;
import com.my_housing.rental_backend.core.payment.entity.Payment;
import com.my_housing.rental_backend.core.payment.repo.PaymentRepository;
import com.my_housing.rental_backend.core.payment.service.PaymentService;
import com.my_housing.rental_backend.core.room.dto.RoomDtos;
import com.my_housing.rental_backend.core.room.entity.PriceChange;
import com.my_housing.rental_backend.core.room.repo.PriceChangeRepository;
import com.my_housing.rental_backend.core.tenancy.entity.Tenancy;
import com.my_housing.rental_backend.core.tenancy.repo.TenancyRepository;
import com.my_housing.rental_backend.core.tenant.dto.TenantDtos;
import com.my_housing.rental_backend.core.userInfo.entity.User;
import com.my_housing.rental_backend.core.userInfo.repo.UserRepository;
import com.my_housing.rental_backend.enums.ComplaintStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Tenant self-service (/api/me/**) and the owner's notification feed.
 * The tenant's identity always comes from the login (CurrentUser in the controller);
 * a tenant id sent by the browser is never trusted.
 */
@Service
@RequiredArgsConstructor
public class TenantPortalService {

    private static final Pattern PHONE = Pattern.compile("^\\+?\\d{7,15}$");

    private final TenancyRepository tenancyRepository;
    private final PaymentRepository paymentRepository;
    private final PriceChangeRepository priceChangeRepository;
    private final ComplaintRepository complaintRepository;
    private final PaymentService paymentService;
    private final TenantService tenantService;
    private final FileStorageService fileStorageService;
    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;
    private final Clock clock;

    /**
     * CurrentUser loads the user outside this service's transaction, so that instance is detached
     * and mutations would silently not flush. Reload inside the transaction to get a managed entity.
     */
    private User managed(User tenant) {
        return userRepository.findById(tenant.getId()).orElse(tenant);
    }

    // ---------- me ----------

    public TenantDtos.MeResponse me(User user) {
        String role = user.getRoles().stream().findFirst()
                .map(r -> r.getName().name()).orElse("");
        return new TenantDtos.MeResponse(user.getId(), user.getPublicId().toString(), user.getUsername(),
                user.getEmail(), user.getFullName(), role, user.isMustChangePassword());
    }

    @Transactional
    public List<TenantDtos.MyRoomResponse> getMyRooms(User tenant) {
        return tenancyRepository.findByTenantAndEndDateIsNullOrderByStartDateDescIdDesc(tenant).stream()
                .map(t -> {
                    var room = t.getRoom();
                    var flat = room.getFlat();
                    var house = flat.getHouse();
                    return new TenantDtos.MyRoomResponse(t.getId(), room.getId(), room.getName(), flat.getName(),
                            house.getName(), house.getAddress(), room.getDescription(),
                            fileStorageService.toAbsoluteUrls(room.getPhotos()),
                            room.getMonthlyRent(), t.getStartDate(), t.getAdvancePaid());
                })
                .toList();
    }

    public Tenancy ownTenancy(User tenant, Long tenancyId) {
        return tenancyRepository.findByIdAndTenant(tenancyId, tenant)
                .orElseThrow(() -> new NotFoundException("Not found."));
    }

    @Transactional
    public List<PaymentDtos.PaymentResponse> getMyPayments(User tenant, Long tenancyId) {
        return paymentService.paymentsWithEnsuredRows(ownTenancy(tenant, tenancyId));
    }

    /** Price changes from move-in only, newest first. Older prices are never sent to the tenant. */
    @Transactional(readOnly = true)
    public List<RoomDtos.PriceChangeResponse> getMyPriceHistory(User tenant, Long tenancyId) {
        Tenancy tenancy = ownTenancy(tenant, tenancyId);
        List<PriceChange> all = priceChangeRepository.findByRoomOrderByDateAscIdAsc(tenancy.getRoom());
        PriceChange atStart = null;
        for (PriceChange p : all) {
            if (!p.getDate().isAfter(tenancy.getStartDate())) atStart = p;
        }
        List<RoomDtos.PriceChangeResponse> result = new ArrayList<>();
        for (int i = all.size() - 1; i >= 0; i--) {
            PriceChange p = all.get(i);
            if (p.getDate().isAfter(tenancy.getStartDate())) {
                result.add(new RoomDtos.PriceChangeResponse(p.getId(), p.getRoom().getId(), p.getDate(), p.getOldPrice(), p.getNewPrice()));
            }
        }
        if (atStart != null) {
            result.add(new RoomDtos.PriceChangeResponse(null, tenancy.getRoom().getId(), tenancy.getStartDate(), null, atStart.getNewPrice()));
        }
        return result;
    }

    /** Rent unpaid or partly paid, this month and earlier. Overdue first, then oldest month first. */
    @Transactional
    public List<TenantDtos.RentReminderResponse> getMyReminders(User tenant) {
        LocalDate now = LocalDate.now(clock);
        String thisMonth = paymentService.currentMonth();
        List<TenantDtos.RentReminderResponse> reminders = new ArrayList<>();
        for (Tenancy tenancy : tenancyRepository.findByTenantAndEndDateIsNullOrderByStartDateDescIdDesc(tenant)) {
            paymentService.ensureRentRows(tenancy);
            var room = tenancy.getRoom();
            String houseName = room.getFlat().getHouse().getName();
            for (Payment p : paymentRepository.findByTenancyOrderByMonthDesc(tenancy)) {
                if (p.getMonth().compareTo(thisMonth) > 0 || p.getRentAmount() == null) continue;
                long pending = p.getRentAmount() - (p.getRentPaidAmount() == null ? 0L : p.getRentPaidAmount());
                if (pending <= 0) continue;
                LocalDate due = paymentService.dueDate(tenancy, p.getMonth());
                reminders.add(new TenantDtos.RentReminderResponse(p.getId(), tenancy.getId(),
                        now.isAfter(due) ? "overdue" : "due", p.getMonth(), due, pending, room.getName(), houseName));
            }
        }
        reminders.sort(Comparator
                .comparing((TenantDtos.RentReminderResponse r) -> !"overdue".equals(r.level()))
                .thenComparing(TenantDtos.RentReminderResponse::month));
        return reminders;
    }

    // ---------- profile ----------

    public TenantDtos.TenantAccountResponse getMyProfile(User tenant) {
        return tenantService.toAccount(tenant);
    }

    @Transactional
    public TenantDtos.TenantAccountResponse updateMyProfile(User tenant, String fullName, LocalDate dateOfBirth,
                                                            String address, String occupation, String emergencyName,
                                                            String emergencyPhoneRaw, String citizenshipNumber,
                                                            MultipartFile newCitizenshipCard) {
        tenant = managed(tenant);
        String cleanName = fullName == null ? "" : fullName.trim();
        if (cleanName.isBlank()) throw new ConflictException("Enter your full name.");
        if (dateOfBirth != null && dateOfBirth.isAfter(LocalDate.now(clock))) {
            throw new ConflictException("Enter a valid date of birth.");
        }
        String emergencyPhone = TenantService.cleanPhone(emergencyPhoneRaw);
        if (!emergencyPhone.isBlank() && !PHONE.matcher(emergencyPhone).matches()) {
            throw new ConflictException("Enter a valid emergency contact phone number.");
        }
        tenant.setFullName(cleanName);
        tenant.setDateOfBirth(dateOfBirth);
        tenant.setAddress(address == null || address.isBlank() ? null : address.trim());
        tenant.setOccupation(occupation == null || occupation.isBlank() ? null : occupation.trim());
        tenant.setEmergencyName(emergencyName == null || emergencyName.isBlank() ? null : emergencyName.trim());
        tenant.setEmergencyPhone(emergencyPhone.isBlank() ? null : emergencyPhone);
        tenant.setCitizenshipNumber(citizenshipNumber == null || citizenshipNumber.isBlank() ? null : citizenshipNumber.trim());
        String cardUrl = fileStorageService.storeImage(newCitizenshipCard, "citizenship");
        if (cardUrl != null) {
            tenant.setCitizenshipCardUrl(cardUrl);
        }
        return tenantService.toAccount(tenant);
    }

    @Transactional
    public void changePassword(User tenant, String currentPassword, String newPassword) {
        tenant = managed(tenant);
        if (currentPassword == null || !passwordEncoder.matches(currentPassword, tenant.getPassword())) {
            throw new ConflictException("Your current password is incorrect.");
        }
        if (newPassword == null || newPassword.length() < 8) {
            throw new ConflictException("The new password must be at least 8 characters.");
        }
        if (newPassword.equals(currentPassword)) {
            throw new ConflictException("The new password must be different from the current one.");
        }
        tenant.setPassword(passwordEncoder.encode(newPassword));
        tenant.setMustChangePassword(false);
        tenant.setPasswordChangedAt(Instant.now(clock));
    }

    // ---------- owner notifications ----------

    /** New complaints first, then tenants with overdue rent. */
    @Transactional
    public List<TenantDtos.OwnerNotificationResponse> getOwnerNotifications() {
        List<TenantDtos.OwnerNotificationResponse> items = new ArrayList<>();
        complaintRepository.findAllWithDetails().stream()
                .filter(c -> c.getStatus() == ComplaintStatus.PENDING)
                .sorted(Comparator.comparing(c -> c.getCreatedAt(), Comparator.nullsLast(Comparator.reverseOrder())))
                .forEach(c -> items.add(new TenantDtos.OwnerNotificationResponse(
                        "complaint-" + c.getId(), "complaint",
                        "New complaint: " + c.getTitle(),
                        (c.getTenant().getFullName() != null ? c.getTenant().getFullName() : "Name not added yet")
                                + ", " + c.getTenancy().getRoom().getFlat().getName()
                                + ", " + c.getTenancy().getRoom().getName(),
                        "/complaints")));

        LocalDate now = LocalDate.now(clock);
        String thisMonth = paymentService.currentMonth();
        for (Tenancy tenancy : tenancyRepository.findAllActiveWithRoomFlatHouse()) {
            paymentService.ensureRentRows(tenancy);
            long unpaid = 0;
            long months = 0;
            for (Payment p : paymentRepository.findByTenancyOrderByMonthDesc(tenancy)) {
                if (p.getRentAmount() == null || p.getMonth().compareTo(thisMonth) > 0) continue;
                long pending = p.getRentAmount() - (p.getRentPaidAmount() == null ? 0L : p.getRentPaidAmount());
                if (pending <= 0) continue;
                if (now.isAfter(paymentService.dueDate(tenancy, p.getMonth()))) {
                    unpaid += pending;
                    months++;
                }
            }
            if (months == 0) continue;
            var room = tenancy.getRoom();
            var flat = room.getFlat();
            String tenantName = tenancy.getTenant().getFullName() != null
                    ? tenancy.getTenant().getFullName() : "Name not added yet";
            items.add(new TenantDtos.OwnerNotificationResponse(
                    "rent-" + tenancy.getId(), "rent",
                    "Overdue rent: " + tenantName,
                    flat.getName() + ", " + room.getName() + ": Rs. " + String.format("%,d", unpaid)
                            + " unpaid for " + months + (months == 1 ? " month" : " months"),
                    "/houses/" + flat.getHouse().getId() + "/flats/" + flat.getId()));
        }
        return items;
    }
}
