package com.my_housing.rental_backend.core.house.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

public final class HouseDtos {
    private HouseDtos() {}

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CreateHouseRequest {
        @NotBlank(message = "Enter a house name.")
        private String name;

        @NotBlank(message = "Enter the house address.")
        private String address;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class HouseResponse {
        private Long id;
        private String name;
        private String address;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class HouseSummaryResponse {
        private Long id;
        private String name;
        private String address;
        private long flatCount;
        private long roomCount;
        private long rentedRoomCount;
    }
}
