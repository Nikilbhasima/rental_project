package com.my_housing.rental_backend.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/** A person who lives with the tenant. Serialized as "family" | "friend". */
public enum MemberType {
    FAMILY,
    FRIEND;

    @JsonValue
    public String toJson() {
        return name().toLowerCase();
    }

    @JsonCreator
    public static MemberType fromJson(String value) {
        return value == null ? null : MemberType.valueOf(value.trim().toUpperCase());
    }
}
