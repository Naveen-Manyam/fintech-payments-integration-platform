
package com.phonepe.payment.common.repository;

import com.phonepe.payment.common.entity.RefundResponse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RefundResponseRepository extends JpaRepository<RefundResponse, Long> {
}
