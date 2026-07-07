package com.quickcart.inventory.messaging;

import com.quickcart.inventory.service.InventoryService;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;


@Slf4j
@Component
@RequiredArgsConstructor
public class OrderEventConsumer {
  private final InventoryService inventoryService;

  /*
   * STUDY NOTE - inventory event reaction:
   * ORDER_CREATED reserves stock. ORDER_CANCELLED or PAYMENT_FAILED releases it.
   * This is event-driven consistency: inventory changes after consuming Kafka,
   * not inside the order-service database transaction.
   */
  @KafkaListener(topics = "order-events", groupId = "inventory-service")
  public void consume(Map<String, Object> event) {
    String eventType = String.valueOf(event.get("eventType"));
    Object payload = event.get("payload");
    
    log.info("service - inventory-service, type - consumer, event : {}", event);
    
    if (!(payload instanceof Map<?, ?> payloadMap) || !(payloadMap.get("items") instanceof List<?> items)) {
      return;
    }

    for (Object item : items) {
      if (!(item instanceof Map<?, ?> line)) {
        continue;
      }
      String sku = String.valueOf(line.get("sku"));
      int quantity = Integer.parseInt(String.valueOf(line.get("quantity")));
      if ("ORDER_CREATED".equals(eventType)) {
        inventoryService.reserve(sku, quantity);
      }
      if ("ORDER_CANCELLED".equals(eventType) || "PAYMENT_FAILED".equals(eventType)) {
        inventoryService.release(sku, quantity);
      }
    }
  }
}
