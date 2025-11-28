
package com.phonepe.payment.common.repository;

import com.phonepe.payment.common.entity.StatusRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface StatusRequestRepository extends JpaRepository<StatusRequest, Long> {
}
