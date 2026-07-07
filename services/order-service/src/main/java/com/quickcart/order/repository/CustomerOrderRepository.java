package com.quickcart.order.repository;

import com.quickcart.order.domain.CustomerOrder;
import com.quickcart.order.domain.OrderStatus;
import java.time.Instant;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerOrderRepository extends JpaRepository<CustomerOrder, String> {
  List<CustomerOrder> findTop20ByOrderByCreatedAtDesc();
  long countByCreatedAtAfter(Instant since);
  long countByStatus(OrderStatus status);
}
