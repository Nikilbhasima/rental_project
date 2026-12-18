package com.my_housing.rental_backend.core.house.entity;

import com.my_housing.rental_backend.common.AuditableEntity;
import com.my_housing.rental_backend.core.userInfo.entity.User;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "houses", uniqueConstraints = @UniqueConstraint(
        name = "uk_house_owner_name", columnNames = {"owner_id", "name"}))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class House extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(nullable = false, length = 300)
    private String address;

    /** The owner who created this house. Owner queries are always scoped to this user. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id", nullable = false)
    private User owner;
}
