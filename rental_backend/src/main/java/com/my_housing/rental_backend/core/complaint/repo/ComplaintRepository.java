package com.my_housing.rental_backend.core.complaint.repo;

import com.my_housing.rental_backend.core.complaint.entity.Complaint;
import com.my_housing.rental_backend.core.userInfo.entity.User;
import com.my_housing.rental_backend.enums.ComplaintStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ComplaintRepository extends JpaRepository<Complaint, Long> {

    @Query("""
            select distinct c from Complaint c
            join fetch c.tenancy t join fetch t.room r join fetch r.flat f join fetch f.house join fetch c.tenant
            left join fetch c.updates
            """)
    List<Complaint> findAllWithDetails();

    @Query("""
            select distinct c from Complaint c
            join fetch c.tenancy t join fetch t.room r join fetch r.flat f join fetch f.house join fetch c.tenant
            left join fetch c.updates
            where c.tenant = :tenant
            order by c.createdAt desc
            """)
    List<Complaint> findByTenantWithDetails(@Param("tenant") User tenant);

    @Query("""
            select distinct c from Complaint c
            join fetch c.tenancy t join fetch t.room r join fetch r.flat f join fetch f.house join fetch c.tenant
            left join fetch c.updates
            where c.id = :id
            """)
    Optional<Complaint> findByIdWithDetails(@Param("id") Long id);

    long countByStatus(ComplaintStatus status);
}
