package com.scaler.paymentservice.repository;

import com.scaler.paymentservice.gateway.GatewayEvent;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class WebhookEventStore {

    private final JdbcClient jdbcClient;

    public WebhookEventStore(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    public boolean seen(String gateway, String eventId) {
        Integer count = jdbcClient.sql("""
                SELECT COUNT(*)
                FROM webhook_event
                WHERE gateway = :gateway
                  AND event_id = :eventId
                """)
                .param("gateway", gateway)
                .param("eventId", eventId)
                .query(Integer.class)
                .single();

        return count > 0;
    }

    public void remember(String gateway, GatewayEvent event, String rawBody) {
        jdbcClient.sql("""
                INSERT IGNORE INTO webhook_event
                    (gateway, event_id, event_name, payload, received_at)
                VALUES
                    (:gateway, :eventId, :eventName, :payload, CURRENT_TIMESTAMP(6))
                """)
                .param("gateway", gateway)
                .param("eventId", event.eventId())
                .param("eventName", event.type())
                .param("payload", rawBody)
                .update();
    }
}