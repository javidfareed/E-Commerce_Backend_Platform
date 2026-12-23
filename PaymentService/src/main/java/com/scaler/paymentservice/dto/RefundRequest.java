package com.scaler.paymentservice.dto;

import jakarta.validation.constraints.Min;

public record RefundRequest(@Min(1) long amount) {
}