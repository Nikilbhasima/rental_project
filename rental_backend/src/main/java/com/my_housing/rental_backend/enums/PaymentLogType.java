package com.my_housing.rental_backend.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/** Serialized as "advance_received" | "advance_applied" | "rent_payment" | "bill_added" | "bill_updated" | "bill_payment" | "bill_paid" | "bill_unpaid". */
public enum PaymentLogType {
    ADVANCE_RECEIVED,
    ADVANCE_APPLIED,
    RENT_PAYMENT,
    BILL_ADDED,
    BILL_UPDATED,
    BILL_PAYMENT,
    BILL_PAID,
    BILL_UNPAID;

    @JsonValue
    public String toJson() {
        return name().toLowerCase();
    }

    @JsonCreator
    public static PaymentLogType fromJson(String value) {
        return value == null ? null : PaymentLogType.valueOf(value.trim().toUpperCase());
    }
}
