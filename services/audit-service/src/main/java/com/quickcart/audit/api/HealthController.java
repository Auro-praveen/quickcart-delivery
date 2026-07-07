package com.quickcart.audit.api;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
@RestController
@RequestMapping("/api/audit")
public class HealthController {
  @GetMapping("/health") public Map<String,String> health() { return Map.of("service","audit-service","status","UP"); }
}
