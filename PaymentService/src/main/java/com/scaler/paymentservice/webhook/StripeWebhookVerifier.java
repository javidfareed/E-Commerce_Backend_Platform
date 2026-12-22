
package com.scaler.paymentservice.webhook;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class StripeWebhookVerifier {

    private record Header(long timestamp, List<String> signatures) {}

    private final byte[] secret;
    private final long toleranceSeconds;

    public StripeWebhookVerifier(
            @Value("${stripe.webhook-secret}") String secret,
            @Value("${stripe.webhook-tolerance-seconds}") long toleranceSeconds) {

        this.secret = secret.getBytes(StandardCharsets.UTF_8);
        this.toleranceSeconds = toleranceSeconds;
    }

    private static Header parse(String header) {

        if (header == null) {
            return null;
        }

        Long timestamp = null;
        List<String> signatures = new ArrayList<>();

        for (String part : header.split(",")) {
            String[] pair = part.trim().split("=", 2);

            if (pair.length != 2) {
                continue;
            }

            if (pair[0].equals("t")) {
                try {
                    timestamp = Long.parseLong(pair[1]);
                } catch (NumberFormatException e) {
                    return null;
                }
            } else if (pair[0].equals("v1")) {
                signatures.add(pair[1]);
            }
        }

        return timestamp == null || signatures.isEmpty()
                ? null
                : new Header(timestamp, signatures);
    }

    public boolean matches(String rawBody, String header, Instant now) {

        Header h = secret.length == 0 ? null : parse(header);

        if (h == null) {
            return false;
        }

        if (Math.abs(now.getEpochSecond() - h.timestamp()) > toleranceSeconds) {
            return false;
        }

        byte[] expected = Hmac.hex(
                secret,
                h.timestamp() + "." + rawBody
        ).getBytes(StandardCharsets.UTF_8);

        return h.signatures().stream().anyMatch( //useful during secret rotation
                s -> MessageDigest.isEqual(
                        expected,
                        s.getBytes(StandardCharsets.UTF_8)
                )
        );
    }
}
