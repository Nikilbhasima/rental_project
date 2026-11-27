package com.example.auth_server.security.oidc.key;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.util.List;

/**
 * @author Anish Shrestha
 * @version 1.0.0
 * @since 2026-04-30
 */
/**
 * JWK configuration.
 * active    -> the ONE key that signs new tokens (private key only; public key is derived from it)
 * published -> extra public keys that are only advertised in the JWKS / used for verification
 *              (the next key before a switch, or the previous key until its tokens expire)
 */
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
