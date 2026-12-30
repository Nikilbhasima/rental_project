package com.my_housing.rental_backend.core.payment.repo;

import com.my_housing.rental_backend.core.payment.entity.PaymentLog;
import com.my_housing.rental_backend.core.tenancy.entity.Tenancy;
import com.my_housing.rental_backend.enums.PaymentLogType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PaymentLogRepository extends JpaRepository<PaymentLog, Long> {

    List<PaymentLog> findByTenancyOrderByDateDescIdDesc(Tenancy tenancy);

    long countByTenancyAndType(Tenancy tenancy, PaymentLogType type);
}
