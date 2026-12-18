package com.my_housing.rental_backend.core.userInfo.entity;

import com.my_housing.rental_backend.common.AuditableEntity;
import com.my_housing.rental_backend.common.Identifiers;
import com.my_housing.rental_backend.core.role.entity.Role;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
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

    @Column(unique = true, length = 20)
    private String phone;

    /** Display name. For tenants this is the "full name" the owner/tenant enters; {@code username} stays the login id. */
    @Column(length = 100)
    private String fullName;

    /** Public URL path of the citizenship card photo (/uploads/...), null until uploaded. */
    @Column(length = 500)
    private String citizenshipCardUrl;

    private LocalDate dateOfBirth;

    @Column(length = 300)
    private String address;

    @Column(length = 100)
    private String occupation;

    @Column(length = 100)
    private String emergencyName;

    @Column(length = 20)
    private String emergencyPhone;

    @Column(length = 50)
    private String citizenshipNumber;

    /** True for owner-created tenant accounts until the tenant changes the generated password. */
    @Builder.Default
    @Column(nullable = false)
    private boolean mustChangePassword = false;

    @Builder.Default
    @Column(nullable = false)
    private boolean enabled = true;

    @Builder.Default
    @Column(nullable = false)
    private boolean emailVerified = false;

    @Builder.Default
    @Column(nullable = false)
    private int failedLoginAttempts = 0;

    private Instant lockedUntil;
    private Instant passwordChangedAt;

    @Builder.Default
    @Setter(AccessLevel.NONE)
    @Column(name = "public_id", nullable = false, unique = true, updatable = false)
    private UUID publicId = UUID.randomUUID();

    @Builder.Default
    @ManyToMany
    @JoinTable(
            name = "user_roles",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "role_id")
    )
    private Set<Role> roles = new HashSet<>();

    public void setUsername(String username) {
        this.username = Identifiers.normalize(username);
    }

    public void setEmail(String email) {
        this.email = Identifiers.normalize(email);
    }

    public void addRole(Role role) {
        this.roles.add(role);
    }

    public boolean isLockedAt(Instant now) {
        return lockedUntil != null && lockedUntil.isAfter(now);
    }
}