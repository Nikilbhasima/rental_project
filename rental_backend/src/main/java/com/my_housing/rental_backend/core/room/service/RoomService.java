package com.my_housing.rental_backend.core.room.service;

import com.my_housing.rental_backend.config.exception.custom.ConflictException;
import com.my_housing.rental_backend.config.exception.custom.NotFoundException;
import com.my_housing.rental_backend.core.file.service.FileStorageService;
import com.my_housing.rental_backend.core.flat.entity.Flat;
import com.my_housing.rental_backend.core.flat.service.FlatService;
import com.my_housing.rental_backend.core.payment.entity.Payment;
import com.my_housing.rental_backend.core.payment.repo.PaymentRepository;
import com.my_housing.rental_backend.core.payment.service.PaymentService;
import com.my_housing.rental_backend.core.room.dto.RoomDtos;
import com.my_housing.rental_backend.core.room.entity.PriceChange;
import com.my_housing.rental_backend.core.room.entity.Room;
import com.my_housing.rental_backend.core.room.repo.PriceChangeRepository;
import com.my_housing.rental_backend.core.room.repo.RoomRepository;
import com.my_housing.rental_backend.core.tenancy.entity.Tenancy;
import com.my_housing.rental_backend.core.tenancy.repo.TenancyRepository;
import com.my_housing.rental_backend.core.userInfo.entity.User;
import com.my_housing.rental_backend.enums.RoomStatus;
import com.my_housing.rental_backend.security.CurrentUser;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class RoomService {

    private final RoomRepository roomRepository;
    private final PriceChangeRepository priceChangeRepository;
    private final TenancyRepository tenancyRepository;
    private final PaymentRepository paymentRepository;
    private final FlatService flatService;
    private final FileStorageService fileStorageService;
    private final PaymentService paymentService;
    private final CurrentUser currentUser;
    private final Clock clock;

    @Transactional
    public RoomDtos.RoomResponse create(Long flatId, String name, String description, Long monthlyRent, List<MultipartFile> files) {
        String cleanName = name == null ? "" : name.trim();
        if (cleanName.isBlank()) throw new ConflictException("Enter a room name.");
        PaymentService.assertAmount(monthlyRent);
        Flat flat = flatService.requireVisible(flatId);
        if (roomRepository.existsByFlatAndNameIgnoreCase(flat, cleanName)) {
            throw new ConflictException("This flat already has a room named \"" + cleanName + "\".");
        }
        List<String> photoUrls = new ArrayList<>();
        try {
            if (files != null) {
                for (MultipartFile file : files) {
                    String url = fileStorageService.storeImage(file, "rooms");
                    if (url != null) photoUrls.add(url);
                }
            }
        } catch (RuntimeException e) {
            // Files already written to disk are not undone by the DB rollback — remove them.
            photoUrls.forEach(fileStorageService::deleteStoredFile);
            throw e;
        }
        Room room = roomRepository.save(Room.builder()
                .flat(flat).name(cleanName)
                .description(description == null ? null : description.trim())
                .monthlyRent(monthlyRent)
                .status(RoomStatus.VACANT)
                .photos(photoUrls)
                .build());
        priceChangeRepository.save(PriceChange.builder()
                .room(room).date(LocalDate.now(clock)).oldPrice(null).newPrice(monthlyRent).build());
        return toResponse(room, null);
    }

    @Transactional(readOnly = true)
    public List<RoomDtos.RoomResponse> listByFlat(Long flatId) {
        Flat flat = flatService.requireVisible(flatId);
        return roomRepository.findByFlatOrderByIdAsc(flat).stream()
                .map(r -> toResponse(r, activeTenancy(r)))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<RoomDtos.RoomOverviewResponse> overview() {
        User user = currentUser.require();
        List<Room> rooms = currentUser.isSuperAdmin(user)
                ? roomRepository.findAll()
                : roomRepository.findAllByOwnerWithFlatHouse(user);
        return rooms.stream().map(r -> {
            var base = toResponse(r, activeTenancy(r));
            return new RoomDtos.RoomOverviewResponse(base.id(), base.flatId(), base.name(), base.description(),
                    base.monthlyRent(), base.status(), base.photos(), base.tenant(),
                    r.getFlat().getHouse().getId(), r.getFlat().getHouse().getName(), r.getFlat().getName());
        }).toList();
    }

    @Transactional(readOnly = true)
    public RoomDtos.RoomResponse get(Long roomId) {
        Room room = requireVisible(roomId);
        return toResponse(room, activeTenancy(room));
    }

    public Room requireVisible(Long roomId) {
        User user = currentUser.require();
        if (currentUser.isSuperAdmin(user)) {
            return roomRepository.findById(roomId).orElseThrow(() -> new NotFoundException("Room not found."));
        }
        return roomRepository.findByIdAndFlatHouseOwner(roomId, user)
                .orElseThrow(() -> new NotFoundException("Room not found."));
    }

    public Tenancy activeTenancy(Room room) {
        return tenancyRepository.findByRoomAndEndDateIsNull(room).orElse(null);
    }

    // ---------- price changes (rules ported from the frontend mock) ----------

    /** Sets a room's price and records it. Returns false if the price is unchanged. */
    @Transactional
    public boolean setRoomPrice(Room room, Long amount) {
        PaymentService.assertAmount(amount);
        if (room.getMonthlyRent().equals(amount)) {
            return false;
        }
        Long old = room.getMonthlyRent();
        room.setMonthlyRent(amount);
        priceChangeRepository.save(PriceChange.builder()
                .room(room).date(LocalDate.now(clock)).oldPrice(old).newPrice(amount).build());

        // Current month follows the new price only if nothing has been paid on it yet.
        Tenancy tenancy = activeTenancy(room);
        if (tenancy != null) {
            paymentService.ensureRentRows(tenancy);
            paymentRepository.findByTenancyAndMonth(tenancy, paymentService.currentMonth())
                    .filter(p -> p.getRentAmount() != null)
                    .ifPresent(p -> {
                        if (p.getRentPaidAmount() == null || p.getRentPaidAmount() == 0L) {
                            p.setRentAmount(amount);
                        }
                    });
        }
        return true;
    }

    @Transactional
    public void updatePrice(Long roomId, Long amount) {
        Room room = requireVisible(roomId);
        if (!setRoomPrice(room, amount)) {
            throw new ConflictException("The price is already Rs. " + amount + ".");
        }
    }

    /** All or nothing: if any room is missing, no price changes. */
    @Transactional
    public RoomDtos.BulkPriceResponse updatePrices(List<Long> roomIds, Long amount) {
        PaymentService.assertAmount(amount);
        Set<Long> ids = new LinkedHashSet<>(roomIds == null ? List.of() : roomIds);
        if (ids.isEmpty()) throw new ConflictException("Select at least one room.");
        List<Room> targets = new ArrayList<>();
        for (Long id : ids) {
            targets.add(requireVisible(id));
        }
        long changed = targets.stream().filter(r -> setRoomPrice(r, amount)).count();
        return new RoomDtos.BulkPriceResponse(changed, targets.size() - changed);
    }

    @Transactional(readOnly = true)
    public List<RoomDtos.PriceChangeResponse> priceHistory(Long roomId) {
        Room room = requireVisible(roomId);
        return priceChangeRepository.findByRoomOrderByDateDescIdDesc(room).stream()
                .map(p -> new RoomDtos.PriceChangeResponse(p.getId(), room.getId(), p.getDate(), p.getOldPrice(), p.getNewPrice()))
                .toList();
    }

    // ---------- mapping ----------

    public RoomDtos.RoomResponse toResponse(Room room, Tenancy tenancy) {
        RoomDtos.RoomTenantResponse tenant = null;
        if (tenancy != null) {
            User t = tenancy.getTenant();
            tenant = new RoomDtos.RoomTenantResponse(t.getId(),
                    t.getFullName() != null ? t.getFullName() : "Name not added yet",
                    t.getPhone(), t.getEmail(), tenancy.getStartDate(), tenancy.getAdvancePaid(),
                    fileStorageService.toAbsoluteUrl(t.getCitizenshipCardUrl()));
        }
        return new RoomDtos.RoomResponse(room.getId(), room.getFlat().getId(), room.getName(), room.getDescription(),
                room.getMonthlyRent(), room.getStatus(),
                fileStorageService.toAbsoluteUrls(room.getPhotos()), tenant);
    }
}
