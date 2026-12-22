
package com.scaler.paymentservice.webhook;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class RazorpayWebhookVerifier {

    private final byte[] secret;

    public RazorpayWebhookVerifier(
            @Value("${razorpay.webhook-secret}") String secret) {
        this.secret = secret.getBytes(StandardCharsets.UTF_8);
    }

    public boolean matches(String rawBody, String signature) {

        if (secret.length == 0) {
            return false;
        }

        String expected = Hmac.hex(secret, rawBody);

        return MessageDigest.isEqual(
                expected.getBytes(StandardCharsets.UTF_8),
                signature.getBytes(StandardCharsets.UTF_8)
        );
    }
}
