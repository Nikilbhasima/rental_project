package com.my_housing.rental_backend.config.exception.custom;

/** A request that conflicts with the current state (duplicate name, room already rented, ...). Mapped to HTTP 409. */
public class ConflictException extends RuntimeException {
    public ConflictException(String message) {
        super(message);
    }
}
