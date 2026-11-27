package com.example.auth_server.security.oidc.authorization;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

import java.time.Duration;
/**
 * @author Anish Shrestha
 * @version 1.0.0
 * @since 10/26/26
 */
@ConfigurationProperties(prefix = "app.security.refresh-token")
public record RefreshTokenProperties(
        @DefaultValue("10s") Duration reuseGracePeriod) {}
