package com.quickcart.inventory.api;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
@RestController
@RequestMapping("/api/inventory")
public class HealthController {
  @GetMapping("/health") public Map<String,String> health() { return Map.of("service","inventory-service","status","UP"); }
}
