package com.my_housing.rental_backend.core.room.repo;

import com.my_housing.rental_backend.core.flat.entity.Flat;
import com.my_housing.rental_backend.core.house.entity.House;
import com.my_housing.rental_backend.core.room.entity.Room;
import com.my_housing.rental_backend.core.userInfo.entity.User;
import com.my_housing.rental_backend.enums.RoomStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RoomRepository extends JpaRepository<Room, Long> {

    List<Room> findByFlatOrderByIdAsc(Flat flat);

    Optional<Room> findByIdAndFlatHouseOwner(Long id, User owner);

    boolean existsByFlatAndNameIgnoreCase(Flat flat, String name);

    long countByFlat(Flat flat);

    long countByFlatAndStatus(Flat flat, RoomStatus status);

    long countByFlatHouse(House house);

    long countByFlatHouseAndStatus(House house, RoomStatus status);

    /** All rooms of one owner, with flat + house fetched, for the overview/prices screens. */
    @Query("""
            select r from Room r join fetch r.flat f join fetch f.house
            where f.house.owner = :owner
            order by f.house.name asc, f.id asc, r.id asc
            """)
    List<Room> findAllByOwnerWithFlatHouse(@Param("owner") User owner);
}
