package com.my_housing.rental_backend.core.role.repo;

import com.my_housing.rental_backend.core.role.entity.Role;
import com.my_housing.rental_backend.enums.RoleName;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RoleRepository extends JpaRepository<Role, Long> {

    Optional<Role> findByName(RoleName name);

    boolean existsByName(RoleName name);

}
