package com.scaler.paymentservice.controller;

import com.scaler.paymentservice.dto.CreatePaymentRequest;
import com.scaler.paymentservice.dto.PaymentDto;
import com.scaler.paymentservice.service.PaymentService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import com.scaler.paymentservice.dto.RefundDto;
import com.scaler.paymentservice.dto.RefundRequest;
import com.scaler.paymentservice.model.Refund;
import com.scaler.paymentservice.service.RefundService;
import java.util.List;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/payments")
public class PaymentController {

    private static final Logger log = LoggerFactory.getLogger(PaymentController.class);

    private final PaymentService service;
    private final RefundService refundService;

    public PaymentController(PaymentService service, RefundService refundService) {
        this.service = service;
        this.refundService = refundService;
    }

    @PostMapping
    public ResponseEntity<PaymentDto> create(@AuthenticationPrincipal Jwt jwt,
                                             @RequestHeader("Idempotency-Key") @Size(min = 1, max = 100) String key,
                                             @Valid @RequestBody CreatePaymentRequest request) {
        PaymentService.Result result = service.create(jwt.getSubject(), key, request);
        return ResponseEntity.status(result.created() ? HttpStatus.CREATED : HttpStatus.OK)
                .body(PaymentDto.from(result.payment()));
    }

    @GetMapping("/{id}")
    public PaymentDto get(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        return PaymentDto.from(service.get(jwt.getSubject(), id));
    }

    // We ask the gateway what happened, and our payment follows.
    @PostMapping("/{id}/sync")
    public PaymentDto sync(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        return PaymentDto.from(service.sync(service.get(jwt.getSubject(), id)));
    }

    // The customer's browser comes back here after paying. Anyone can type this address, so it never changes a status.
    @GetMapping("/callback")
    public Map<String, String> callback(@RequestParam Map<String, String> params) {
        log.info("The browser came back from the gateway with {}. Not trusted.", params);
        return Map.of("message", "Thank you. We are checking your payment. Ask GET /payments/{id} for the status.");
    }

    @PostMapping("/{id}/refunds")
    public ResponseEntity<RefundDto> refund(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID id,
            @RequestHeader("Idempotency-Key") @Size(min = 1, max = 100) String key,
            @Valid @RequestBody RefundRequest request) {

        Refund refund = refundService.create(jwt.getSubject(), id, key, request);

        return ResponseEntity.ok(RefundDto.from(refund));
    }

    @GetMapping("/{id}/refunds")
    public List<RefundDto> getRefunds(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID id) {

        return refundService.getRefunds(jwt.getSubject(), id)
                .stream()
                .map(RefundDto::from)
                .toList();
    }
}

