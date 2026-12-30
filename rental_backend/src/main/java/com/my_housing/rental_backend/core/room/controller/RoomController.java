package com.my_housing.rental_backend.core.room.controller;

import com.my_housing.rental_backend.config.response.MessageParameter;
import com.my_housing.rental_backend.core.payment.dto.PaymentDtos;
import com.my_housing.rental_backend.core.payment.service.PaymentService;
import com.my_housing.rental_backend.core.room.dto.RoomDtos;
import com.my_housing.rental_backend.core.room.service.RoomService;
import com.my_housing.rental_backend.core.tenancy.dto.TenancyDtos;
import com.my_housing.rental_backend.core.tenancy.service.TenancyService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/room")
public class RoomController {

    private final RoomService roomService;
    private final TenancyService tenancyService;
    private final PaymentService paymentService;

    /**
     * Multipart room creation. Accepts the oid_frontend field names
     * (flatId, roomName, roomPrice, description, files) and the aliases name/monthlyRent/photos.
     */
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    @MessageParameter(message = "Room added successfully")
    RoomDtos.RoomResponse create(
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
        return roomService.create(flatId,
                roomName != null ? roomName : name,
                description,
                roomPrice != null ? roomPrice : monthlyRent,
                all);
    }

    // NOTE: method paths are relative to the class-level "/api/room" — Spring
    // appends them, so they must NOT repeat "/api/..." (that produced
    // unreachable routes like /api/room/api/rooms).

    @GetMapping("/flat/{flatId}")
    @MessageParameter(message = "Room has been fetched successfully")
    List<RoomDtos.RoomResponse> listByFlat(@PathVariable Long flatId) {
        return roomService.listByFlat(flatId);
    }

    @GetMapping
    @MessageParameter(message = "Rooms fetched successfully")
    List<RoomDtos.RoomOverviewResponse> overview() {
        return roomService.overview();
    }

    @GetMapping("/{roomId}")
    @MessageParameter(message = "Room fetched successfully")
    RoomDtos.RoomResponse get(@PathVariable Long roomId) {
        return roomService.get(roomId);
    }

    @PutMapping("/{roomId}/price")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void updatePrice(@PathVariable Long roomId, @Valid @RequestBody RoomDtos.UpdatePriceRequest req) {
        roomService.updatePrice(roomId, req.amount());
    }

    @PostMapping("/prices")
    @MessageParameter(message = "Room prices updated successfully")
    RoomDtos.BulkPriceResponse updatePrices(@Valid @RequestBody RoomDtos.BulkPriceRequest req) {
        return roomService.updatePrices(req.roomIds(), req.amount());
    }

    @GetMapping("/{roomId}/price-history")
    @MessageParameter(message = "Room price history fetched successfully")
    List<RoomDtos.PriceChangeResponse> priceHistory(@PathVariable Long roomId) {
        return roomService.priceHistory(roomId);
    }

    @GetMapping("/{roomId}/tenancies")
    @MessageParameter(message = "Room tenancies fetched successfully")
    List<TenancyDtos.TenancyResponse> tenancies(@PathVariable Long roomId) {
        return tenancyService.getTenancies(roomId);
    }

    @GetMapping("/{roomId}/payment-history")
    @MessageParameter(message = "Room payment history fetched successfully")
    List<PaymentDtos.RoomPaymentRowResponse> paymentHistory(@PathVariable Long roomId) {
        return paymentService.getRoomPaymentHistory(roomService.requireVisible(roomId));
    }

    /** Owner "Current Payment" tab for the room's current tenant. 404 when the room is vacant. */
    @GetMapping("/{roomId}/current-payment-summary")
    @MessageParameter(message = "Current payment summary fetched successfully")
    PaymentDtos.PaymentSummaryResponse currentPaymentSummary(@PathVariable Long roomId) {
        return paymentService.getCurrentPaymentSummary(roomService.requireVisible(roomId));
    }
}
