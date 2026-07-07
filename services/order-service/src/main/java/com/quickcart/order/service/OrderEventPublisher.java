package com.quickcart.order.service;

import com.quickcart.order.domain.CustomerOrder;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OrderEventPublisher {
  private final KafkaTemplate<String, Object> kafka;

  /*
   * STUDY NOTE - Kafka producer:
   * order-service is the starting point for many async workflows. After saving an
   * order, it publishes a business event to order-events. Payment, inventory,
   * notification, audit, and analytics can react without direct HTTP calls.
   */
  public void publish(String eventType, CustomerOrder order) {
    Map<String, Object> event = Map.of(
      "eventId", UUID.randomUUID().toString(),
      "eventType", eventType,
      "sourceService", "order-service",
      "aggregateId", order.getId(),
      "occurredAt", Instant.now().toString(),
      "payload", Map.of(
        "orderId", order.getId(),
        "customerId", order.getCustomerId(),
        "amount", order.getTotalAmount(),
        "status", order.getStatus().name(),
        "items", order.getItems().stream()
          .map(item -> Map.of("sku", item.getSku(), "quantity", item.getQuantity()))
          .toList()
      )
    );
    kafka.send("order-events", order.getId(), event);
  }
}
