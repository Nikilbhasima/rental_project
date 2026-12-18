package com.my_housing.rental_backend.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/** Serialized as "plumbing" | "electrical" | "water" | "cleaning" | "noise" | "other". */
public enum ComplaintCategory {
    PLUMBING,
    ELECTRICAL,
    WATER,
    CLEANING,
    NOISE,
    OTHER;

    @JsonValue
    public String toJson() {
        return name().toLowerCase();
    }

    @JsonCreator
    public static ComplaintCategory fromJson(String value) {
        return value == null ? null : ComplaintCategory.valueOf(value.trim().toUpperCase());
    }
}
