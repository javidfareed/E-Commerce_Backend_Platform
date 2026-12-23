package com.scaler.paymentservice.gateway;

import com.scaler.paymentservice.model.Payment;
import org.springframework.http.HttpHeaders;

public interface PaymentGateway {

    String name();

    GatewayLink createLink(Payment payment);

    GatewayState fetchState(Payment payment);

    GatewayEvent parseEvent(String rawBody, HttpHeaders headers);

    GatewayRefund refund(Payment payment, long amount, String refundKey);
}
