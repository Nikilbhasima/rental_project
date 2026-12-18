package com.my_housing.rental_backend.core.room.entity;

import com.my_housing.rental_backend.common.AuditableEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

/** One change to a room's monthly price. {@code oldPrice} is null for the first price (room creation). */
@Entity
@Table(name = "price_changes")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PriceChange extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "room_id", nullable = false)
    private Room room;

    @Column(nullable = false)
    private LocalDate date;

    private Long oldPrice;

    @Column(nullable = false)
    private Long newPrice;
}
