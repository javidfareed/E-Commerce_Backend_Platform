package com.scaler.paymentservice.repository;


import com.scaler.paymentservice.model.Payment;
import com.scaler.paymentservice.model.PaymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PaymentRepository extends JpaRepository<Payment, UUID> {

    Optional<Payment> findByUserIdAndIdempotencyKey(String userId, String idempotencyKey);

    Optional<Payment> findByIdAndUserId(UUID id, String userId);

    // The payments that wait too long for news. The job asks the gateway about these.
    List<Payment> findByStatusAndCreatedAtBefore(PaymentStatus status, Instant cutoff);

    Optional<Payment> findByGatewayAndGatewayReference(String gateway, String gatewayReference);
}