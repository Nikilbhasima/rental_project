package com.my_housing.rental_backend.core.house.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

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

    /** One flat inside {@link HouseWithFlatsResponse}. Field names match the AddRoomForm mock. */
    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FlatRefResponse {
        private Long id;
        private String flatName;
    }

    /**
     * House with its flats nested inside, for grouped dropdowns
     * (e.g. the optgroup select in AddRoomForm). Houses without flats are omitted.
     */
    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class HouseWithFlatsResponse {
        private Long id;
        private String houseName;
        private List<FlatRefResponse> flats;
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
