package com.quickcart.order.api;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
@RestController
@RequestMapping("/api/order")
public class HealthController {
  @GetMapping("/health") public Map<String,String> health() { return Map.of("service","order-service","status","UP"); }
}
