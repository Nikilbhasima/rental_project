package com.my_housing.rental_backend.security.oidc.interceptor;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

@ConfigurationProperties(prefix = "app.security.refresh-cookie")
public record RefreshCookieProperties(
        @DefaultValue("true") boolean secure,
        @DefaultValue("Lax") String sameSite) {}