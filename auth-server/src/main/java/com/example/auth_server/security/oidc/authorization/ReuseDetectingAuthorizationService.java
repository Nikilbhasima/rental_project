package com.example.auth_server.security.oidc.authorization;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.oauth2.core.OAuth2RefreshToken;
import org.springframework.security.oauth2.server.authorization.OAuth2Authorization;
import org.springframework.security.oauth2.server.authorization.OAuth2AuthorizationService;
import org.springframework.security.oauth2.server.authorization.OAuth2TokenType;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
/**
 * @author Anish Shrestha
 * @version 1.0.0
 * @since 10/26/26
 */


/**
 * Wraps the JDBC authorization service to:
 *  1. store refresh tokens hashed (a DB leak does not expose usable tokens)
 *  2. remember every rotated-out token hash
 *  3. when a rotated-out token is presented again after the grace period, delete the whole
 *     authorization (= the token family), so every token from that login stops working
 */
@Slf4j
@RequiredArgsConstructor
public class ReuseDetectingAuthorizationService implements OAuth2AuthorizationService {

    private record Consumed(String authorizationId, Instant consumedAt) {}

    private final OAuth2AuthorizationService delegate;
    private final JdbcTemplate jdbc;
    private final Clock clock;
    private final Duration reuseGracePeriod;

    @Override
    @Transactional
    public void save(OAuth2Authorization authorization) {
        OAuth2Authorization existing = delegate.findById(authorization.getId());
        OAuth2Authorization toStore = withHashedRefreshToken(authorization);

        delegate.save(toStore);

        String oldHash = refreshTokenValue(existing);
        String newHash = refreshTokenValue(toStore);
        if (RefreshTokenHasher.isHashed(oldHash) && !oldHash.equals(newHash)) {
            markConsumed(oldHash, authorization.getId());
        }
    }

    @Override
    @Transactional
    public void remove(OAuth2Authorization authorization) {
        delegate.remove(authorization);
    }

    @Override
    public OAuth2Authorization findById(String id) {
        return delegate.findById(id);
    }

    @Override
    @Transactional
    public OAuth2Authorization findByToken(String token, OAuth2TokenType tokenType) {
        if (tokenType == null || OAuth2TokenType.REFRESH_TOKEN.equals(tokenType)) {
            String hash = RefreshTokenHasher.hash(token);
            OAuth2Authorization hit = delegate.findByToken(hash, OAuth2TokenType.REFRESH_TOKEN);
            if (hit != null) {
                return hit;
            }
            if (tokenType != null) {
                handlePossibleReuse(hash);
                return null;
            }
        }
        return delegate.findByToken(token, tokenType);
    }

    private void handlePossibleReuse(String hash) {
        Consumed consumed = jdbc.query(
                "SELECT authorization_id, consumed_at FROM oauth2_consumed_refresh_token WHERE token_hash = ?",
                (rs, i) -> new Consumed(rs.getString("authorization_id"),
                        rs.getTimestamp("consumed_at").toInstant()),
                hash).stream().findFirst().orElse(null);

        if (consumed == null) {
            return; // unknown token: plain invalid_grant
        }
        if (consumed.consumedAt().plus(reuseGracePeriod).isAfter(clock.instant())) {
            log.info("Rotated refresh token presented within the grace period, authorization={}",
                    consumed.authorizationId());
            return; // concurrent request: reject, but do not revoke
        }

        OAuth2Authorization authorization = delegate.findById(consumed.authorizationId());
        if (authorization != null) {
            delegate.remove(authorization);
            log.warn("Refresh token reuse detected. Revoked authorization={} for principal={}",
                    authorization.getId(), authorization.getPrincipalName());
        }
    }

    private void markConsumed(String tokenHash, String authorizationId) {
        jdbc.update("""
                INSERT INTO oauth2_consumed_refresh_token (token_hash, authorization_id, consumed_at)
                VALUES (?, ?, ?) ON CONFLICT (token_hash) DO NOTHING
                """, tokenHash, authorizationId, Timestamp.from(clock.instant()));
    }

    private static OAuth2Authorization withHashedRefreshToken(OAuth2Authorization authorization) {
        OAuth2Authorization.Token<OAuth2RefreshToken> token = authorization.getRefreshToken();
        if (token == null || RefreshTokenHasher.isHashed(token.getToken().getTokenValue())) {
            return authorization;
        }
        OAuth2RefreshToken raw = token.getToken();
        OAuth2RefreshToken hashed = new OAuth2RefreshToken(
                RefreshTokenHasher.hash(raw.getTokenValue()), raw.getIssuedAt(), raw.getExpiresAt());

        return OAuth2Authorization.from(authorization)
                .token(hashed, metadata -> metadata.putAll(token.getMetadata()))
                .build();
    }

    private static String refreshTokenValue(OAuth2Authorization authorization) {
        if (authorization == null || authorization.getRefreshToken() == null) {
            return null;
        }
        return authorization.getRefreshToken().getToken().getTokenValue();
    }
}