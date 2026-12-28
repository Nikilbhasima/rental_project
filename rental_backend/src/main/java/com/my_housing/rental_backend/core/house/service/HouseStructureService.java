package com.my_housing.rental_backend.core.house.service;

import com.my_housing.rental_backend.core.file.service.FileStorageService;
import com.my_housing.rental_backend.core.flat.dto.FlatDtos;
import com.my_housing.rental_backend.core.house.mapper.FlatRow;
import com.my_housing.rental_backend.core.house.mapper.HouseStructureMapper;
import com.my_housing.rental_backend.core.house.mapper.RoomPhotoRow;
import com.my_housing.rental_backend.core.house.mapper.RoomRow;
import com.my_housing.rental_backend.core.room.dto.RoomDtos;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * "One house -> its flats -> each flat's rooms" in a single call, read through MyBatis
 * (see HouseStructureMapper). Ownership is checked with the existing JPA-based
 * {@link HouseService#requireVisible} first (404 when the house is missing or not the
 * caller's; SUPER_ADMIN sees any house), then the mapper fetches by houseId only.
 * Flats with no rooms are included with an empty {@code rooms} list.
 */
@Service
@RequiredArgsConstructor
public class HouseStructureService {

    private final HouseStructureMapper houseStructureMapper;
    private final HouseService houseService;
    private final FileStorageService fileStorageService;

    @Transactional(readOnly = true)
    public List<FlatDtos.FlatWithRoomsResponse> listFlatsWithRooms(Long houseId) {
        houseService.requireVisible(houseId);

        List<FlatRow> flats = houseStructureMapper.findFlatsByHouseId(houseId);
        if (flats.isEmpty()) {
            return List.of();
        }
        List<RoomRow> rooms = houseStructureMapper.findRoomsByHouseId(houseId);

        Map<Long, List<String>> photosByRoom = new LinkedHashMap<>();
        if (!rooms.isEmpty()) {
            for (RoomPhotoRow photo : houseStructureMapper.findPhotosByHouseId(houseId)) {
                photosByRoom.computeIfAbsent(photo.getRoomId(), id -> new ArrayList<>())
                        .add(photo.getPhotoUrl());
            }
        }

        Map<Long, List<RoomDtos.RoomResponse>> roomsByFlat = new LinkedHashMap<>();
        for (RoomRow room : rooms) {
            roomsByFlat.computeIfAbsent(room.getFlatId(), id -> new ArrayList<>())
                    .add(toRoomResponse(room, photosByRoom.getOrDefault(room.getId(), List.of())));
        }

        return flats.stream()
                .map(f -> new FlatDtos.FlatWithRoomsResponse(f.getId(), f.getHouseId(), f.getName(),
                        roomsByFlat.getOrDefault(f.getId(), List.of())))
                .toList();
    }

    private RoomDtos.RoomResponse toRoomResponse(RoomRow room, List<String> photoUrls) {
        RoomDtos.RoomTenantResponse tenant = null;
        if (room.getTenantId() != null) {
            tenant = new RoomDtos.RoomTenantResponse(room.getTenantId(),
                    room.getTenantFullName() != null ? room.getTenantFullName() : "Name not added yet",
                    room.getTenantPhone(), room.getTenantEmail(), room.getTenantMoveInDate(),
                    room.getTenantAdvancePaid(),
                    fileStorageService.toAbsoluteUrl(room.getTenantCitizenshipCardUrl()));
        }
        return new RoomDtos.RoomResponse(room.getId(), room.getFlatId(), room.getName(), room.getDescription(),
                room.getMonthlyRent(), room.getStatus(),
                fileStorageService.toAbsoluteUrls(photoUrls), tenant);
    }
}
