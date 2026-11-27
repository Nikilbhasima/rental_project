package com.example.auth_server.user.repo;

import com.example.auth_server.user.entity.Role;
import com.example.auth_server.user.enums.RoleName;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * @author Anish Shrestha
 * @version 1.0.0
 * @since 10/9/26
 */
@Repository
public interface RoleRepository extends JpaRepository<Role, Long> {
    Optional<Role> findByName(RoleName name);
    boolean existsByName(RoleName name);
}
