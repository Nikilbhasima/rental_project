package com.my_housing.rental_backend.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/** Serialized exactly as the frontend expects: "vacant" | "rented". */
public enum RoomStatus {
    VACANT,
    RENTED;

    @JsonValue
    public String toJson() {
        return name().toLowerCase();
    }

    @JsonCreator
    public static RoomStatus fromJson(String value) {
        return value == null ? null : RoomStatus.valueOf(value.trim().toUpperCase());
    }
}
