package com.quickcart.order.api;

import com.quickcart.order.common.ApiResponse;
import com.quickcart.order.domain.OrderStatus;
import com.quickcart.order.dto.OrderDtos.CreateOrderRequest;
import com.quickcart.order.dto.OrderDtos.DashboardMetricResponse;
import com.quickcart.order.dto.OrderDtos.OrderResponse;
import com.quickcart.order.dto.OrderDtos.UpdateStatusRequest;
import com.quickcart.order.service.OrderService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {
  private final OrderService orderService;

  @GetMapping
  public ApiResponse<List<OrderResponse>> orders() {
    return ApiResponse.ok(orderService.recentOrders().stream().map(OrderResponse::from).toList());
  }

  @GetMapping("/{id}")
  public ApiResponse<OrderResponse> order(@PathVariable String id) {
    return ApiResponse.ok(OrderResponse.from(orderService.getOrder(id)));
  }

  @PostMapping
  public ApiResponse<OrderResponse> createOrder(@Valid @RequestBody CreateOrderRequest request) {
    return ApiResponse.ok(OrderResponse.from(orderService.createOrder(request)));
  }

  @PatchMapping("/{id}/status")
  public ApiResponse<OrderResponse> updateStatus(@PathVariable String id, @Valid @RequestBody UpdateStatusRequest request) {
    return ApiResponse.ok(OrderResponse.from(orderService.updateStatus(id, OrderStatus.valueOf(request.status()))));
  }

  @DeleteMapping("/{id}")
  public ApiResponse<String> cancel(@PathVariable String id) {
    orderService.cancel(id);
    return ApiResponse.ok("Order cancelled");
  }

  @GetMapping("/dashboard")
  public ApiResponse<DashboardMetricResponse> dashboard() {
    return ApiResponse.ok(orderService.dashboardMetrics());
  }
}
