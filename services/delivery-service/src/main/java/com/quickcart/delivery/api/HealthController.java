package com.quickcart.delivery.api;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
@RestController
@RequestMapping("/api/delivery")
public class HealthController {
  @GetMapping("/health") public Map<String,String> health() { return Map.of("service","delivery-service","status","UP"); }
}
