package com.scaler.paymentservice.gateway;

import com.scaler.paymentservice.model.RefundStatus;

public record GatewayRefund(String id, RefundStatus status) {
}