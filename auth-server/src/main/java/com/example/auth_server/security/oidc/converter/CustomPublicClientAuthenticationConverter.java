package com.example.auth_server.security.oidc.converter;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;
import org.springframework.security.oauth2.core.endpoint.OAuth2ParameterNames;
import org.springframework.security.oauth2.server.authorization.authentication.OAuth2ClientAuthenticationToken;
import org.springframework.security.oauth2.server.authorization.web.authentication.*;
import org.springframework.security.web.authentication.AuthenticationConverter;
import org.springframework.security.web.authentication.DelegatingAuthenticationConverter;
import org.springframework.util.StringUtils;

import java.util.Arrays;
import java.util.Map;

/**
 * @author Anish Shrestha
 * @version 1.0.0
 * @since 2026-04-30
 */

public class CustomPublicClientAuthenticationConverter implements AuthenticationConverter {

    private static final String REFRESH_CLIENT_AUTH = "refresh_client_auth";
    private final DelegatingAuthenticationConverter delegate;

    public CustomPublicClientAuthenticationConverter() {
        this.delegate = new DelegatingAuthenticationConverter(
                Arrays.asList(
                        new JwtClientAssertionAuthenticationConverter(),
                        new ClientSecretBasicAuthenticationConverter(),
                        new ClientSecretPostAuthenticationConverter(),
                        new PublicClientAuthenticationConverter(),
                        new X509ClientCertificateAuthenticationConverter()
                )
        );
    }

    @Override
    public Authentication convert(HttpServletRequest request) {

        String grantType = request.getParameter(OAuth2ParameterNames.GRANT_TYPE);

        if (AuthorizationGrantType.REFRESH_TOKEN.getValue().equals(grantType)) {
            String clientId = request.getParameter(OAuth2ParameterNames.CLIENT_ID);
            if (!StringUtils.hasText(clientId)) {
                return null;
            }

            Map<String, Object> additionalParameters = Map.of(REFRESH_CLIENT_AUTH, true);

            return new OAuth2ClientAuthenticationToken(
                    clientId,
                    ClientAuthenticationMethod.NONE,
                    null,
                    additionalParameters
            );
        }

        return delegate.convert(request);
    }
}