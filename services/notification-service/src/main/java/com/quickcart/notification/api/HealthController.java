package com.quickcart.notification.api;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
@RestController
@RequestMapping("/api/notification")
public class HealthController {
  @GetMapping("/health") public Map<String,String> health() { return Map.of("service","notification-service","status","UP"); }
}
