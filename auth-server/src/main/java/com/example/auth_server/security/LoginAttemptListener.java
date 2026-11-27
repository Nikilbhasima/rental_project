package com.example.auth_server.security;

import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.authentication.event.AuthenticationFailureBadCredentialsEvent;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.stereotype.Component;
/**
 * @author Anish Shrestha
 * @version 1.0.0
 * @since 10/13/26
 */
/**
 * Feeds form-login results into the lockout counter without replacing Spring's handlers.
 * Only username/password authentications count: the same events also fire for
 * client authentication and bearer tokens, which must not touch user lockout.
 */
@Component
@RequiredArgsConstructor
public class LoginAttemptListener {

    private final AccountSecurityService accountSecurityService;

    @EventListener
    void onSuccess(AuthenticationSuccessEvent event) {
        if (event.getAuthentication() instanceof UsernamePasswordAuthenticationToken auth) {
            accountSecurityService.recordSuccessfulLogin(auth.getName());
        }
    }

    @EventListener
    void onBadCredentials(AuthenticationFailureBadCredentialsEvent event) {
        if (event.getAuthentication() instanceof UsernamePasswordAuthenticationToken auth) {
            accountSecurityService.recordFailedLogin(auth.getName());
        }
    }
}