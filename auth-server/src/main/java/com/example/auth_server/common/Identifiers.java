package com.example.auth_server.common;

import java.util.Locale;

/**
 * @author Anish Shrestha
 * @version 1.0.0
 * @since 10/9/26
 */
public final class Identifiers {
    private Identifiers() {}

    public static String normalize(String value) {
        return value == null ? null : value.trim().toLowerCase(Locale.ROOT);
    }
}