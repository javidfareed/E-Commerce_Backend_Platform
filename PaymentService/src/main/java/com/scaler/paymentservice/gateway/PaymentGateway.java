package com.scaler.paymentservice.gateway;

import com.scaler.paymentservice.model.Payment;

public interface PaymentGateway {

    String name();

    GatewayLink createLink(Payment payment);

    GatewayState fetchState(Payment payment);
}
