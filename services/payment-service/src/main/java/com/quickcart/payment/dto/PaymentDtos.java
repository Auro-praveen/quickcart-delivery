package com.quickcart.payment.dto;

import com.quickcart.payment.domain.Payment;
import com.quickcart.payment.domain.PaymentStatus;
import java.math.BigDecimal;
import java.time.Instant;

public final class PaymentDtos {
  private PaymentDtos() {}

  public record PaymentResponse(
    String id,
    String orderId,
    String customerId,
    BigDecimal amount,
    PaymentStatus status,
    String providerReference,
    Instant createdAt,
    Instant updatedAt,
    Instant paidAt
  ) {
    public static PaymentResponse from(Payment payment) {
      return new PaymentResponse(
        payment.getId(),
        payment.getOrderId(),
        payment.getCustomerId(),
        payment.getAmount(),
        payment.getStatus(),
        payment.getProviderReference(),
        payment.getCreatedAt(),
        payment.getUpdatedAt(),
        payment.getPaidAt()
      );
    }
  }
}
