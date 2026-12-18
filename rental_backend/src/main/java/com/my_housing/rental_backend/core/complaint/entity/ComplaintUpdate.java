package com.my_housing.rental_backend.core.complaint.entity;

import com.my_housing.rental_backend.common.AuditableEntity;
import com.my_housing.rental_backend.enums.ComplaintStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

/** One change made by the owner. The tenant sees these as the complaint's progress. */
@Entity
@Table(name = "complaint_updates")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ComplaintUpdate extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "complaint_id", nullable = false)
    private Complaint complaint;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private ComplaintStatus status;

    @Column(length = 300)
    private String note;

    @Column(nullable = false)
    private Instant date;
}
