package com.example.auth_server.user.repo;

import com.example.auth_server.common.Identifiers;
import com.example.auth_server.user.entity.User;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

/**
 * @author Anish Shrestha
 * @version 1.0.0
 * @since 2026-04-30
 */

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    @EntityGraph(attributePaths = "roles")   // fetch roles in the same query (open-in-view is off)
    Optional<User> findByUsernameOrEmail(String username, String email);

    @EntityGraph(attributePaths = "roles")   // fetch roles in the same query (open-in-view is off)
    Optional<User> findByUsername(String username);

    @EntityGraph(attributePaths = "roles")
    Optional<User> findByEmail(String email);

    boolean existsByUsername(String username);

    @EntityGraph(attributePaths = "roles")
    Optional<User> findByPublicId(UUID publicId);

    boolean existsByEmail(String email);

    /** The only lookup used for authentication: normalizes, then matches username OR email. */
    default Optional<User> findByLogin(String login) {
        String normalized = Identifiers.normalize(login);
        if (normalized == null || normalized.isEmpty()) {
            return Optional.empty();
        }
        return normalized.contains("@") ? findByEmail(normalized) : findByUsername(normalized);
    }

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("""
        update User u set
          u.failedLoginAttempts = case when u.failedLoginAttempts + 1 >= :max
                                       then 0 else u.failedLoginAttempts + 1 end,
          u.lockedUntil         = case when u.failedLoginAttempts + 1 >= :max
                                       then :lockUntil else u.lockedUntil end
        where u.id = :id
          and (u.lockedUntil is null or u.lockedUntil <= :now)
        """)
    int registerFailedLogin(@Param("id") Long id, @Param("max") int max,
                            @Param("lockUntil") Instant lockUntil, @Param("now") Instant now);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("""
        update User u set u.failedLoginAttempts = 0, u.lockedUntil = null
        where u.id = :id and (u.failedLoginAttempts > 0 or u.lockedUntil is not null)
        """)
    int clearLoginFailures(@Param("id") Long id);
}

