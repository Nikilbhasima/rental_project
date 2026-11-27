package com.example.auth_server.security.oidc.interceptor;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
/**
 * @author Anish Shrestha
 * @version 1.0.0
 * @since 10/13/26
 */
@ConfigurationProperties(prefix = "app.security.refresh-cookie")
public record RefreshCookieProperties(
        @DefaultValue("true") boolean secure,
        @DefaultValue("Lax") String sameSite) {}
