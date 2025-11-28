
package com.phonepe.payment.common.repository;

import com.phonepe.payment.common.entity.StatusResponse;
import com.phonepe.payment.statistics.dto.StatusCount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface StatusResponseRepository extends JpaRepository<StatusResponse, Long> {

    @Query("SELECT new com.phonepe.payment.statistics.dto.StatusCount(s.paymentState, COUNT(s)) " +
           "FROM StatusResponse s " +
           "WHERE (:serviceType IS NULL OR s.serviceType = :serviceType) " +
           "AND s.createdAt >= :startTime AND s.createdAt <= :endTime " +
           "GROUP BY s.paymentState")
    List<StatusCount> countByStatus(
            @Param("serviceType") String serviceType,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime
    );
}
