package com.quickcart.order.service;

import com.quickcart.order.domain.CustomerOrder;
import com.quickcart.order.domain.OrderLineItem;
import com.quickcart.order.domain.OrderStatus;
import com.quickcart.order.dto.OrderDtos.CreateOrderRequest;
import com.quickcart.order.dto.OrderDtos.DashboardMetricResponse;
import com.quickcart.order.repository.CustomerOrderRepository;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;


@Slf4j
@Service
@RequiredArgsConstructor
public class OrderService {
  private final CustomerOrderRepository repository;
  private final OrderEventPublisher events;

  @Transactional(readOnly = true)
  public List<CustomerOrder> recentOrders() {
    return repository.findTop20ByOrderByCreatedAtDesc();
  }

  @Transactional(readOnly = true)
  public CustomerOrder getOrder(String id) {
    return repository.findById(id)
      .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found"));
  }

  @Transactional
  /*
   * STUDY NOTE - order creation transaction:
   * The order is saved first, then ORDER_CREATED is published. In production you
   * would study the outbox pattern here so DB commit and Kafka publish cannot
   * drift apart.
   */
  public CustomerOrder createOrder(CreateOrderRequest request) {
    CustomerOrder order = CustomerOrder.builder()
      .id("ord-" + UUID.randomUUID())
      .customerId(request.customerId())
      .customerName(request.customerName())
      .tenantId(request.tenantId() == null ? "quickcart" : request.tenantId())
      .status(OrderStatus.PENDING_PAYMENT)
      .totalAmount(BigDecimal.ZERO)
      .build();

    request.items().forEach(item -> order.addItem(OrderLineItem.builder()
      .sku(item.sku())
      .productName(item.productName())
      .quantity(item.quantity())
      .unitPrice(item.unitPrice())
      .build()));

    order.setTotalAmount(order.getItems().stream()
      .map(item -> item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
      .reduce(BigDecimal.ZERO, BigDecimal::add));

    CustomerOrder saved = repository.save(order);
    events.publish("ORDER_CREATED", saved);
    
    log.info("kafka event produced, topic - ORDER_CREATED : {}", saved);
    
    return saved;
  }

  @Transactional
  public CustomerOrder updateStatus(String id, OrderStatus status) {
    CustomerOrder order = getOrder(id);
    order.setStatus(status);
    if (status == OrderStatus.PAID) {
      order.setPaidAt(Instant.now());
      events.publish("PAYMENT_SUCCESS", order);
    } else if (status == OrderStatus.PAYMENT_FAILED) {
      events.publish("PAYMENT_FAILED", order);
    } else {
      events.publish("ORDER_STATUS_CHANGED", order);
    }
    log.info("kafka event produced for payment : {}", order);
    return repository.save(order);
  }

  @Transactional
  public void cancel(String id) {
    CustomerOrder order = updateStatus(id, OrderStatus.CANCELLED);
    events.publish("ORDER_CANCELLED", order);
    log.info("kafka event produced for payment cancelled topic - ORDER_CANCELLED : {}", order);
  }

  @Transactional(readOnly = true)
  public DashboardMetricResponse dashboardMetrics() {
    Instant startOfDay = LocalDate.now(ZoneOffset.UTC).atStartOfDay().toInstant(ZoneOffset.UTC);
    BigDecimal revenue = repository.findAll().stream()
      .filter(order -> order.getStatus() == OrderStatus.PAID)
      .map(CustomerOrder::getTotalAmount)
      .reduce(BigDecimal.ZERO, BigDecimal::add);
    return new DashboardMetricResponse(
      repository.countByCreatedAtAfter(startOfDay),
      repository.countByStatus(OrderStatus.PENDING_PAYMENT),
      repository.countByStatus(OrderStatus.PAID),
      revenue
    );
  }
  
}
