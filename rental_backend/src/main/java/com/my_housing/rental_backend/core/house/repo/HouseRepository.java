package com.my_housing.rental_backend.core.house.repo;

import com.my_housing.rental_backend.core.house.entity.House;
import com.my_housing.rental_backend.core.userInfo.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface HouseRepository extends JpaRepository<House, Long> {

    List<House> findByOwnerOrderByIdAsc(User owner);

    Optional<House> findByIdAndOwner(Long id, User owner);

    boolean existsByOwnerAndNameIgnoreCase(User owner, String name);
}
