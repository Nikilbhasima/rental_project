package com.my_housing.rental_backend.config.exception.custom;

public class GenericUncheckedException extends RuntimeException {
    public GenericUncheckedException(String message) {
        super(message);
    }
}
