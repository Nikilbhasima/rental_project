package com.example.auth_server.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * @author Anish Shrestha
 * @version 1.0.0
 * @since 10/13/26
 */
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
