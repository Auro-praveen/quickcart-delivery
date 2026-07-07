package com.quickcart.analytics.messaging;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import java.util.Map;

@Component
public class EventConsumer {
	@KafkaListener(topics = { "order-events", "payment-events", "delivery-events" }, groupId = "analytics-service")
	public void consume(Map<String, Object> event) {
		// Idempotency rule: check eventId in DB before processing to avoid duplicate
		// effects.
		System.out.println("analytics-service consumed event: " + event);
	}
}
