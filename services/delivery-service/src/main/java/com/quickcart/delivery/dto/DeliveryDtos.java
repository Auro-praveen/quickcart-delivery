package com.quickcart.delivery.dto;

import com.quickcart.delivery.domain.DeliveryAssignment;
import com.quickcart.delivery.domain.DeliveryStatus;
import jakarta.validation.constraints.NotBlank;
import java.time.Instant;

public final class DeliveryDtos {
  private DeliveryDtos() {}

  public record AssignDeliveryRequest(
    @NotBlank String orderId,
    String customerId,
    String customerName,
    String deliveryAddress,
    @NotBlank String agentId,
    @NotBlank String agentName,
    @NotBlank String agentContactNumber
  ) {}

  public record UpdateDeliveryStatusRequest(@NotBlank String status) {}

  public record DeliveryResponse(
    String id,
    String orderId,
    String customerId,
    String customerName,
    String deliveryAddress,
    String agentId,
    String agentName,
    String agentContactNumber,
    DeliveryStatus status,
    Instant assignedAt,
    Instant pickedUpAt,
    Instant deliveredAt,
    Instant createdAt,
    Instant updatedAt
  ) {
    public static DeliveryResponse from(DeliveryAssignment delivery) {
      return new DeliveryResponse(
        delivery.getId(),
        delivery.getOrderId(),
        delivery.getCustomerId(),
        delivery.getCustomerName(),
        delivery.getDeliveryAddress(),
        delivery.getAgentId(),
        delivery.getAgentName(),
        delivery.getAgentContactNumber(),
        delivery.getStatus(),
        delivery.getAssignedAt(),
        delivery.getPickedUpAt(),
        delivery.getDeliveredAt(),
        delivery.getCreatedAt(),
        delivery.getUpdatedAt()
      );
    }
  }
}
