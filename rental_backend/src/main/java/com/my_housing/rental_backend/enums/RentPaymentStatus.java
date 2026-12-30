package com.my_housing.rental_backend.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/** Serialized as "paid" | "partly_paid" | "unpaid". */
public enum RentPaymentStatus {
    PAID,
    PARTLY_PAID,
    UNPAID;

    @JsonValue
    public String toJson() {
        return name().toLowerCase();
    }

    @JsonCreator
    public static RentPaymentStatus fromJson(String value) {
        return value == null ? null : RentPaymentStatus.valueOf(value.trim().toUpperCase());
    }
}
