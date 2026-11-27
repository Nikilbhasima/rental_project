package com.example.auth_server.security.oidc.key;

import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.jwk.JWK;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.KeyUse;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.proc.SecurityContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.security.GeneralSecurityException;
import java.security.KeyFactory;
import java.security.interfaces.RSAPrivateCrtKey;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.RSAPublicKeySpec;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * @author Anish Shrestha
 * @version 1.0.0
 * @since 2026-04-30
 */

/**
 * Builds the JWK set used by the authorization server.
 *
 * Rules enforced here:
 *  - exactly ONE private key (the active signing key), so the encoder never has to guess
 *  - the public key of the active key is derived from its private key (no mismatched pairs)
 *  - kid = RFC 7638 thumbprint of the public key (stable across restarts and instances)
 *  - published keys are public-only (verify-only), so a leaked config of old keys cannot sign
 *  - fail fast on missing, weak, or duplicate keys
 */
@Slf4j
@Configuration
@RequiredArgsConstructor
@EnableConfigurationProperties(JwkProperties.class)
public class JwkConfig {

    private static final int MIN_KEY_BITS = 2048;
    private final JwkProperties properties;

    @Bean
    JWKSource<SecurityContext> jwkSource() {
        if (properties.active() == null || properties.active().privateKey() == null) {
            throw new IllegalStateException("app.jwk.active.private-key is required");
        }

        RSAKey activeKey = activeKey(properties.active().privateKey());

        List<JWK> keys = new ArrayList<>();
        keys.add(activeKey);

        Set<String> kids = new HashSet<>();
        kids.add(activeKey.getKeyID());

        for (JwkProperties.Published published : properties.published()) {
            if (published == null || published.publicKey() == null) {
                throw new IllegalStateException("app.jwk.published contains an entry without a public-key");
            }
            RSAKey publishedKey = toRsaKey(published.publicKey(), null);
            if (!kids.add(publishedKey.getKeyID())) {
                throw new IllegalStateException("Duplicate key in JWKS, kid=" + publishedKey.getKeyID()
                        + " (published key equals the active key or is listed twice)");
            }
            keys.add(publishedKey);
        }

        log.info("JWKS loaded. Signing kid={}, verify-only kids={}",
                activeKey.getKeyID(),
                keys.stream().skip(1).map(JWK::getKeyID).toList());

        return new ImmutableJWKSet<>(new JWKSet(keys));
    }

    private RSAKey activeKey(RSAPrivateKey privateKey) {
        if (!(privateKey instanceof RSAPrivateCrtKey crtKey)) {
            throw new IllegalStateException(
                    "Active key must be an RSA private key in PKCS#8 PEM format (-----BEGIN PRIVATE KEY-----)");
        }
        try {
            RSAPublicKey publicKey = (RSAPublicKey) KeyFactory.getInstance("RSA")
                    .generatePublic(new RSAPublicKeySpec(crtKey.getModulus(), crtKey.getPublicExponent()));
            return toRsaKey(publicKey, privateKey);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Could not derive the public key from the active private key", e);
        }
    }

    private RSAKey toRsaKey(RSAPublicKey publicKey, RSAPrivateKey privateKey) {
        if (publicKey.getModulus().bitLength() < MIN_KEY_BITS) {
            throw new IllegalStateException("RSA keys must be at least " + MIN_KEY_BITS + " bits");
        }
        try {
            String kid = new RSAKey.Builder(publicKey).build().computeThumbprint().toString();

            RSAKey.Builder builder = new RSAKey.Builder(publicKey)
                    .keyID(kid)
                    .keyUse(KeyUse.SIGNATURE)
                    .algorithm(JWSAlgorithm.RS256);
            if (privateKey != null) {
                builder.privateKey(privateKey);
            }
            return builder.build();
        } catch (JOSEException e) {
            throw new IllegalStateException("Could not compute the key thumbprint", e);
        }
    }
}