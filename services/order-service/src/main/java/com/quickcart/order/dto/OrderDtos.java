package com.quickcart.order.dto;

import com.quickcart.order.domain.CustomerOrder;
import com.quickcart.order.domain.OrderLineItem;
import com.quickcart.order.domain.OrderStatus;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public final class OrderDtos {
  private OrderDtos() {}

  public record CreateOrderRequest(
    @NotBlank String customerId,
    @NotBlank String customerName,
    String tenantId,
    @Valid @NotEmpty List<OrderItemRequest> items
  ) {}

  public record OrderItemRequest(
    @NotBlank String sku,
    @NotBlank String productName,
    @Min(1) int quantity,
    @DecimalMin("0.01") BigDecimal unitPrice
  ) {}

  public record UpdateStatusRequest(@NotBlank String status) {}

  public record OrderResponse(
    String id,
    String customerId,
    String customerName,
    String tenantId,
    OrderStatus status,
    BigDecimal totalAmount,
    Instant createdAt,
    Instant updatedAt,
    Instant paidAt,
    List<OrderItemResponse> items
  ) {
    public static OrderResponse from(CustomerOrder order) {
      return new OrderResponse(
        order.getId(),
        order.getCustomerId(),
        order.getCustomerName(),
        order.getTenantId(),
        order.getStatus(),
        order.getTotalAmount(),
        order.getCreatedAt(),
        order.getUpdatedAt(),
        order.getPaidAt(),
        order.getItems().stream().map(OrderItemResponse::from).toList()
      );
    }
  }

  public record OrderItemResponse(String sku, String productName, Integer quantity, BigDecimal unitPrice) {
    public static OrderItemResponse from(OrderLineItem item) {
      return new OrderItemResponse(item.getSku(), item.getProductName(), item.getQuantity(), item.getUnitPrice());
    }
  }

  public record DashboardMetricResponse(long ordersToday, long pendingPayments, long paidOrders, BigDecimal revenue) {}
}
