package com.quickcart.payment.api;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
@RestController
@RequestMapping("/api/payment")
public class HealthController {
  @GetMapping("/health") public Map<String,String> health() { return Map.of("service","payment-service","status","UP"); }
}
