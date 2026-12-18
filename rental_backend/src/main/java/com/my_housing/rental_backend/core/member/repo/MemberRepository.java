package com.my_housing.rental_backend.core.member.repo;

import com.my_housing.rental_backend.core.member.entity.Member;
import com.my_housing.rental_backend.core.userInfo.entity.User;
import com.my_housing.rental_backend.enums.MemberType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MemberRepository extends JpaRepository<Member, Long> {

    List<Member> findByTenantOrderByIdAsc(User tenant);

    Optional<Member> findByIdAndTenant(Long id, User tenant);

    long countByTenant(User tenant);

    boolean existsByTenantAndTypeAndFullNameIgnoreCase(User tenant, MemberType type, String fullName);

    boolean existsByTenantAndTypeAndFullNameIgnoreCaseAndIdNot(User tenant, MemberType type, String fullName, Long id);
}
