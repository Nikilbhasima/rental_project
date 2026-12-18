package com.my_housing.rental_backend.core.flat.repo;

import com.my_housing.rental_backend.core.flat.entity.Flat;
import com.my_housing.rental_backend.core.house.entity.House;
import com.my_housing.rental_backend.core.userInfo.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FlatRepository extends JpaRepository<Flat, Long> {

    List<Flat> findByHouseOrderByIdAsc(House house);

    Optional<Flat> findByIdAndHouseOwner(Long id, User owner);

    boolean existsByHouseAndNameIgnoreCase(House house, String name);

    long countByHouse(House house);

    /** Every flat of one owner, with its house, for dropdowns. */
    @Query("""
            select f from Flat f join fetch f.house
            where f.house.owner = :owner
            order by f.house.name asc, f.id asc
            """)
    List<Flat> findAllByHouseOwnerWithHouse(@Param("owner") User owner);

    @Query("select f from Flat f join fetch f.house where f.house.owner = :owner")
    List<Flat> findAllByHouseOwner(@Param("owner") User owner);
}
