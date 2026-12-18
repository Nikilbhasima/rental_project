package com.my_housing.rental_backend.core.tenancy.entity;

import com.my_housing.rental_backend.common.AuditableEntity;
import com.my_housing.rental_backend.core.room.entity.Room;
import com.my_housing.rental_backend.core.userInfo.entity.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

/**
 * One person's stay in one room. {@code endDate} is null while they still live there.
 * A tenant can have many tenancies, but (enforced in TenancyService) only in one house at a time.
 */
@Entity
@Table(name = "tenancies")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Tenancy extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "room_id", nullable = false)
    private Room room;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tenant_id", nullable = false)
    private User tenant;

    @Column(nullable = false)
    private LocalDate startDate;

    private LocalDate endDate;

    /** Advance paid for this room when the tenant moved in (whole rupees). */
    @Column(nullable = false)
    private Long advancePaid;

    public boolean isActive() {
        return endDate == null;
    }
}
