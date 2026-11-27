package com.example.auth_server.security.oidc.logout;

import com.example.auth_server.security.oidc.interceptor.RefreshCookieProperties;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.server.authorization.OAuth2Authorization;
import org.springframework.security.oauth2.server.authorization.OAuth2AuthorizationService;
import org.springframework.security.oauth2.server.authorization.OAuth2TokenType;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;

/**
 * @author Anish Shrestha
 * @version 1.0.0
 * @since 10/28/26
 */

/**
 * SPA logout. Lives under /oauth2/token so the path-scoped refresh cookie is sent to it.
 * Always answers 204, whether or not there was anything to revoke, so it reveals nothing.
 */
@Slf4j
@RestController
@RequiredArgsConstructor
public class LogoutController {

    public static final String PATH = "/oauth2/token/logout";

    private final OAuth2AuthorizationService authorizationService;
    private final RefreshCookieProperties cookieProperties;

    @PostMapping(PATH)
    ResponseEntity<Void> logout(HttpServletRequest request,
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

        return ResponseEntity.noContent()
                .header(HttpHeaders.SET_COOKIE, cleared.toString())
                .build();
    }
}