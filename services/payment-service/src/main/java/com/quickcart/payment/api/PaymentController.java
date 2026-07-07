package com.quickcart.payment.api;

import com.quickcart.payment.common.ApiResponse;
import com.quickcart.payment.dto.PaymentDtos.PaymentResponse;
import com.quickcart.payment.service.PaymentService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {
  private final PaymentService paymentService;

  @GetMapping
  public ApiResponse<List<PaymentResponse>> payments() {
    return ApiResponse.ok(paymentService.recentPayments().stream().map(PaymentResponse::from).toList());
  }

  @GetMapping("/{id}")
  public ApiResponse<PaymentResponse> payment(@PathVariable String id) {
    return ApiResponse.ok(PaymentResponse.from(paymentService.get(id)));
  }

  @PostMapping("/orders/{orderId}/success")
  public ApiResponse<PaymentResponse> markSuccess(@PathVariable String orderId) {
    return ApiResponse.ok(PaymentResponse.from(paymentService.markSuccess(orderId)));
  }

  @PostMapping("/orders/{orderId}/failed")
  public ApiResponse<PaymentResponse> markFailed(@PathVariable String orderId) {
    return ApiResponse.ok(PaymentResponse.from(paymentService.markFailed(orderId)));
  }
}
