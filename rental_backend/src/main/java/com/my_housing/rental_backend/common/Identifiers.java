package com.my_housing.rental_backend.common;

import java.util.Locale;

public final class Identifiers {
    private Identifiers() {}

    public static String normalize(String value) {
        return value == null ? null : value.trim().toLowerCase(Locale.ROOT);
    }
}