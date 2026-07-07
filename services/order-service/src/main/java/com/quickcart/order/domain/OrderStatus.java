package com.quickcart.order.domain;

public enum OrderStatus {
  PENDING_PAYMENT,
  PAID,
  PAYMENT_FAILED,
  PACKED,
  SHIPPED,
  DELIVERED,
  CANCELLED
}
