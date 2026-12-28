package com.my_housing.rental_backend.core.house.controller;

import com.my_housing.rental_backend.config.response.MessageParameter;
import com.my_housing.rental_backend.core.flat.dto.FlatDtos;
import com.my_housing.rental_backend.core.house.dto.HouseDtos;
import com.my_housing.rental_backend.core.house.service.HouseService;
import com.my_housing.rental_backend.core.house.service.HouseStructureService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/house")
@RequiredArgsConstructor
public class HouseController {

    private final HouseService houseService;
    private final HouseStructureService houseStructureService;

    @PostMapping
    @MessageParameter(message = "House added successfully")
    HouseDtos.HouseResponse create(@Valid @RequestBody HouseDtos.CreateHouseRequest req) {
        return houseService.create(req.getName(), req.getAddress());
    }

    @GetMapping
    @MessageParameter(message = "Houses fetched successfully")
    List<HouseDtos.HouseSummaryResponse> list() {
        return houseService.list();
    }

    /** Houses each with their flats nested inside — feeds the grouped (optgroup) flat dropdown in AddRoomForm. */
    @GetMapping("/with-flats")
    @MessageParameter(message = "Houses with flats fetched successfully")
    List<HouseDtos.HouseWithFlatsResponse> listWithFlats() {
        return houseService.listWithFlats();
    }

    @GetMapping("/{id}")
    @MessageParameter(message = "House fetched successfully")
    HouseDtos.HouseResponse get(@PathVariable Long id) {
        return houseService.get(id);
    }

    /** This house's flats, each with its rooms nested inside (read via MyBatis). */
    @GetMapping("/{houseId}/flats-with-rooms")
    @MessageParameter(message = "Flats with rooms fetched successfully")
    List<FlatDtos.FlatWithRoomsResponse> listFlatsWithRooms(@PathVariable Long houseId) {
        return houseStructureService.listFlatsWithRooms(houseId);
    }
}
