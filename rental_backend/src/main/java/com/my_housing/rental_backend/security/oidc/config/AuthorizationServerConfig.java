package com.my_housing.rental_backend.security.oidc.config;

import com.my_housing.rental_backend.security.oidc.converter.CustomPublicClientAuthenticationConverter;
import com.my_housing.rental_backend.security.oidc.converter.RefreshTokenCookieAuthenticationConverter;
import com.my_housing.rental_backend.security.oidc.interceptor.CustomTokenResponseSuccessHandler;
import com.my_housing.rental_backend.security.oidc.logout.LogoutController;
import com.my_housing.rental_backend.security.oidc.provider.CustomPublicClientAuthenticationProvider;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.oauth2.server.authorization.OAuth2AuthorizationServerConfigurer;
import org.springframework.security.oauth2.server.authorization.settings.AuthorizationServerSettings;
import org.springframework.security.oauth2.server.authorization.token.OAuth2TokenGenerator;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import org.springframework.security.web.util.matcher.MediaTypeRequestMatcher;
import org.springframework.security.web.util.matcher.OrRequestMatcher;
import org.springframework.security.web.util.matcher.RequestMatcher;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.time.Duration;
import java.util.List;
import java.util.Set;

/**
 * @author Anish Shrestha
 * @version 1.0.0
 * @since 2026-04-30
 */
@Slf4j
@Configuration
public class AuthorizationServerConfig {

    private static final String WELL_KNOWN_PATH = "/.well-known/**";

    @Bean
    @Order(1)
    public SecurityFilterChain authorizationServerSecurityFilterChain(
            HttpSecurity http,
            OAuth2TokenGenerator<?> tokenGenerator,
            CustomTokenResponseSuccessHandler customTokenResponseSuccessHandler,
            CustomPublicClientAuthenticationProvider customPublicClientAuthenticationProvider,
            AuthorizationServerSettings authorizationServerSettings,
            @Value("${app.cors.allowed-origins:}") List<String> allowedOrigins
    ) {
        CustomPublicClientAuthenticationConverter customPublicClientAuthenticationConverter = new CustomPublicClientAuthenticationConverter();
        RefreshTokenCookieAuthenticationConverter refreshTokenCookieAuthenticationConverter = new RefreshTokenCookieAuthenticationConverter();

        /*
         * Creates the configurer object that knows about all the OAuth2/OIDC endpoints.
         * We need this object before we use it, because we want to reference its getEndpointsMatcher().
         */
        OAuth2AuthorizationServerConfigurer authorizationServerConfigurer = new OAuth2AuthorizationServerConfigurer();

        /*
         * Only requests that explicitly ask for HTML (a browser navigating to /oauth2/authorize) are redirected to the login page.
         * A missing Accept header or "Accept: *" (curl, Postman, fetch, other servers) is treated as an API call
         * and gets a 401 instead of an HTML redirect.
         */
        MediaTypeRequestMatcher htmlRequestMatcher = new MediaTypeRequestMatcher(MediaType.TEXT_HTML);
        htmlRequestMatcher.setIgnoredMediaTypes(Set.of(MediaType.ALL));

        // LOGOUT: our custom SPA logout endpoint (POST only). It is not one of Spring's OAuth2 endpoints,
        // so it has to be added to this chain explicitly.
        RequestMatcher logoutMatcher =
                PathPatternRequestMatcher.withDefaults().matcher(HttpMethod.POST, LogoutController.PATH);

        /*
         * CORS preflight requests (OPTIONS) are NOT matched by the endpoints matcher above: the token endpoint
         * matches POST only, jwks/discovery match GET only. Without this, a browser preflight (for example the
         * one sent before GET /userinfo with an Authorization header) falls through to the login chain, is
         * redirected to /login, and the browser then blocks the real request.
         * Only the endpoints a browser app needs are listed, so any other preflight stays rejected.
         */
        RequestMatcher corsPreflightMatcher = new OrRequestMatcher(
                preflightFor(authorizationServerSettings.getTokenEndpoint()),
                preflightFor(authorizationServerSettings.getOidcUserInfoEndpoint()),
                preflightFor(authorizationServerSettings.getJwkSetEndpoint()),
                preflightFor(WELL_KNOWN_PATH),
                preflightFor(LogoutController.PATH) // LOGOUT
        );

        http
                /*
                 * This chain applies to the OAuth2/OIDC endpoints, our logout endpoint, plus the CORS preflights
                 * for the endpoints above. Everything else falls through to the next chain. The matched URLs include:
                 * /oauth2/authorize, /oauth2/token, /oauth2/jwks, /oauth2/revoke, /oauth2/introspect, /oauth2/device_authorization, /connect/register,
                 * /.well-known/openid-configuration, /userinfo, /oauth2/token/logout, etc. (only the endpoints that are enabled)
                 */
                .securityMatcher(new OrRequestMatcher(
                        authorizationServerConfigurer.getEndpointsMatcher(),
                        corsPreflightMatcher,
                        logoutMatcher)) // LOGOUT
                /*
                 * CORS runs before authentication, so preflight requests are answered without credentials.
                 * Allowed origins are exact values from app.cors.allowed-origins (never a wildcard).
                 */
                .cors(cors -> cors.configurationSource(
                        corsConfigurationSource(allowedOrigins, authorizationServerSettings)))
                /*
                 * LOGOUT: no CSRF token for the logout endpoint. It is protected by the SameSite refresh cookie
                 * and by the CORS origin check (a request from an origin that is not allowed gets 403).
                 * The OAuth2 endpoints are already exempted by the authorization server configurer.
                 */
                .csrf(csrf -> csrf.ignoringRequestMatchers(logoutMatcher))
                /*
                 * Activates the OAuth2 Authorization Server filters on this chain, plus enables OpenID Connect (OIDC) with default settings.
                 * OIDC gives you:
                 * ID tokens (JWTs identifying the user), /userinfo endpoint, openid scope
                 */
                .with(authorizationServerConfigurer,
                        authorizationServer ->
                                authorizationServer
                                        .oidc(Customizer.withDefaults())
                                        .tokenGenerator(tokenGenerator) //token generator for custom token generator as it also gives refresh token
                                        .tokenEndpoint(tokenEndpoint ->
                                                tokenEndpoint
                                                        .accessTokenRequestConverters(converters ->
                                                                converters.add(0, refreshTokenCookieAuthenticationConverter)
                                                        )
                                                        .accessTokenResponseHandler(customTokenResponseSuccessHandler)) //for intercepting the response of flow, removing refresh token from response and setting it in http only cookie
                                        .clientAuthentication(clientAuthentication ->
                                                clientAuthentication
                                                        .authenticationConverter(customPublicClientAuthenticationConverter)
                                                        .authenticationProvider(customPublicClientAuthenticationProvider)
                                        )
                )
                /*
                 * Fail closed: any request that reaches the authorization step must be authenticated.
                 * Endpoints that authenticate in their own filters are unaffected:
                 *  - discovery document and /oauth2/jwks are served publicly by their filters
                 *  - /oauth2/token, /oauth2/revoke, /oauth2/introspect authenticate the CLIENT (client authentication filter)
                 *  - /oauth2/authorize needs the end user logged in (redirected to /login for browsers)
                 *  - /userinfo needs a valid bearer access token (Spring Security 7 registers the bearer-token filter itself when the OIDC UserInfo endpoint is enabled)
                 *  - LOGOUT: /oauth2/token/logout is explicitly public: it identifies the login from the refresh cookie
                 *    and always answers 204, so it reveals nothing to a caller without a valid cookie
                 */
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers(logoutMatcher).permitAll() // LOGOUT
                        .anyRequest().authenticated())
                .oauth2ResourceServer(rs -> rs.jwt(Customizer.withDefaults())) //to decode the token which it gets in bearer for accessing any endpoint like /userinfo
                /*
                 * When an unauthenticated request arrives:
                 * Browser (Accept: text/html) -> redirect to /login
                 * Postman, curl, another server, SPA Fetch -> return 401 Unauthorized
                 */
                .exceptionHandling(exceptions ->
                        exceptions.defaultAuthenticationEntryPointFor(
                                new LoginUrlAuthenticationEntryPoint("/login"),
                                htmlRequestMatcher
                        )
                );

