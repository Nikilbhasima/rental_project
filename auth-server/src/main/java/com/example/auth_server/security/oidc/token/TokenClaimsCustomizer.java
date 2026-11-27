package com.example.auth_server.security.oidc.token;

import com.example.auth_server.user.entity.User;
import com.example.auth_server.user.repo.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2ErrorCodes;
import org.springframework.security.oauth2.core.oidc.OidcScopes;
import org.springframework.security.oauth2.core.oidc.endpoint.OidcParameterNames;
import org.springframework.security.oauth2.jwt.JwtClaimNames;
import org.springframework.security.oauth2.server.authorization.OAuth2TokenType;
import org.springframework.security.oauth2.server.authorization.token.JwtEncodingContext;
import org.springframework.security.oauth2.server.authorization.token.OAuth2TokenCustomizer;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * @author Anish Shrestha
 * @version 1.0.0
 * @since 10/13/26
 */
/**
 * Access token: aud = resource server, plus client_id and roles.
 * ID token:     preferred_username / email, only for the scopes the user granted.
 * The user is re-read from the database on every issuance (including refresh), so roles
 * are fresh and a disabled or deleted user can no longer obtain tokens.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class TokenClaimsCustomizer implements OAuth2TokenCustomizer<JwtEncodingContext> {

    private final UserRepository userRepository;

    @Value("${custom-oidc.token.audience}")
    private String audience;

    @Override
    public void customize(JwtEncodingContext context) {
        boolean accessToken = OAuth2TokenType.ACCESS_TOKEN.equals(context.getTokenType());
        boolean idToken = OidcParameterNames.ID_TOKEN.equals(context.getTokenType().getValue());
        if (!accessToken && !idToken) {
            return;
        }

        UUID publicId = parse(context.getPrincipal().getName());
        if (publicId == null) {
            return; // not a user principal (for example client_credentials)
        }

        User user = userRepository.findByPublicId(publicId)
                .filter(User::isEnabled)
                .orElseThrow(() -> new OAuth2AuthenticationException(
                        new OAuth2Error(OAuth2ErrorCodes.INVALID_GRANT, "User is no longer active", null)));

        if (accessToken) {
            List<String> roles = new ArrayList<>(user.getRoles().stream()
                    .map(role -> role.getName().name())
                    .sorted()
                    .toList());

            context.getClaims()
                    .claim(JwtClaimNames.AUD, audience)
                    .claim("client_id", context.getRegisteredClient().getClientId())
                    .claim("roles", roles);

        } else {
            // The ID token keeps aud = client id (required by OIDC).
            // /userinfo builds its response from these claims, filtered by scope.
            Set<String> scopes = context.getAuthorizedScopes();
            if (scopes.contains(OidcScopes.PROFILE)) {
                context.getClaims().claim("preferred_username", user.getUsername());
            }
            if (scopes.contains(OidcScopes.EMAIL)) {
                context.getClaims()
                        .claim("email", user.getEmail())
                        .claim("email_verified", user.isEmailVerified());
            }
        }
    }

    private static UUID parse(String value) {
        try {
            return UUID.fromString(value);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
