package com.example.auth_server.security.oidc.authorization;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
/**
 * @author Anish Shrestha
 * @version 1.0.0
 * @since 10/26/26
 */
final class RefreshTokenHasher {

    private static final String PREFIX = "sha256:";

    private RefreshTokenHasher() {}

    static String hash(String rawToken) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(rawToken.getBytes(StandardCharsets.UTF_8));
            return PREFIX + Base64.getUrlEncoder().withoutPadding().encodeToString(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 is not available", e);
        }
    }

    /** Raw tokens are URL-safe base64 and can never contain ':', so the prefix is unambiguous. */
    static boolean isHashed(String value) {
        return value != null && value.startsWith(PREFIX);
    }
}