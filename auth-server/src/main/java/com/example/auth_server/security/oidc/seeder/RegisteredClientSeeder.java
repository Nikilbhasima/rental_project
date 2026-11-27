package com.example.auth_server.security.oidc.seeder;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;
import org.springframework.security.oauth2.core.oidc.OidcScopes;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.settings.ClientSettings;
import org.springframework.security.oauth2.server.authorization.settings.TokenSettings;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.List;
import java.util.UUID;

/**
 * @author Anish Shrestha
 * @version 1.0.0
 * @since 2026-04-30
 */
/**
 * Seeds the first-party React SPA as a PUBLIC client (no secret, PKCE required).
 * Redirect URIs come from config, so nothing environment-specific is hardcoded.
 * If no redirect URIs are configured the client is not seeded.
 * The seeded client is treated as config-as-source-of-truth: it is updated on each start.
 */
@Slf4j
@Component
@Order(3)
@RequiredArgsConstructor
public class RegisteredClientSeeder implements CommandLineRunner {

    private static final String CLIENT_ID = "react-client";

    private final RegisteredClientRepository registeredClientRepository;

    @Value("${app.clients.react.redirect-uris}")
    private List<String> redirectUris;

    @Override
    public void run(String... args) {
        List<String> uris = redirectUris.stream()
                .map(String::trim)
                .filter(uri -> !uri.isEmpty())
                .toList();

        if (uris.isEmpty()) {
            log.warn("app.clients.react.redirect-uris is empty: '{}' was not seeded", CLIENT_ID);
            return;
        }

        // Reuse the existing id so save() updates the row instead of inserting a duplicate.
        RegisteredClient existing = registeredClientRepository.findByClientId(CLIENT_ID);
        String id = existing != null ? existing.getId() : UUID.randomUUID().toString();

        RegisteredClient client = RegisteredClient
                .withId(id)
                .clientId(CLIENT_ID)
                // public client: no client secret
                .clientAuthenticationMethod(ClientAuthenticationMethod.NONE)
                .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
                .authorizationGrantType(AuthorizationGrantType.REFRESH_TOKEN)
                .redirectUris(set -> set.addAll(uris))
                .postLogoutRedirectUris(set -> set.addAll(uris))
                .scope(OidcScopes.OPENID)
                .scope(OidcScopes.PROFILE)
                .scope(OidcScopes.EMAIL)
                .clientSettings(ClientSettings.builder()
                        .requireProofKey(true)
                        .requireAuthorizationConsent(false)
                        .build())
                .tokenSettings(TokenSettings.builder()
                        .accessTokenTimeToLive(Duration.ofMinutes(5))
                        .authorizationCodeTimeToLive(Duration.ofMinutes(5))
                        .refreshTokenTimeToLive(Duration.ofDays(30))
                        .reuseRefreshTokens(false)
                        .build())
                .build();

        registeredClientRepository.save(client);
        log.info("Registered client '{}' {}", CLIENT_ID, existing == null ? "created" : "updated");
    }
}
