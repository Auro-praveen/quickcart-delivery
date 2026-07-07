package com.quickcart.payment.messaging;
import com.quickcart.payment.service.PaymentService;
import java.math.BigDecimal;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class EventConsumer {
  private final PaymentService paymentService;

  /*
   * STUDY NOTE - Kafka consumer:
   * This service listens to order-events with its own groupId. Every service uses
   * a different groupId so each service receives its own copy of ORDER_CREATED.
   */
  @KafkaListener(topics = "order-events", groupId = "payment-service")
  public void consume(Map<String,Object> event) {
	  
	  log.info("service - payment-service, type - consumer, event : {}", event);
    if (!"ORDER_CREATED".equals(String.valueOf(event.get("eventType")))) {
      return;
    }
    Object payload = event.get("payload");
    if (!(payload instanceof Map<?, ?> data)) {
      return;
    }
    paymentService.createPending(
      String.valueOf(data.get("orderId")),
      String.valueOf(data.get("customerId")),
      new BigDecimal(String.valueOf(data.get("amount")))
    );
  }
}
