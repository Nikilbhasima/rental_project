package com.my_housing.rental_backend.core.member.entity;

import com.my_housing.rental_backend.common.AuditableEntity;
import com.my_housing.rental_backend.core.userInfo.entity.User;
import com.my_housing.rental_backend.enums.MemberType;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

/** A person who lives with the tenant. Added and managed by the tenant. */
@Entity
@Table(name = "members")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Member extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tenant_id", nullable = false)
    private User tenant;

    @Column(nullable = false, length = 100)
    private String fullName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private MemberType type;

    @Column(length = 100)
    private String relationship;

    @Column(length = 20)
    private String phone;

    private LocalDate dateOfBirth;

    @Column(length = 100)
    private String occupation;
}
