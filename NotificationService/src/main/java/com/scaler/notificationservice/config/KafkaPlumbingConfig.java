package com.scaler.notificationservice.config;


import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaPlumbingConfig {

    @Bean
    public NewTopic userRegisteredDltTopic() {
        return TopicBuilder.name("user.registered-dlt")
                .partitions(3)
                .replicas(1)
                .build();
    }
}
