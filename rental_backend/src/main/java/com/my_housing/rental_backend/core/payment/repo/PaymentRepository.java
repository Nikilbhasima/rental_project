package com.my_housing.rental_backend.core.payment.repo;

import com.my_housing.rental_backend.core.payment.entity.Payment;
import com.my_housing.rental_backend.core.tenancy.entity.Tenancy;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {

    List<Payment> findByTenancyOrderByMonthDesc(Tenancy tenancy);

    /** Every monthly row for a room, from all tenants who ever rented it. */
    @org.springframework.data.jpa.repository.Query("""
            select p from Payment p join p.tenancy t
            where t.room.id = :roomId
            order by p.month desc, t.id asc
            """)
    List<Payment> findAllByRoomIdOrderByMonthDesc(@org.springframework.data.repository.query.Param("roomId") Long roomId);

    Optional<Payment> findByTenancyAndMonth(Tenancy tenancy, String month);

    boolean existsByTenancyAndMonth(Tenancy tenancy, String month);

    List<Payment> findByTenancyIn(List<Tenancy> tenancies);

    /** Total advance already applied to this tenancy's rent rows (0 when none). */
    @org.springframework.data.jpa.repository.Query("""
            select coalesce(sum(p.advanceAppliedAmount), 0) from Payment p
            where p.tenancy = :tenancy
            """)
    Long sumAdvanceAppliedByTenancy(@org.springframework.data.repository.query.Param("tenancy") Tenancy tenancy);
}
