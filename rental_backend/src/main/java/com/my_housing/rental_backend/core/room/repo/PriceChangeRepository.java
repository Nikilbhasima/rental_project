package com.my_housing.rental_backend.core.room.repo;

import com.my_housing.rental_backend.core.room.entity.PriceChange;
import com.my_housing.rental_backend.core.room.entity.Room;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PriceChangeRepository extends JpaRepository<PriceChange, Long> {

    List<PriceChange> findByRoomOrderByDateDescIdDesc(Room room);

    List<PriceChange> findByRoomOrderByDateAscIdAsc(Room room);
}
