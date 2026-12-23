package com.scaler.paymentservice.service;

import com.scaler.paymentservice.dto.RefundRequest;
import com.scaler.paymentservice.gateway.GatewayException;
import com.scaler.paymentservice.gateway.GatewayRefund;
import com.scaler.paymentservice.gateway.GatewayRegistry;
import com.scaler.paymentservice.model.Payment;
import com.scaler.paymentservice.model.PaymentStatus;
import com.scaler.paymentservice.model.Refund;
import com.scaler.paymentservice.model.RefundStatus;
import com.scaler.paymentservice.repository.PaymentRepository;
import com.scaler.paymentservice.repository.RefundRepository;
import org.springframework.http.HttpStatus;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@Service
public class RefundService {

    private final PaymentRepository paymentRepo;
    private final RefundRepository refundRepo;
    private final GatewayRegistry gateways;

    public RefundService(PaymentRepository paymentRepo,
                         RefundRepository refundRepo,
                         GatewayRegistry gateways) {
        this.paymentRepo = paymentRepo;
        this.refundRepo = refundRepo;
        this.gateways = gateways;
    }

    public Refund create(String userId, UUID paymentId,
                         String idempotencyKey, RefundRequest request) {

        Payment payment = paymentRepo.findByIdAndUserId(paymentId, userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Payment not found"));

        var existing = refundRepo.findByPaymentIdAndIdempotencyKey(
                paymentId, idempotencyKey);

        if (existing.isPresent()) {
            return existing.get();
        }

        if (payment.getStatus() != PaymentStatus.PAID
                && payment.getStatus() != PaymentStatus.PARTIALLY_REFUNDED) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Payment is not refundable");
        }

        long remaining = payment.getAmount() - payment.getRefundedAmount();

        if (request.amount() > remaining) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Refund amount exceeds remaining refundable amount");
        }

        Refund refund = new Refund();
        refund.setPaymentId(paymentId);
        refund.setIdempotencyKey(idempotencyKey);
        refund.setAmount(request.amount());
        refund.setStatus(RefundStatus.PENDING);

        refund = refundRepo.save(refund);

        try {
            GatewayRefund gatewayRefund = gateways.get(payment.getGateway())
                    .refund(payment, request.amount(), refund.getId().toString());

            refund.setGatewayRefundId(gatewayRefund.id());
            refund.setStatus(gatewayRefund.status());

            refund = refundRepo.save(refund);

        } catch (GatewayException ex) {

            refund.setFailureReason(ex.getMessage());

            if (ex.outcomeUnknown()) {
                refundRepo.save(refund);
                book(paymentId, request.amount());
            } else {
                refund.setStatus(RefundStatus.FAILED);
                refundRepo.save(refund);
            }

            throw ex;
        }

        if (refund.getStatus() != RefundStatus.FAILED) {
            book(paymentId, request.amount());
        }

        return refund;
    }

    public List<Refund> getRefunds(String userId, UUID paymentId) {

        paymentRepo.findByIdAndUserId(paymentId, userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Payment not found"));

        return refundRepo.findByPaymentIdOrderByCreatedAt(paymentId);
    }

    private void book(UUID paymentId, long amount) {

        while (true) {
            Payment payment = paymentRepo.findById(paymentId)
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND, "Payment not found"));

            long totalRefunded = payment.getRefundedAmount() + amount;

            payment.setRefundedAmount(totalRefunded);

            if (totalRefunded == payment.getAmount()) {
                payment.moveTo(PaymentStatus.REFUNDED);
            } else {
                payment.moveTo(PaymentStatus.PARTIALLY_REFUNDED);
            }

            try {
                paymentRepo.save(payment);
                return;
            } catch (ObjectOptimisticLockingFailureException ex) {
                // Another request updated this payment. Read the latest version and retry.
            }
        }
    }
}
