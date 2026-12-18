package com.my_housing.rental_backend.core.flat.controller;

import com.my_housing.rental_backend.config.response.MessageParameter;
import com.my_housing.rental_backend.core.flat.dto.FlatDtos;
import com.my_housing.rental_backend.core.flat.service.FlatService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/flat")
@RequiredArgsConstructor
public class FlatController {

    private final FlatService flatService;

    @PostMapping("/{houseId}")
    @MessageParameter(message = "Flat added successfully")
    FlatDtos.FlatResponse create(@PathVariable Long houseId,
                                 @Valid @RequestBody FlatDtos.CreateFlatRequest req) {
        return flatService.create(houseId, req.getName());
    }

    @GetMapping("house/{houseId}")
    @MessageParameter(message = "Flats fetched successfully")
    List<FlatDtos.FlatSummaryResponse> listByHouse(@PathVariable Long houseId) {
        return flatService.listByHouse(houseId);
    }

    @GetMapping("/options")
    @MessageParameter(message = "Flat options fetched successfully")
    List<FlatDtos.FlatOptionResponse> options() {
        return flatService.options();
    }

    @GetMapping("/{flatId}")
    @MessageParameter(message = "Flat fetched successfully")
    FlatDtos.FlatResponse get(@PathVariable Long flatId) {
        return flatService.get(flatId);
    }
}
