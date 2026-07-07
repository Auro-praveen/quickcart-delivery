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
public class PaymentEventConsumer {
  private final OrderService orderService;

  @KafkaListener(topics = "payment-events", groupId = "order-service")
  public void consume(Map<String, Object> event) {
    Object payload = event.get("payload");
    if (!(payload instanceof Map<?, ?> data)) {
      return;
    }
    String orderId = String.valueOf(data.get("orderId"));
    String eventType = String.valueOf(event.get("eventType"));
    if ("PAYMENT_SUCCESS".equals(eventType)) {
      orderService.updateStatus(orderId, OrderStatus.PAID);
    }
    if ("PAYMENT_FAILED".equals(eventType)) {
      orderService.updateStatus(orderId, OrderStatus.PAYMENT_FAILED);
    }
    
    log.info("kafka listener payment-status=========================== topics = payment-events, group-id = order-service");
    log.info("payload here : {} ", payload);
  }
}
