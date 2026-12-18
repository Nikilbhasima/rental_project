package com.my_housing.rental_backend.core.flat.service;

import com.my_housing.rental_backend.config.exception.custom.ConflictException;
import com.my_housing.rental_backend.config.exception.custom.NotFoundException;
import com.my_housing.rental_backend.core.flat.dto.FlatDtos;
import com.my_housing.rental_backend.core.flat.entity.Flat;
import com.my_housing.rental_backend.core.flat.repo.FlatRepository;
import com.my_housing.rental_backend.core.house.entity.House;
import com.my_housing.rental_backend.core.house.service.HouseService;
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
public class FlatService {

    private final FlatRepository flatRepository;
    private final RoomRepository roomRepository;
    private final HouseService houseService;
    private final CurrentUser currentUser;

    @Transactional
    public FlatDtos.FlatResponse create(Long houseId, String name) {
        User owner = currentUser.require();
        String clean = name == null ? "" : name.trim();
        if (clean.isBlank()) throw new ConflictException("Enter a flat name.");
        House house = houseService.requireVisible(houseId);
        if (flatRepository.existsByHouseAndNameIgnoreCase(house, clean)) {
            throw new ConflictException("This house already has a flat named \"" + clean + "\".");
        }
        Flat saved = flatRepository.save(Flat.builder().house(house).name(clean).build());
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<FlatDtos.FlatSummaryResponse> listByHouse(Long houseId) {
        House house = houseService.requireVisible(houseId);
        return flatRepository.findByHouseOrderByIdAsc(house).stream()
                .map(f -> new FlatDtos.FlatSummaryResponse(f.getId(), house.getId(), f.getName(),
                        roomRepository.countByFlat(f),
                        roomRepository.countByFlatAndStatus(f, RoomStatus.RENTED)))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<FlatDtos.FlatOptionResponse> options() {
        User user = currentUser.require();
        List<Flat> flats = currentUser.isSuperAdmin(user)
                ? flatRepository.findAll()
                : flatRepository.findAllByHouseOwnerWithHouse(user);
        return flats.stream()
                .map(f -> new FlatDtos.FlatOptionResponse(f.getId(), f.getHouse().getId(), f.getName(), f.getHouse().getName()))
                .toList();
    }

    @Transactional(readOnly = true)
    public FlatDtos.FlatResponse get(Long flatId) {
        return toResponse(requireVisible(flatId));
    }

    public Flat requireVisible(Long flatId) {
        User user = currentUser.require();
        if (currentUser.isSuperAdmin(user)) {
            return flatRepository.findById(flatId).orElseThrow(() -> new NotFoundException("Flat not found."));
        }
        return flatRepository.findByIdAndHouseOwner(flatId, user)
                .orElseThrow(() -> new NotFoundException("Flat not found."));
    }

    public static FlatDtos.FlatResponse toResponse(Flat f) {
        return new FlatDtos.FlatResponse(f.getId(), f.getHouse().getId(), f.getName());
    }
}
