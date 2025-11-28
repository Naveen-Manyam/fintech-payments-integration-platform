
package com.phonepe.payment.common.repository;

import com.phonepe.payment.common.entity.CancelResponse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CancelResponseRepository extends JpaRepository<CancelResponse, Long> {
}
