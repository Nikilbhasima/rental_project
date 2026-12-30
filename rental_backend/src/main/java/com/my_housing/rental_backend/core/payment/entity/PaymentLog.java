package com.my_housing.rental_backend.core.payment.entity;

import com.my_housing.rental_backend.common.AuditableEntity;
import com.my_housing.rental_backend.core.tenancy.entity.Tenancy;
import com.my_housing.rental_backend.enums.BillType;
import com.my_housing.rental_backend.enums.PaymentLogType;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

/**
 * One entry in a tenancy's payment log: money received from the tenant and how it
 * was applied. Rent rows ({@link Payment}) only hold running totals, so this is
 * the history the owner views ("how did the tenant pay?") — advance receipts and
 * their per-month applications, each rent payment (including partials), and
 * utility bills added/updated/paid. {@code month} is the rent/bill month the
 * entry belongs to ("yyyy-MM"), null for advance receipts that are not yet
 * allocated to a specific month.
 */
@Entity
@Table(name = "payment_logs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentLog extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tenancy_id", nullable = false)
    private Tenancy tenancy;

    /** Monthly row this entry belongs to, when there is one (null for advance receipts). */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "payment_id")
    private Payment payment;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private PaymentLogType type;

    /** Amount in whole rupees (for BILL_UPDATED: the bill's new amount). */
    @Column(nullable = false)
    private Long amount;

    @Column(length = 7)
    private String month;

    /** Set only for electricity/water bill entries. */
    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private BillType billType;

    /** Date the money was received / the event happened (owner-recorded, may be backdated for advances). */
    @Column(nullable = false)
    private LocalDate date;
}
