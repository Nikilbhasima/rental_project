package com.my_housing.rental_backend.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/** Serialized as "pending" | "in_progress" | "completed". */
public enum ComplaintStatus {
    PENDING,
    IN_PROGRESS,
    COMPLETED;

    @JsonValue
    public String toJson() {
        return name().toLowerCase();
    }

    @JsonCreator
    public static ComplaintStatus fromJson(String value) {
        return value == null ? null : ComplaintStatus.valueOf(value.trim().toUpperCase());
    }
}
