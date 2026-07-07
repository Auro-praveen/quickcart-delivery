package com.quickcart.notification.repository;

import com.quickcart.notification.domain.NotificationMessage;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificationRepository extends JpaRepository<NotificationMessage, String> {
  List<NotificationMessage> findTop30ByOrderByCreatedAtDesc();
  List<NotificationMessage> findByOrderIdOrderByCreatedAtDesc(String orderId);
}
