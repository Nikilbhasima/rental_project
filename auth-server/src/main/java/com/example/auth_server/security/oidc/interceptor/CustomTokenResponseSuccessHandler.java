package com.example.auth_server.security.oidc.interceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseCookie;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.OAuth2AccessToken;
import org.springframework.security.oauth2.core.OAuth2RefreshToken;
import org.springframework.security.oauth2.server.authorization.authentication.OAuth2AccessTokenAuthenticationToken;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.time.Duration;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * @author Anish Shrestha
 * @version 1.0.0
 * @since 2026-04-30
 * @implNote This is the class used as an interceptor after the user is successfully authenticated and token is returned. The refresh token is set in http only cookie and access token is sent in response body
 */
@Component
@RequiredArgsConstructor
public class CustomTokenResponseSuccessHandler implements AuthenticationSuccessHandler {

    private final ObjectMapper objectMapper;
    private final RefreshCookieProperties cookieProperties;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws IOException {

        OAuth2AccessTokenAuthenticationToken tokenAuthentication = (OAuth2AccessTokenAuthenticationToken) authentication;
        OAuth2AccessToken accessToken = tokenAuthentication.getAccessToken();
        OAuth2RefreshToken refreshToken = tokenAuthentication.getRefreshToken();

        // Put refresh token in HttpOnly cookie
        if (refreshToken != null) {
            ResponseCookie cookie = ResponseCookie
                    .from("refresh_token", refreshToken.getTokenValue())
                    .httpOnly(true)
                    .secure(cookieProperties.secure()) // true in HTTPS production
                    .sameSite(cookieProperties.sameSite())
                    .path("/oauth2/token")
                    .maxAge(Duration.between(Instant.now(), refreshToken.getExpiresAt()))
                    .build();

            response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
        }

        // Access token remains in JSON
        Map<String, Object> body = new LinkedHashMap<>(tokenAuthentication.getAdditionalParameters());
        body.put("scope", String.join(" ", accessToken.getScopes()));
        body.put("access_token", accessToken.getTokenValue());
        body.put("token_type", accessToken.getTokenType().getValue());

        if (accessToken.getExpiresAt() != null) {
            body.put(
                    "expires_in",
                    Duration.between(
                            Instant.now(),
                            accessToken.getExpiresAt()
                    ).getSeconds()
            );
        }

        response.setStatus(HttpStatus.OK.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);

        objectMapper.writeValue(response.getOutputStream(), body);
    }
}
