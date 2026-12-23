package com.scaler.paymentservice.gateway;

import org.springframework.web.client.RestClientResponseException;

public class GatewayException extends RuntimeException {

    public GatewayException(String message) {
        super(message);
    }

    public GatewayException(String message, Throwable cause) {
        super(message, cause);
    }

    public boolean outcomeUnknown() {
        return getCause() != null
                && !(getCause() instanceof RestClientResponseException);
    }
}
