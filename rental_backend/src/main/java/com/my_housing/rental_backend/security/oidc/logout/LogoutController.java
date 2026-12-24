package com.my_housing.rental_backend.security.oidc.logout;

import com.my_housing.rental_backend.security.oidc.interceptor.RefreshCookieProperties;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.security.oauth2.server.authorization.OAuth2Authorization;
import org.springframework.security.oauth2.server.authorization.OAuth2AuthorizationService;
import org.springframework.security.oauth2.server.authorization.OAuth2TokenType;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;

@Slf4j
@RestController
@RequiredArgsConstructor
public class LogoutController {

    public static final String PATH = "/oauth2/token/logout";

    private final OAuth2AuthorizationService authorizationService;
    private final RefreshCookieProperties cookieProperties;

    @PostMapping(PATH)
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void logout(HttpServletRequest request,
                HttpServletResponse response,
                @CookieValue(name = "refresh_token", required = false) String refreshToken) {

        // 1. Revoke: deleting the authorization invalidates the refresh token, the access token
        //    (/userinfo checks the store) and the whole token family.
        if (refreshToken != null && !refreshToken.isBlank()) {
            OAuth2Authorization authorization =
                    authorizationService.findByToken(refreshToken, OAuth2TokenType.REFRESH_TOKEN);
            if (authorization != null) {
                authorizationService.remove(authorization);
                log.info("Logout: revoked authorization={} principal={}",
                        authorization.getId(), authorization.getPrincipalName());
            }
        }

        // 2. End the auth server's own login session, so /oauth2/authorize asks for a password again.
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }

        // 3. Clear the refresh cookie. Name, Path, Secure and SameSite must match the original.
        ResponseCookie cleared = ResponseCookie.from("refresh_token", "")
                .httpOnly(true)
                .secure(cookieProperties.secure())
                .sameSite(cookieProperties.sameSite())
                .path("/oauth2/token")
                .maxAge(Duration.ZERO)
                .build();

        response.addHeader(HttpHeaders.SET_COOKIE, cleared.toString());
    }
}