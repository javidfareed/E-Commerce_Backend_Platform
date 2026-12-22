package com.scaler.paymentservice.controller;

import com.scaler.paymentservice.gateway.GatewayEvent;
import com.scaler.paymentservice.gateway.GatewayRegistry;
import com.scaler.paymentservice.gateway.InvalidWebhookException;
import com.scaler.paymentservice.gateway.PaymentGateway;
import com.scaler.paymentservice.service.PaymentService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/webhooks")
public class WebhookController {

    private final GatewayRegistry gateways;
    private final PaymentService paymentService;

    public WebhookController(GatewayRegistry gateways, PaymentService paymentService) {
        this.gateways = gateways;
        this.paymentService = paymentService;
    }

    @PostMapping("/{gateway}")
    public ResponseEntity<String> receive(
            @PathVariable String gateway,
            @RequestBody String rawBody,
            @RequestHeader HttpHeaders headers) {

        try {
            PaymentGateway paymentGateway = gateways.get(gateway);

            GatewayEvent event = paymentGateway.parseEvent(rawBody, headers);

            if (event == null) {
                return ResponseEntity.ok("Ignored");
            }

            PaymentService.EventOutcome outcome =
                    paymentService.handleEvent(gateway, event, rawBody);

            return ResponseEntity.ok(outcome.name());

        } catch (InvalidWebhookException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Invalid webhook signature");
        }
    }
}
