package com.my_housing.rental_backend.config.exception.custom;

public class CustomRuntimeException extends RuntimeException {
    public CustomRuntimeException(String message) {
        super(message);
    }
}
