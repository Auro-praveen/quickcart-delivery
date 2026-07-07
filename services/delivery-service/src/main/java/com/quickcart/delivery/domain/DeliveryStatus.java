package com.quickcart.delivery.domain;

public enum DeliveryStatus {
  WAITING_FOR_PAYMENT,
  ASSIGNED,
  PICKED_UP,
  OUT_FOR_DELIVERY,
  DELIVERED,
  FAILED,
  CANCELLED
}
