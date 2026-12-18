package com.my_housing.rental_backend.core.room.controller;

import com.my_housing.rental_backend.core.payment.dto.PaymentDtos;
import com.my_housing.rental_backend.core.payment.service.PaymentService;
import com.my_housing.rental_backend.core.room.dto.RoomDtos;
import com.my_housing.rental_backend.core.room.service.RoomService;
import com.my_housing.rental_backend.core.tenancy.dto.TenancyDtos;
import com.my_housing.rental_backend.core.tenancy.service.TenancyService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequiredArgsConstructor
public class RoomController {

    private final RoomService roomService;
    private final TenancyService tenancyService;
    private final PaymentService paymentService;

    /**
     * Multipart room creation. Accepts the oid_frontend field names
     * (flatId, roomName, roomPrice, description, files) and the aliases name/monthlyRent/photos.
     */
    @PostMapping(value = "/api/rooms", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    ResponseEntity<RoomDtos.RoomResponse> create(
            @RequestParam Long flatId,
            @RequestParam(value = "roomName", required = false) String roomName,
            @RequestParam(value = "name", required = false) String name,
            @RequestParam(value = "roomPrice", required = false) Long roomPrice,
            @RequestParam(value = "monthlyRent", required = false) Long monthlyRent,
            @RequestParam(value = "description", required = false) String description,
            @RequestParam(value = "files", required = false) List<MultipartFile> files,
            @RequestParam(value = "photos", required = false) List<MultipartFile> photos) {
        List<MultipartFile> all = new ArrayList<>();
        if (files != null) all.addAll(files);
        if (photos != null) all.addAll(photos);
        var created = roomService.create(flatId,
                roomName != null ? roomName : name,
                description,
                roomPrice != null ? roomPrice : monthlyRent,
                all);
        return ResponseEntity.created(URI.create("/api/rooms/" + created.id())).body(created);
    }

    @GetMapping("/api/flats/{flatId}/rooms")
    List<RoomDtos.RoomResponse> listByFlat(@PathVariable Long flatId) {
        return roomService.listByFlat(flatId);
    }

    @GetMapping("/api/rooms")
    List<RoomDtos.RoomOverviewResponse> overview() {
        return roomService.overview();
    }

    @GetMapping("/api/rooms/{roomId}")
    RoomDtos.RoomResponse get(@PathVariable Long roomId) {
        return roomService.get(roomId);
    }

    @PutMapping("/api/rooms/{roomId}/price")
    ResponseEntity<Void> updatePrice(@PathVariable Long roomId, @Valid @RequestBody RoomDtos.UpdatePriceRequest req) {
        roomService.updatePrice(roomId, req.amount());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/api/rooms/prices")
    RoomDtos.BulkPriceResponse updatePrices(@Valid @RequestBody RoomDtos.BulkPriceRequest req) {
        return roomService.updatePrices(req.roomIds(), req.amount());
    }

    @GetMapping("/api/rooms/{roomId}/price-history")
    List<RoomDtos.PriceChangeResponse> priceHistory(@PathVariable Long roomId) {
        return roomService.priceHistory(roomId);
    }

    @GetMapping("/api/rooms/{roomId}/tenancies")
    List<TenancyDtos.TenancyResponse> tenancies(@PathVariable Long roomId) {
        return tenancyService.getTenancies(roomId);
    }

    @GetMapping("/api/rooms/{roomId}/payment-history")
    List<PaymentDtos.RoomPaymentRowResponse> paymentHistory(@PathVariable Long roomId) {
        return paymentService.getRoomPaymentHistory(roomService.requireVisible(roomId));
    }
}
