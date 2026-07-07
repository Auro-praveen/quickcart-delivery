package com.quickcart.delivery.api;

import com.quickcart.delivery.common.ApiResponse;
import com.quickcart.delivery.domain.DeliveryStatus;
import com.quickcart.delivery.dto.DeliveryDtos.AssignDeliveryRequest;
import com.quickcart.delivery.dto.DeliveryDtos.DeliveryResponse;
import com.quickcart.delivery.dto.DeliveryDtos.UpdateDeliveryStatusRequest;
import com.quickcart.delivery.service.DeliveryService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/delivery/assignments")
@RequiredArgsConstructor
public class DeliveryController {
  private final DeliveryService deliveryService;

  @GetMapping
  public ApiResponse<List<DeliveryResponse>> deliveries() {
    return ApiResponse.ok(deliveryService.recentDeliveries().stream().map(DeliveryResponse::from).toList());
  }

  @GetMapping("/{id}")
  public ApiResponse<DeliveryResponse> delivery(@PathVariable String id) {
    return ApiResponse.ok(DeliveryResponse.from(deliveryService.get(id)));
  }

  @PostMapping
  public ApiResponse<DeliveryResponse> assign(@Valid @RequestBody AssignDeliveryRequest request) {
    return ApiResponse.ok(DeliveryResponse.from(deliveryService.assign(request)));
  }

  @PatchMapping("/{id}/status")
  public ApiResponse<DeliveryResponse> updateStatus(@PathVariable String id, @Valid @RequestBody UpdateDeliveryStatusRequest request) {
    return ApiResponse.ok(DeliveryResponse.from(deliveryService.updateStatus(id, DeliveryStatus.valueOf(request.status()))));
  }
}
