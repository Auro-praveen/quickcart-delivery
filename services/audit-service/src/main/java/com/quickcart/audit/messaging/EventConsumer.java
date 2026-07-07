package com.quickcart.audit.messaging;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import lombok.extern.slf4j.Slf4j;

import java.util.Map;


@Slf4j
@Component
public class EventConsumer {
  @KafkaListener(topics = {"order-events", "payment-events", "delivery-events", "inventory-events", "notification-events"}, groupId = "audit-service")
  public void consume(Map<String,Object> event) {
    // Idempotency rule: check eventId in DB before processing to avoid duplicate effects.
    System.out.println("audit-service consumed event: " + event);
    
    log.info("service - audit-service, type - consumer, {} ", event);
  }
}
