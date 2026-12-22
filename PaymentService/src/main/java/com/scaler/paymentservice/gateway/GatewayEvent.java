package com.scaler.paymentservice.gateway;

public record GatewayEvent(
        String eventId,
        String type,
        String reference) {
}

//- eventId: Uniquely identifies the webhook event to prevent duplicate processing.
//- eventType: Identifies what happened (completed, expired, failed, etc.).
//- gatewayReference: Identifies the related payment link/session in our database so we can find the payment.
