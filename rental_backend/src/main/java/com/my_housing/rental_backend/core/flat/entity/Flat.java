package com.my_housing.rental_backend.core.flat.entity;

import com.my_housing.rental_backend.common.AuditableEntity;
import com.my_housing.rental_backend.core.house.entity.House;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "flats", uniqueConstraints = @UniqueConstraint(
        name = "uk_flat_house_name", columnNames = {"house_id", "name"}))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Flat extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "house_id", nullable = false)
    private House house;

    @Column(nullable = false, length = 100)
    private String name;
}
