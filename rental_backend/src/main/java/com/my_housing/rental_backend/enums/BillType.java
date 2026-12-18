package com.my_housing.rental_backend.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/** Utility bill kinds. Serialized as "electricity" | "water". */
public enum BillType {
    ELECTRICITY,
    WATER;

    @JsonValue
    public String toJson() {
        return name().toLowerCase();
    }

    @JsonCreator
    public static BillType fromJson(String value) {
        return value == null ? null : BillType.valueOf(value.trim().toUpperCase());
    }
}
