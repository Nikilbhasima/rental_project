package com.my_housing.rental_backend.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@Configuration
public class SecurityConfig {

    @Bean
    @Order(2)
    SecurityFilterChain applicationSecurityFilterChain(HttpSecurity http) throws Exception {
        http
                .cors(cors -> cors.configurationSource(apiCorsConfigurationSource()))
                // Bearer-token APIs are stateless; CSRF protection stays on for the form-login pages.
                .csrf(csrf -> csrf.ignoringRequestMatchers("/api/**", "/user/**"))
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers("/css/**", "/favicon.ico").permitAll()
                        .requestMatchers(HttpMethod.GET, "/uploads/**").permitAll()
                        .requestMatchers("/login").permitAll()
                        // Tenant self-service
                        .requestMatchers("/api/me/**").hasRole("TENANT")
                        // Owner-managed rental data
                        .requestMatchers("/api/tenants/**").hasAnyRole("OWNER", "SUPER_ADMIN")
                        .requestMatchers("/api/houses/**", "/api/flats/**", "/api/rooms/**", "/api/room/**",
                                "/api/tenancies/**", "/api/payments/**", "/api/owner/**")
                        .hasAnyRole("OWNER", "SUPER_ADMIN")
                        // Complaints: creation (tenant) and status updates (owner) are checked by role too
                        .requestMatchers(HttpMethod.POST, "/api/complaints").hasRole("TENANT")
                        .requestMatchers(HttpMethod.PATCH, "/api/complaints/**").hasAnyRole("OWNER", "SUPER_ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/complaints").authenticated()
                        // Legacy tenant registration, called by an owner
                        .requestMatchers("/user/**").hasAnyRole("OWNER", "SUPER_ADMIN")
                        .anyRequest().authenticated()
                )
                .formLogin(form -> form.loginPage("/login").permitAll())
                // lets Bearer tokens work on your API endpoints; roles come from the token's "roles" claim
                .oauth2ResourceServer(rs -> rs.jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter())));

        return http.build();
    }

    /**
     * Maps the access token to authorities: SCOPE_* from the scope claim (default) plus
     * ROLE_* from the "roles" claim added by TokenClaimsCustomizer (e.g. ["OWNER"]).
     * Without this, hasRole("OWNER") never matches a JWT principal.
     */
    static JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtGrantedAuthoritiesConverter scopes = new JwtGrantedAuthoritiesConverter();
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(jwt -> {
            Collection<GrantedAuthority> authorities = new ArrayList<>(scopes.convert(jwt));
            Object roles = jwt.getClaim("roles");
            if (roles instanceof Collection<?> collection) {
                for (Object role : collection) {
                    authorities.add(new SimpleGrantedAuthority("ROLE_" + role.toString().replaceFirst("^ROLE_", "")));
                }
            }
            return authorities;
        });
        return converter;
    }

    // plain method, NOT a @Bean (same reason as in Chain 1: keeps it scoped to this chain)
    private CorsConfigurationSource apiCorsConfigurationSource() {
        CorsConfiguration c = new CorsConfiguration();
        c.setAllowedOrigins(List.of("http://localhost:3000"));
        c.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        c.setAllowedHeaders(List.of("Authorization", "Content-Type"));
        c.setAllowCredentials(false);
        c.setMaxAge(3600L);
        UrlBasedCorsConfigurationSource s = new UrlBasedCorsConfigurationSource();
        s.registerCorsConfiguration("/**", c);
        return s;
    }
}
