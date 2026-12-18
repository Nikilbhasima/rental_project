package com.my_housing.rental_backend.core.tenancy.repo;

import com.my_housing.rental_backend.core.room.entity.Room;
import com.my_housing.rental_backend.core.tenancy.entity.Tenancy;
import com.my_housing.rental_backend.core.userInfo.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TenancyRepository extends JpaRepository<Tenancy, Long> {

    List<Tenancy> findByRoomOrderByStartDateDescIdDesc(Room room);

    List<Tenancy> findByTenantAndEndDateIsNullOrderByStartDateDescIdDesc(User tenant);

    Optional<Tenancy> findByRoomAndEndDateIsNull(Room room);

    Optional<Tenancy> findByIdAndTenant(Long id, User tenant);

    boolean existsByRoomAndEndDateIsNull(Room room);

    /** Every active tenancy (owner notifications). */
    @Query("""
            select t from Tenancy t join fetch t.room r join fetch r.flat f join fetch f.house
            where t.endDate is null
            order by t.id asc
            """)
    List<Tenancy> findAllActiveWithRoomFlatHouse();
}
