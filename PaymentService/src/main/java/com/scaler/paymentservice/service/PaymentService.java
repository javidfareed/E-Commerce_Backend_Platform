package com.scaler.paymentservice.service;

import com.scaler.paymentservice.dto.CreatePaymentRequest;
import com.scaler.paymentservice.gateway.GatewayException;
import com.scaler.paymentservice.gateway.GatewayLink;
import com.scaler.paymentservice.gateway.GatewayRegistry;
import com.scaler.paymentservice.gateway.GatewayState;
import com.scaler.paymentservice.gateway.PaymentGateway;
import com.scaler.paymentservice.model.Payment;
import com.scaler.paymentservice.model.PaymentStatus;
import com.scaler.paymentservice.repository.PaymentRepository;
import java.util.Optional;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import com.scaler.paymentservice.gateway.GatewayEvent;
import com.scaler.paymentservice.repository.WebhookEventStore;

@Service
public class PaymentService {

    // created = true for a new payment, false when the same key came again.
    public record Result(Payment payment, boolean created) {
    }

    private static final Logger log = LoggerFactory.getLogger(PaymentService.class);

    private final PaymentRepository repo;
    private final GatewayRegistry gateways;
    private final WebhookEventStore eventStore;

    public enum EventOutcome {
        DONE, SEEN_BEFORE, IGNORED
    }


    public PaymentService(PaymentRepository repo, GatewayRegistry gateways,
                          WebhookEventStore eventStore) {
        this.repo = repo;
        this.gateways = gateways;
        this.eventStore = eventStore;
    }

    public Payment get(String userId, UUID id) {
        return repo.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No such payment"));
    }

    // Copies the request into a new row. The status starts as CREATED.
    private Payment newPayment(String userId, String key, CreatePaymentRequest request, PaymentGateway gateway) {
        Payment payment = new Payment();
        payment.setUserId(userId);
        payment.setIdempotencyKey(key);
        payment.setOrderRef(request.orderRef());
        payment.setAmount(request.amount());
        payment.setCurrency(request.currencyCode());
        payment.setGateway(gateway.name());
        payment.setDescription(request.description() == null ? "Payment for order " + request.orderRef()
                : request.description());
        return payment;
    }

    public Result create(String userId, String key, CreatePaymentRequest request) {
        PaymentGateway gateway = gateways.get(request.gatewayName()); // an unknown gateway is a 400, before anything is saved
        Optional<Payment> earlier = repo.findByUserIdAndIdempotencyKey(userId, key);
        if (earlier.isPresent()) {
            return repeat(earlier.get(), request);
        }
        Payment payment = newPayment(userId, key, request, gateway);
        try {
            //save and insert at same time, so if two new payment object gets created, the second one is
            //--rejected by the database and goes to the catch block
            payment = repo.saveAndFlush(payment);
        } catch (DataIntegrityViolationException e) {
            // Two requests with the same key came at the same moment. The unique key let only one in.
            // we pass request as well to the repeat method if repeated payment request comes. It is for validation before sharing the old payment again to the user
            return repeat(repo.findByUserIdAndIdempotencyKey(userId, key).orElseThrow(), request);
        }

        try {
            GatewayLink link = gateway.createLink(payment);
            payment.setGatewayReference(link.id());
            payment.setPaymentUrl(link.url());
            payment.moveTo(PaymentStatus.PENDING);
        } catch (GatewayException e) {
            payment.setFailureReason(e.getMessage());
            payment.moveTo(PaymentStatus.FAILED);
            repo.save(payment);
            throw e;
        }
        return new Result(repo.save(payment), true);
    }

    // The same key is only the same payment if the order, the amount, the currency and the gateway are the same too.
    private Result repeat(Payment earlier, CreatePaymentRequest request) {
        if (earlier.getAmount() != request.amount() || !earlier.getOrderRef().equals(request.orderRef())
                || !earlier.getCurrency().equals(request.currencyCode())
                || !earlier.getGateway().equals(request.gatewayName())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "This Idempotency-Key was already used for a different payment");
        }
        return new Result(earlier, false);
    }

    // Ask the gateway what happened, and move our payment to match. Three things call this: the sync door,
    // the webhook, and the job. Whoever comes first, the answer is the same, because the gateway is the truth.
    public Payment sync(Payment payment) {
        if (payment.getStatus() != PaymentStatus.PENDING) {
            return payment; // only a PENDING payment waits for news
        }
        GatewayState state = gateways.get(payment.getGateway()).fetchState(payment);
        if (!apply(payment, state)) {
            return payment;
        }
        try {
            return repo.save(payment);
        } catch (ObjectOptimisticLockingFailureException e) {
            // Somebody else (the webhook, the job, or another sync) changed this payment while we asked. Their answer wins.
            log.info("Payment {} was changed by somebody else first. We read it again.", payment.getId());
            return repo.findById(payment.getId()).orElseThrow();
        }
    }

    // Turns the gateway's state into our status. Returns true when our payment changed.
    private boolean apply(Payment payment, GatewayState state) {
        switch (state.status()) {
            case PAID -> {
                if (state.amountPaid() != payment.getAmount() || !payment.getCurrency().equalsIgnoreCase(state.currency())) {
                    log.warn("Payment {}: the gateway says {} {} paid, we expected {} {}. Not marked as paid.",
                            payment.getId(), state.amountPaid(), state.currency(), payment.getAmount(), payment.getCurrency());
                    return false;
                }
                payment.moveTo(PaymentStatus.PAID);
                payment.setGatewayPaymentId(state.paymentId());
            }
            case EXPIRED -> payment.moveTo(PaymentStatus.EXPIRED);
            case CANCELLED -> payment.moveTo(PaymentStatus.CANCELLED);
            case OPEN -> {
                return false; // nothing to change yet
            }
        }
        log.info("Payment {} moved to {}", payment.getId(), payment.getStatus());
        return true;
    }

    public EventOutcome handleEvent(String gatewayName, GatewayEvent event, String rawBody) {

        PaymentGateway gateway = gateways.get(gatewayName);
        String name = gateway.name();

        if (eventStore.seen(name, event.eventId())) {
            return EventOutcome.SEEN_BEFORE;
        }

        Optional<Payment> payment = repo.findByGatewayAndGatewayReference(
                name, event.reference());

        if (payment.isEmpty()) {
            return EventOutcome.IGNORED;
        }

        sync(payment.get());

        eventStore.remember(name, event, rawBody);

        return EventOutcome.DONE;
    }

}
