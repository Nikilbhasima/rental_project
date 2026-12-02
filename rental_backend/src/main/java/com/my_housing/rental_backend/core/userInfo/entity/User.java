package com.my_housing.rental_backend.core.userInfo.entity;

import com.my_housing.rental_backend.common.AuditableEntity;
import com.my_housing.rental_backend.common.Identifiers;
import com.my_housing.rental_backend.core.role.entity.Role;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
public class User extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String username;

    @Column(nullable = false, unique = true, length = 254)
    private String email;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false)
    private boolean enabled = true;           // admin on/off switch

    @Column(nullable = false)
    private boolean emailVerified = false;    // enforced in Step 4

    @Column(nullable = false)
    private int failedLoginAttempts = 0;

    private Instant lockedUntil;              // null = not locked; expires on its own
    private Instant passwordChangedAt;

    @Setter(AccessLevel.NONE)
    @Column(name = "public_id", nullable = false, unique = true, updatable = false)
    private UUID publicId = UUID.randomUUID();

    @ManyToMany
    @JoinTable(name = "user_roles",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "role_id"))
    private Set<Role> roles = new HashSet<>();

    public void setUsername(String username) { this.username = Identifiers.normalize(username); }

    public void setEmail(String email)       { this.email = Identifiers.normalize(email); }

    public void addRole(Role role)           { this.roles.add(role); }

    public boolean isLockedAt(Instant now) {
        return lockedUntil != null && lockedUntil.isAfter(now);
    }
}