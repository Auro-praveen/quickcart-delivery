package com.quickcart.order.messaging;

import com.quickcart.order.domain.OrderStatus;
import com.quickcart.order.service.OrderService;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class DeliveryEventConsumer {
  private final OrderService orderService;

  @KafkaListener(topics = "delivery-events", groupId = "order-service")
  public void consume(Map<String, Object> event) {
    Object payload = event.get("payload");
    if (!(payload instanceof Map<?, ?> data)) {
      return;
    }
    String eventType = String.valueOf(event.get("eventType"));
    String orderId = String.valueOf(data.get("orderId"));
    if ("DELIVERY_DELIVERED".equals(eventType)) {
      // The order is only complete after delivery-service confirms delivery.
      orderService.updateStatus(orderId, OrderStatus.DELIVERED);
    }
    
    log.info("kafka listener deliver status=========================== topics = deliver-events, group-id = order-service");
    log.info("payload here : {} ", payload);
  }
}
