package com.quickcart.delivery.messaging;

import com.quickcart.delivery.service.DeliveryService;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;


@Slf4j
@Component
@RequiredArgsConstructor
public class OrderEventConsumer {
  private final DeliveryService deliveryService;

  /*
   * STUDY NOTE - delivery starts after payment:
   * delivery-service consumes payment-events and only assigns an agent after
   * PAYMENT_SUCCESS. This keeps payment decisions out of delivery-service.
   */
  @KafkaListener(topics = "payment-events", groupId = "delivery-service")
  public void consume(Map<String, Object> event) {
	  
	  log.info("service - delivery-service, type - consumer, event : {} ", event);
    if (!"PAYMENT_SUCCESS".equals(String.valueOf(event.get("eventType")))) {
      return;
    }
    Object payload = event.get("payload");
    if (payload instanceof Map<?, ?> data) {
      deliveryService.assignDemoAgentForPaidOrder(String.valueOf(data.get("orderId")), String.valueOf(data.get("customerId")));
    }
  }
}
