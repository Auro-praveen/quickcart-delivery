package com.quickcart.notification.service;

import com.quickcart.notification.domain.NotificationChannel;
import com.quickcart.notification.domain.NotificationMessage;
import com.quickcart.notification.domain.NotificationStatus;
import com.quickcart.notification.repository.NotificationRepository;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class NotificationService {
  private final NotificationRepository repository;

  @Transactional(readOnly = true)
  public List<NotificationMessage> recent() {
    return repository.findTop30ByOrderByCreatedAtDesc();
  }

  @Transactional
  public NotificationMessage createFromEvent(String eventType, Map<?, ?> payload) {
    NotificationMessage notification = NotificationMessage.builder()
      .id("not-" + UUID.randomUUID())
      .orderId(value(payload, "orderId"))
      .paymentId(value(payload, "paymentId"))
      .deliveryId(value(payload, "deliveryId"))
      .customerId(value(payload, "customerId"))
      .itemIds(itemIds(payload))
      .channel(NotificationChannel.EMAIL)
      .status(NotificationStatus.QUEUED)
      .subject(subjectFor(eventType))
      .body(bodyFor(eventType, payload))
      .build();

    // In this demo we mark as SENT immediately; a real service would call email/SMS providers asynchronously.
    notification.setStatus(NotificationStatus.SENT);
    notification.setSentAt(Instant.now());
    return repository.save(notification);
  }

  private String subjectFor(String eventType) {
    return switch (eventType) {
      case "ORDER_CREATED" -> "Your QuickCart order was created";
      case "PAYMENT_SUCCESS" -> "Payment confirmed";
      case "DELIVERY_ASSIGNED" -> "Delivery agent assigned";
      case "DELIVERY_DELIVERED" -> "Order delivered";
      default -> "QuickCart update";
    };
  }

  private String bodyFor(String eventType, Map<?, ?> payload) {
    return "Event " + eventType + " for order " + value(payload, "orderId") + ".";
  }

  private String value(Map<?, ?> payload, String key) {
    Object value = payload.get(key);
    return value == null ? null : String.valueOf(value);
  }

  private List<String> itemIds(Map<?, ?> payload) {
    Object items = payload.get("items");
    if (!(items instanceof List<?> list)) {
      return List.of();
    }
    return list.stream()
      .filter(Map.class::isInstance)
      .map(Map.class::cast)
      .map(item -> String.valueOf(item.get("sku")))
      .toList();
  }
}
