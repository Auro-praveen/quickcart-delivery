package com.quickcart.delivery.repository;

import com.quickcart.delivery.domain.DeliveryAssignment;
import com.quickcart.delivery.domain.DeliveryStatus;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DeliveryAssignmentRepository extends JpaRepository<DeliveryAssignment, String> {
  Optional<DeliveryAssignment> findByOrderId(String orderId);
  List<DeliveryAssignment> findTop20ByOrderByCreatedAtDesc();
  long countByStatus(DeliveryStatus status);
}
