package com.my_housing.rental_backend.core.tenancy.service;

import com.my_housing.rental_backend.config.exception.custom.ConflictException;
import com.my_housing.rental_backend.config.exception.custom.NotFoundException;
import com.my_housing.rental_backend.core.payment.service.PaymentService;
import com.my_housing.rental_backend.core.room.entity.Room;
import com.my_housing.rental_backend.core.room.repo.RoomRepository;
import com.my_housing.rental_backend.core.room.service.RoomService;
import com.my_housing.rental_backend.core.tenancy.dto.TenancyDtos;
import com.my_housing.rental_backend.core.tenancy.entity.Tenancy;
import com.my_housing.rental_backend.core.tenancy.repo.TenancyRepository;
import com.my_housing.rental_backend.core.tenant.service.TenantService;
import com.my_housing.rental_backend.core.userInfo.entity.User;
import com.my_housing.rental_backend.enums.RoomStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.*;

/**
 * Assigning rooms to tenants and ending stays. Rules ported from the frontend mock:
 * vacant rooms only, all-or-nothing, and a tenant can rent rooms in only one house.
 */
@Service
@RequiredArgsConstructor
public class TenancyService {

    private final TenancyRepository tenancyRepository;
    private final RoomRepository roomRepository;
    private final TenantService tenantService;
    private final RoomService roomService;
    private final PaymentService paymentService;
    private final Clock clock;

    @Transactional
    public TenancyDtos.AssignRoomsResponse assignRooms(Long tenantId, String startDateRaw, List<TenancyDtos.RoomAssignment> items) {
        User tenant = tenantService.requireTenant(tenantId);
        if (!tenant.isEnabled()) {
            throw new ConflictException("Activate this account before assigning rooms.");
        }
        if (items == null || items.isEmpty()) {
            throw new ConflictException("Select at least one room.");
        }
        LocalDate startDate;
        try {
            startDate = LocalDate.parse(startDateRaw == null ? "" : startDateRaw.trim());
        } catch (DateTimeParseException e) {
            throw new ConflictException("Choose a move-in date.");
        }

        Set<Long> seen = new HashSet<>();
        List<Room> targets = new ArrayList<>();
        List<Long> advances = new ArrayList<>();
        for (TenancyDtos.RoomAssignment item : items) {
            if (!seen.add(item.roomId())) {
                throw new ConflictException("A room was selected twice.");
            }
            Room room = roomService.requireVisible(item.roomId());
            if (room.getStatus() == RoomStatus.RENTED) {
                throw new ConflictException(room.getName() + " is already rented. Reload and try again.");
            }
            if (item.advancePaid() == null || item.advancePaid() < 0) {
                throw new ConflictException("Advance for " + room.getName() + " cannot be negative.");
            }
            targets.add(room);
            advances.add(item.advancePaid());
        }

        // A tenant can rent rooms in only one house: the one they already live in, or the one chosen now.
        Set<Long> houseIds = new HashSet<>();
        for (Tenancy t : tenancyRepository.findByTenantAndEndDateIsNullOrderByStartDateDescIdDesc(tenant)) {
            houseIds.add(t.getRoom().getFlat().getHouse().getId());
        }
        for (Room room : targets) {
            houseIds.add(room.getFlat().getHouse().getId());
        }
        if (houseIds.size() > 1) {
            throw new ConflictException("A tenant can rent rooms in only one house. Choose rooms from the same house.");
        }

        for (int i = 0; i < targets.size(); i++) {
            Room room = targets.get(i);
            Tenancy tenancy = tenancyRepository.save(Tenancy.builder()
                    .room(room).tenant(tenant).startDate(startDate).endDate(null)
                    .advancePaid(advances.get(i)).build());
            room.setStatus(RoomStatus.RENTED);
            roomRepository.save(room);
            // Log the advance receipt, then create the monthly payment straight away:
            // rent rows from the move-in month (pro-rated when mid-month) at the room
            // price, with the advance applied oldest-first.
            paymentService.logAdvanceReceived(tenancy, advances.get(i), LocalDate.now(clock));
            paymentService.ensureRentRows(tenancy);
        }
        return new TenancyDtos.AssignRoomsResponse(targets.size());
    }

    @Transactional
    public TenancyDtos.TenancyResponse endTenancy(Long tenancyId, LocalDate endDate) {
        Tenancy tenancy = tenancyRepository.findById(tenancyId)
                .orElseThrow(() -> new NotFoundException("Tenancy not found."));
        if (!tenancy.isActive()) {
            throw new ConflictException("This stay has already ended.");
        }
        tenancy.setEndDate(endDate != null ? endDate : LocalDate.now(clock));
        Room room = tenancy.getRoom();
        if (tenancyRepository.findByRoomAndEndDateIsNull(room).isEmpty()) {
            room.setStatus(RoomStatus.VACANT);
        }
        return toResponse(tenancy);
    }

    @Transactional(readOnly = true)
    public List<TenancyDtos.TenancyResponse> getTenancies(Long roomId) {
        Room room = roomService.requireVisible(roomId);
        return tenancyRepository.findByRoomOrderByStartDateDescIdDesc(room).stream()
                .map(TenancyService::toResponse)
                .toList();
    }

    public static TenancyDtos.TenancyResponse toResponse(Tenancy t) {
        User tenant = t.getTenant();
        return new TenancyDtos.TenancyResponse(t.getId(), t.getRoom().getId(), tenant.getId(),
                tenant.getFullName() != null ? tenant.getFullName() : "Name not added yet",
                tenant.getPhone(), tenant.getEmail(), t.getStartDate(), t.getEndDate());
    }
}
