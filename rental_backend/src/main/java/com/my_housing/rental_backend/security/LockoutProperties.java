package com.my_housing.rental_backend.security;

import jakarta.validation.constraints.Min;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;

@Validated
@ConfigurationProperties(prefix = "app.security.lockout")
public record LockoutProperties(
        @DefaultValue("5")   @Min(1) int maxAttempts,
        @DefaultValue("15m") Duration duration) {}