package com.my_housing.rental_backend.core.flat.dto;

import com.my_housing.rental_backend.core.room.dto.RoomDtos;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

public final class FlatDtos {
    private FlatDtos() {}

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CreateFlatRequest {
        @NotBlank(message = "Enter a flat name.")
        private String name;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FlatResponse {
        private Long id;
        private Long houseId;
        private String name;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FlatSummaryResponse {
        private Long id;
        private Long houseId;
        private String name;
        private long roomCount;
        private long rentedRoomCount;
    }

    /** Flat with its rooms nested inside — same room shape as GET /api/room/flat/{flatId}. */
    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FlatWithRoomsResponse {
        private Long id;
        private Long houseId;
        private String name;
        private List<RoomDtos.RoomResponse> rooms;
    }

    /** Flat for dropdowns (e.g. the Add Room form), with its house name beside it. */
    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FlatOptionResponse {
        private Long id;
        private Long houseId;
        private String name;
        private String houseName;
    }
}
