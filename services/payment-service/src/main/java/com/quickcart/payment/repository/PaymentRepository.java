package com.quickcart.payment.repository;

import com.quickcart.payment.domain.Payment;
import com.quickcart.payment.domain.PaymentStatus;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentRepository extends JpaRepository<Payment, String> {
  Optional<Payment> findByOrderId(String orderId);
  List<Payment> findTop20ByOrderByCreatedAtDesc();
  long countByStatus(PaymentStatus status);
}
