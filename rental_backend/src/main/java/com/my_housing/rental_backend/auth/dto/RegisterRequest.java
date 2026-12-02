package com.my_housing.rental_backend.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;


public record RegisterRequest(
        @NotBlank
        @Pattern(regexp = "^[A-Za-z0-9][A-Za-z0-9._-]{2,49}$",
                message = "3-50 characters: letters, digits, '.', '_', '-' (no '@')")
        String username,

        @NotBlank
        @Email
        @Size(max = 254)
        String email
) {}
