package com.scaler.paymentservice.dto;

import com.scaler.paymentservice.model.Refund;

import java.time.Instant;
import java.util.UUID;

public record RefundDto(
        UUID id,
        UUID paymentId,
        long amount,
        String status,
        String gatewayRefundId,
        String failureReason,
        Instant createdAt
) {

    public static RefundDto from(Refund refund) {
        return new RefundDto(
                refund.getId(),
                refund.getPaymentId(),
                refund.getAmount(),
                refund.getStatus().name(),
                refund.getGatewayRefundId(),
                refund.getFailureReason(),
                refund.getCreatedAt()
        );
    }
}