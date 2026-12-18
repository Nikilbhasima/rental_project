package com.my_housing.rental_backend.core.house.service;

import com.my_housing.rental_backend.config.exception.custom.ConflictException;
import com.my_housing.rental_backend.config.exception.custom.NotFoundException;
import com.my_housing.rental_backend.core.flat.repo.FlatRepository;
import com.my_housing.rental_backend.core.house.dto.HouseDtos;
import com.my_housing.rental_backend.core.house.entity.House;
import com.my_housing.rental_backend.core.house.repo.HouseRepository;
import com.my_housing.rental_backend.core.room.repo.RoomRepository;
import com.my_housing.rental_backend.core.userInfo.entity.User;
import com.my_housing.rental_backend.enums.RoomStatus;
import com.my_housing.rental_backend.security.CurrentUser;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class HouseService {

    private final HouseRepository houseRepository;
    private final FlatRepository flatRepository;
    private final RoomRepository roomRepository;
    private final CurrentUser currentUser;

    @Transactional
    public HouseDtos.HouseResponse create(String name, String address) {
        User owner = currentUser.require();
        String cleanName = name == null ? "" : name.trim();
        String cleanAddress = address == null ? "" : address.trim();
        if (cleanName.isBlank()) throw new ConflictException("Enter a house name.");
        if (cleanAddress.isBlank()) throw new ConflictException("Enter the house address.");
        if (houseRepository.existsByOwnerAndNameIgnoreCase(owner, cleanName)) {
            throw new ConflictException("You already have a house named \"" + cleanName + "\".");
        }
        House saved = houseRepository.save(House.builder().name(cleanName).address(cleanAddress).owner(owner).build());
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<HouseDtos.HouseSummaryResponse> list() {
        User user = currentUser.require();
        List<House> houses = currentUser.isSuperAdmin(user)
                ? houseRepository.findAll().stream().sorted(java.util.Comparator.comparing(House::getId)).toList()
                : houseRepository.findByOwnerOrderByIdAsc(user);
        return houses.stream().map(this::toSummary).toList();
    }

    @Transactional(readOnly = true)
    public HouseDtos.HouseResponse get(Long id) {
        return toResponse(requireVisible(id));
    }

    public House requireVisible(Long id) {
        User user = currentUser.require();
        if (currentUser.isSuperAdmin(user)) {
            return houseRepository.findById(id).orElseThrow(() -> new NotFoundException("House not found."));
        }
        return houseRepository.findByIdAndOwner(id, user)
                .orElseThrow(() -> new NotFoundException("House not found."));
    }

    public static HouseDtos.HouseResponse toResponse(House h) {
        return new HouseDtos.HouseResponse(h.getId(), h.getName(), h.getAddress());
    }

    private HouseDtos.HouseSummaryResponse toSummary(House h) {
        long flatCount = flatRepository.countByHouse(h);
        long roomCount = roomRepository.countByFlatHouse(h);
        long rentedCount = roomRepository.countByFlatHouseAndStatus(h, RoomStatus.RENTED);
        return new HouseDtos.HouseSummaryResponse(h.getId(), h.getName(), h.getAddress(), flatCount, roomCount, rentedCount);
    }
}
