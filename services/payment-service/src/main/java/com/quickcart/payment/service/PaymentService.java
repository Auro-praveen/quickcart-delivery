package com.quickcart.payment.service;

import com.quickcart.payment.domain.Payment;
import com.quickcart.payment.domain.PaymentStatus;
import com.quickcart.payment.repository.PaymentRepository;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class PaymentService {
  private final PaymentRepository repository;
  private final KafkaTemplate<String, Object> kafka;

  @Transactional(readOnly = true)
  public List<Payment> recentPayments() {
    return repository.findTop20ByOrderByCreatedAtDesc();
  }

  @Transactional(readOnly = true)
  public Payment get(String id) {
    return repository.findById(id)
      .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Payment not found"));
  }

  @Transactional
  public Payment createPending(String orderId, String customerId, BigDecimal amount) {
    return repository.findByOrderId(orderId).orElseGet(() -> repository.save(Payment.builder()
      .id("pay-" + UUID.randomUUID())
      .orderId(orderId)
      .customerId(customerId)
      .amount(amount)
      .status(PaymentStatus.PENDING)
      .build()));
  }

  @Transactional
  /*
   * STUDY NOTE - payment result event:
   * Marking success/failure updates payment-service data, then publishes
   * payment-events. order-service consumes that event to update order status.
   */
  public Payment markSuccess(String orderId) {
    Payment payment = repository.findByOrderId(orderId)
      .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Payment not found for order"));
    payment.setStatus(PaymentStatus.SUCCESS);
    payment.setProviderReference("demo-" + UUID.randomUUID());
    payment.setPaidAt(Instant.now());
    Payment saved = repository.save(payment);
    publish("PAYMENT_SUCCESS", saved);
    return saved;
  }

  @Transactional
  public Payment markFailed(String orderId) {
    Payment payment = repository.findByOrderId(orderId)
      .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Payment not found for order"));
    payment.setStatus(PaymentStatus.FAILED);
    Payment saved = repository.save(payment);
    publish("PAYMENT_FAILED", saved);
    return saved;
  }

  private void publish(String eventType, Payment payment) {
    kafka.send("payment-events", payment.getOrderId(), Map.of(
      "eventId", UUID.randomUUID().toString(),
      "eventType", eventType,
      "sourceService", "payment-service",
      "aggregateId", payment.getOrderId(),
      "occurredAt", Instant.now().toString(),
      "payload", Map.of(
        "paymentId", payment.getId(),
        "orderId", payment.getOrderId(),
        "customerId", payment.getCustomerId(),
        "amount", payment.getAmount(),
        "status", payment.getStatus().name()
      )
    ));
  }
}
