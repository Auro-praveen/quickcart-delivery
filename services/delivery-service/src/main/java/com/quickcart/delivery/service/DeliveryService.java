package com.quickcart.delivery.service;

import com.quickcart.delivery.domain.DeliveryAssignment;
import com.quickcart.delivery.domain.DeliveryStatus;
import com.quickcart.delivery.dto.DeliveryDtos.AssignDeliveryRequest;
import com.quickcart.delivery.repository.DeliveryAssignmentRepository;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class DeliveryService {
  private final DeliveryAssignmentRepository repository;
  private final DeliveryEventPublisher events;

  @Transactional(readOnly = true)
  public List<DeliveryAssignment> recentDeliveries() {
    return repository.findTop20ByOrderByCreatedAtDesc();
  }

  @Transactional(readOnly = true)
  public DeliveryAssignment get(String id) {
    return repository.findById(id)
      .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Delivery not found"));
  }

  @Transactional
  public DeliveryAssignment assign(AssignDeliveryRequest request) {
    // This table references orderId instead of a foreign key because order-service owns its own database.
    DeliveryAssignment delivery = repository.findByOrderId(request.orderId()).orElseGet(() -> DeliveryAssignment.builder()
      .id("del-" + UUID.randomUUID())
      .orderId(request.orderId())
      .createdAt(Instant.now())
      .build());
    delivery.setCustomerId(request.customerId());
    delivery.setCustomerName(request.customerName());
    delivery.setDeliveryAddress(request.deliveryAddress());
    delivery.setAgentId(request.agentId());
    delivery.setAgentName(request.agentName());
    delivery.setAgentContactNumber(request.agentContactNumber());
    delivery.setStatus(DeliveryStatus.ASSIGNED);
    delivery.setAssignedAt(Instant.now());
    DeliveryAssignment saved = repository.save(delivery);
    events.publish("DELIVERY_ASSIGNED", saved);
    return saved;
  }

  @Transactional
  public DeliveryAssignment updateStatus(String id, DeliveryStatus status) {
    DeliveryAssignment delivery = get(id);
    delivery.setStatus(status);
    if (status == DeliveryStatus.PICKED_UP) {
      delivery.setPickedUpAt(Instant.now());
    }
    if (status == DeliveryStatus.DELIVERED) {
      delivery.setDeliveredAt(Instant.now());
    }
    DeliveryAssignment saved = repository.save(delivery);
    events.publish("DELIVERY_" + status.name(), saved);
    return saved;
  }

  @Transactional
  public DeliveryAssignment assignDemoAgentForPaidOrder(String orderId, String customerId) {
    return assign(new AssignDeliveryRequest(
      orderId,
      customerId,
      null,
      "Demo address from checkout snapshot",
      "agent-001",
      "Kiran Rider",
      "+91-90000-10001"
    ));
  }
}
