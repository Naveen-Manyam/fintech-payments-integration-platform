package com.phonepe.payment.util;

import org.springframework.data.jpa.repository.JpaRepository;

public interface TrackExceptionRepository extends JpaRepository<ExceptionTrackResponse, Long> {
}
