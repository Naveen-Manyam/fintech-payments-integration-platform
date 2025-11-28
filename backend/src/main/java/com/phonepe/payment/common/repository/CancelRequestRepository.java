
package com.phonepe.payment.common.repository;

import com.phonepe.payment.common.entity.CancelRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CancelRequestRepository extends JpaRepository<CancelRequest, Long> {
}
