package com.my_housing.rental_backend.security.oidc.key;

import org.springframework.boot.context.properties.ConfigurationProperties;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.util.List;

@ConfigurationProperties(prefix = "app.jwk")
public record JwkProperties(Active active, List<Published> published) {

    public JwkProperties {
        published = published == null ? List.of() : List.copyOf(published);
    }

    public record Active(RSAPrivateKey privateKey) {
    }

    public record Published(RSAPublicKey publicKey) {
    }
}