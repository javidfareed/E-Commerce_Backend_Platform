package com.scaler.notificationservice.config;


import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.util.backoff.FixedBackOff;

@Configuration
public class KafkaErrorConfig {

    @Bean
    public DefaultErrorHandler errorHandler(
            KafkaTemplate<Object, Object> template) {

        DeadLetterPublishingRecoverer toDeadLetter =
                new DeadLetterPublishingRecoverer(template);

        return new DefaultErrorHandler(
                toDeadLetter,
                new FixedBackOff(1000L, 2)
        );
    }
}

// DefaultErrorHandler: Spring Kafka's mechanism for handling listener failures.
// FixedBackOff(1000L, 2): retry the failed message two more times, with a one-second gap between retries.
// DeadLetterPublishingRecoverer: if processing still fails, forwards the message to a dead-letter topic.
// For example, if email sending fails temporarily, retries give it another chance. If it continues failing, the message is moved aside so the consumer can continue.
