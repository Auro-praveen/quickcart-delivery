package com.quickcart.shared;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

/**
 * Common event envelope used by all services.
 * Keep eventId for idempotency: consumers can ignore duplicate events.
 */
public record QuickCartEvent(
        String eventId,
        String eventType,
        String sourceService,
        String aggregateId,
        Instant occurredAt,
        Map<String, Object> payload
) {
    public static QuickCartEvent of(String type, String source, String aggregateId, Map<String,Object> payload) {
        return new QuickCartEvent(UUID.randomUUID().toString(), type, source, aggregateId, Instant.now(), payload);
    }
}
