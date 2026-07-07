package com.quickcart.notification.dto;

import com.quickcart.notification.domain.NotificationChannel;
import com.quickcart.notification.domain.NotificationMessage;
import com.quickcart.notification.domain.NotificationStatus;
import java.time.Instant;
import java.util.List;

public final class NotificationDtos {
  private NotificationDtos() {}

  public record NotificationResponse(
    String id,
    String orderId,
    String paymentId,
    String deliveryId,
    String customerId,
    List<String> itemIds,
    NotificationChannel channel,
    NotificationStatus status,
    String subject,
    String body,
    Instant createdAt,
    Instant sentAt
  ) {
    public static NotificationResponse from(NotificationMessage notification) {
      return new NotificationResponse(
        notification.getId(),
        notification.getOrderId(),
        notification.getPaymentId(),
        notification.getDeliveryId(),
        notification.getCustomerId(),
        notification.getItemIds(),
        notification.getChannel(),
        notification.getStatus(),
        notification.getSubject(),
        notification.getBody(),
        notification.getCreatedAt(),
        notification.getSentAt()
      );
    }
  }
}
