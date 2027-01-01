CREATE TABLE processed_inventory_events (
    event_id VARCHAR(36) PRIMARY KEY,
    processed_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE inventory_label_versions (
    product_id BIGINT PRIMARY KEY,
    version BIGINT NOT NULL
);
