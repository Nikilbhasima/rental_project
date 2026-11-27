package com.example.auth_server.security.oidc.converter;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.endpoint.OAuth2ParameterNames;
import org.springframework.security.oauth2.server.authorization.authentication.OAuth2RefreshTokenAuthenticationToken;
import org.springframework.security.web.authentication.AuthenticationConverter;
import org.springframework.util.StringUtils;

import java.util.Arrays;
import java.util.Collections;

/**
 * @author Anish Shrestha
 * @version 1.0.0
 * @since 2026-04-30
 */

public class RefreshTokenCookieAuthenticationConverter implements AuthenticationConverter {

    @Override
    public Authentication convert(HttpServletRequest request) {

        String grantType = request.getParameter(OAuth2ParameterNames.GRANT_TYPE);
        if (!AuthorizationGrantType.REFRESH_TOKEN.getValue().equals(grantType)) {
            return null;
        }

        String clientId = request.getParameter(OAuth2ParameterNames.CLIENT_ID);
        if (!StringUtils.hasText(clientId)) {
            throw new OAuth2AuthenticationException(new OAuth2Error("invalid_request"), "client_id is required");
        }

        String refreshToken = getRefreshTokenFromCookie(request);
        if (!StringUtils.hasText(refreshToken)) {
            throw new OAuth2AuthenticationException(new OAuth2Error("invalid_request"), "Refresh token cookie is missing");
        }

        Authentication clientPrincipal = SecurityContextHolder.getContext().getAuthentication();

        return new OAuth2RefreshTokenAuthenticationToken(
                refreshToken,
                clientPrincipal,
                Collections.emptySet(),
                Collections.emptyMap()
        );
    }

    private String getRefreshTokenFromCookie(HttpServletRequest request) {

        Cookie[] cookies = request.getCookies();
        if (cookies == null) {
            return null;
        }

        return Arrays.stream(cookies)
                .filter(cookie ->
                        "refresh_token".equals(cookie.getName()))
                .map(Cookie::getValue)
                .findFirst()
                .orElse(null);
    }
}
