package com.phonepe.payment.common.repository;

import com.phonepe.payment.common.entity.PaymentServiceConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PaymentServiceConfigRepository extends JpaRepository<PaymentServiceConfig, Long> {
    Optional<PaymentServiceConfig> findByServiceName(String serviceName);
}
