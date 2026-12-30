package com.my_housing.rental_backend.core.payment.entity;

import com.my_housing.rental_backend.common.AuditableEntity;
import com.my_housing.rental_backend.core.tenancy.entity.Tenancy;
import jakarta.persistence.*;
import lombok.*;

/**
 * One month of one tenancy. Rent is separate from utility bills because it can be paid in parts.
 * A field is null when that charge has not been set for the month yet.
 * {@code month} is "yyyy-MM", e.g. "2026-11".
 */
@Entity
@Table(name = "payments", uniqueConstraints = @UniqueConstraint(
        name = "uk_payment_tenancy_month", columnNames = {"tenancy_id", "month"}))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Payment extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tenancy_id", nullable = false)
    private Tenancy tenancy;

    @Column(nullable = false, length = 7)
    private String month;

    /** Rent due this month (whole rupees); null = no rent row yet. */
    private Long rentAmount;

    @Builder.Default
    private Long rentPaidAmount = 0L;

    /** Electricity bill set by the owner; null = not added yet. */
    private Long electricityAmount;

    @Builder.Default
    private boolean electricityPaid = false;

    /** Water bill set by the owner; null = not added yet. */
    private Long waterAmount;

    @Builder.Default
    private boolean waterPaid = false;

    /**
     * Part of {@link #rentPaidAmount} that came from automatically applying the tenancy's
     * advance (oldest month first) when this row was created — the rest was recorded
     * manually via rent payments. Lets later months consume only the leftover advance.
     */
    @Builder.Default
    private Long advanceAppliedAmount = 0L;
}
