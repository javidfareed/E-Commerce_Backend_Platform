CREATE TABLE webhook_event (
                               gateway VARCHAR(20) NOT NULL,
                               event_id VARCHAR(100) NOT NULL,
                               event_name VARCHAR(60) NOT NULL,
                               payload TEXT NOT NULL,
                               received_at DATETIME(6) NOT NULL,
                               PRIMARY KEY (gateway, event_id)
);