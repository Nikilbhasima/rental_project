package com.my_housing.rental_backend.config.exception.custom;

public class EnumNotFoundException extends RuntimeException {
    public EnumNotFoundException(String message) {
        super(message);
    }
}
