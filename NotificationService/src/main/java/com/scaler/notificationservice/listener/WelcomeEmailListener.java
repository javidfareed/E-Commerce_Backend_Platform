package com.scaler.notificationservice.listener;


import com.scaler.notificationservice.event.UserRegistered;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

import java.time.Duration;

@Component
public class WelcomeEmailListener {

    private static final Logger log =
            LoggerFactory.getLogger(WelcomeEmailListener.class);

    private final JavaMailSender mailSender;
    private final StringRedisTemplate redis;

    public WelcomeEmailListener(JavaMailSender mailSender, StringRedisTemplate redis) {
        this.mailSender = mailSender;
        this.redis = redis;
    }

    @KafkaListener(topics = "user.registered", groupId = "notificationservice")
    public void onUserRegistered(
            UserRegistered event,
            @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
            @Header(KafkaHeaders.OFFSET) long offset) {

        log.info("Read user.registered for user {} from partition {} at offset {}",
                event.userId(), partition, offset);

        // Claim this event in Redis
        String doneKey = "welcome:" + event.eventId();

        // Store the key in Redis only if it doesn't already exist
        Boolean first = redis.opsForValue()
                .setIfAbsent(doneKey, "sent", Duration.ofDays(7));

        if (!Boolean.TRUE.equals(first)) {
            log.info("Already sent for event {}. Skipping.", event.eventId());
            return;
        }

        SimpleMailMessage mail = new SimpleMailMessage();
        mail.setFrom("hello@shopnest.example");
        mail.setTo(event.email());
        mail.setSubject("Welcome to ShopNest");
        mail.setText("Hi, your ShopNest account is ready. Happy shopping!");

        // If the mail was not send, there is no meaning of storing the key in redis, hence we delete it
        try {
            mailSender.send(mail);
        } catch (RuntimeException e) {
            // The email did not go. Give the claim back, so the next try can send it.
            redis.delete(doneKey);
            throw e; // actually allows Kafka's error handler to perform that retry.
        }

        log.info("Welcome email sent to {}", event.email());
    }
}
