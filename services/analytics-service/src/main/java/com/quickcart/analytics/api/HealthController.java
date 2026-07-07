package com.quickcart.analytics.api;

import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/analytics")
public class HealthController {
	@GetMapping("/health")
	public Map<String, String> health() {
		return Map.of("service", "analytics-service", "status", "UP");
	}
}
