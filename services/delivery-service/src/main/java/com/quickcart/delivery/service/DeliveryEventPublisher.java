package com.quickcart.delivery.service;

import com.quickcart.delivery.domain.DeliveryAssignment;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DeliveryEventPublisher {
  private final KafkaTemplate<String, Object> kafka;

  public void publish(String eventType, DeliveryAssignment delivery) {
    kafka.send("delivery-events", delivery.getOrderId(), Map.of(
      "eventId", UUID.randomUUID().toString(),
      "eventType", eventType,
      "sourceService", "delivery-service",
      "aggregateId", delivery.getOrderId(),
      "occurredAt", Instant.now().toString(),
      "payload", Map.of(
        "deliveryId", delivery.getId(),
        "orderId", delivery.getOrderId(),
        "customerId", delivery.getCustomerId(),
        "agentName", delivery.getAgentName(),
        "agentContactNumber", delivery.getAgentContactNumber(),
        "status", delivery.getStatus().name()
      )
    ));
  }
}
