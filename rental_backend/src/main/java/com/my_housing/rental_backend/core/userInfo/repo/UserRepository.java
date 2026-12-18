package com.my_housing.rental_backend.core.userInfo.repo;

import com.my_housing.rental_backend.common.Identifiers;
import com.my_housing.rental_backend.core.userInfo.entity.User;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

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

    boolean existsByPhone(String phone);

    @EntityGraph(attributePaths = "roles")
    @Query("select u from User u join u.roles r where r.name = :roleName order by u.id asc")
    java.util.List<User> findByRoleName(@Param("roleName") com.my_housing.rental_backend.enums.RoleName roleName);

    @EntityGraph(attributePaths = "roles")
    Optional<User> findByPhone(String phone);

    /** The only lookup used for authentication: normalizes, then matches email, username, or phone. */
    default Optional<User> findByLogin(String login) {
        String normalized = Identifiers.normalize(login);
        if (normalized == null || normalized.isEmpty()) {
            return Optional.empty();
        }
        if (normalized.contains("@")) {
            return findByEmail(normalized);
        }
        // Tenants created by the owner log in with their phone number.
        String phone = normalized.replace(" ", "").replace("-", "");
        Optional<User> byPhone = findByPhone(phone);
        return byPhone.isPresent() ? byPhone : findByUsername(normalized);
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

