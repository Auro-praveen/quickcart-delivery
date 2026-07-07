package com.quickcart.notification.domain;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "notification_messages")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationMessage {
  @Id
  private String id;

  private String orderId;
  private String paymentId;
  private String deliveryId;
  private String customerId;

  @ElementCollection
  @CollectionTable(name = "notification_item_refs", joinColumns = @JoinColumn(name = "notification_id"))
  @Column(name = "item_id")
  @Builder.Default
  private List<String> itemIds = new ArrayList<>();

  @Enumerated(EnumType.STRING)
  private NotificationChannel channel;

  @Enumerated(EnumType.STRING)
  private NotificationStatus status;

  private String subject;

  @Column(length = 2000)
  private String body;

  private Instant createdAt;
  private Instant updatedAt;
  private Instant sentAt;

  @PrePersist
  void onCreate() {
    Instant now = Instant.now();
    createdAt = now;
    updatedAt = now;
  }

  @PreUpdate
  void onUpdate() {
    updatedAt = Instant.now();
  }
}