        return http.build();
    }

    private static RequestMatcher preflightFor(String path) {
        return PathPatternRequestMatcher.withDefaults().matcher(HttpMethod.OPTIONS, path);
    }

    /**
     * Least-privilege CORS: each endpoint gets only the methods, headers and credential setting it needs.
     * Kept as a plain method (not a bean) so it applies to this chain only and cannot be picked up
     * accidentally by a later ".cors(withDefaults())" on another chain.
     */
    private CorsConfigurationSource corsConfigurationSource(List<String> configuredOrigins,
                                                            AuthorizationServerSettings settings) {
        List<String> origins = validatedOrigins(configuredOrigins);

        // Token endpoint: the refresh-token cookie travels here, so credentials are allowed (exact origins only).
        CorsConfiguration token = corsConfiguration(origins, List.of("POST"), List.of("Content-Type"), true);
        // UserInfo: bearer token in the Authorization header, no cookies.
        CorsConfiguration userInfo = corsConfiguration(origins, List.of("GET", "POST"),
                List.of("Authorization", "Content-Type"), false);
        // Public metadata (jwks, discovery): plain GET, no custom headers, no cookies.
        CorsConfiguration publicMetadata = corsConfiguration(origins, List.of("GET"), List.of(), false);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration(settings.getTokenEndpoint(), token);
        source.registerCorsConfiguration(settings.getOidcUserInfoEndpoint(), userInfo);
        source.registerCorsConfiguration(settings.getJwkSetEndpoint(), publicMetadata);
        source.registerCorsConfiguration(WELL_KNOWN_PATH, publicMetadata);
        // LOGOUT: the refresh cookie travels here too, so credentials are allowed (exact origins only).
        source.registerCorsConfiguration(LogoutController.PATH, token);

        log.info("CORS allowed origins for the authorization server: {}", origins);
        return source;
    }

    private static CorsConfiguration corsConfiguration(List<String> origins, List<String> methods,
                                                       List<String> headers, boolean allowCredentials) {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(origins); // empty list = no cross-origin access at all
        configuration.setAllowedMethods(methods);
        configuration.setAllowedHeaders(headers);
        configuration.setAllowCredentials(allowCredentials);
        configuration.setMaxAge(Duration.ofHours(1));
        return configuration;
    }

    /** Fail fast on anything that is not an exact origin such as https://app.example.com */
    private static List<String> validatedOrigins(List<String> configured) {
        List<String> origins = configured.stream()
                .map(String::trim)
                .filter(origin -> !origin.isEmpty())
                .toList();

        for (String origin : origins) {
            if (origin.contains("*") || !origin.matches("^https?://[^/\\s]+$")) {
                throw new IllegalStateException("Invalid CORS origin '" + origin + "'. Use an exact origin like "
                        + "https://domain.com (no wildcard, no path, no trailing slash).");
            }
            boolean localhost = origin.startsWith("http://localhost") || origin.startsWith("http://127.0.0.1");
            if (origin.startsWith("http://") && !localhost) {
                log.warn("CORS origin '{}' is not HTTPS. Use HTTPS outside local development.", origin);
            }
        }
        return origins;
    }
}