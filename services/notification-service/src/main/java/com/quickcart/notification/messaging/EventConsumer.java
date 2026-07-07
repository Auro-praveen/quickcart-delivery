package com.quickcart.notification.messaging;
import com.quickcart.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class EventConsumer {
  private final NotificationService notificationService;

  /*
   * STUDY NOTE - fan-out consumer:
   * Notifications subscribe to order, payment, and delivery topics. One service
   * can listen to several business streams and create user-facing messages from
   * the same events other services use for state changes.
   */
  @KafkaListener(topics = {"order-events", "payment-events", "delivery-events"}, groupId = "notification-service")
  public void consume(Map<String,Object> event) {
    Object payload = event.get("payload");
    
    log.info("service - notification-service, type - consumer, event : {}", event);
    
    if (payload instanceof Map<?, ?> data) {
      notificationService.createFromEvent(String.valueOf(event.get("eventType")), data);
    }
  }
}
