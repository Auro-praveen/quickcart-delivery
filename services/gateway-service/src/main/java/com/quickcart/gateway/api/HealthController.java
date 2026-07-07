package com.quickcart.gateway.api;

import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/gateway")
public class HealthController {
	@GetMapping("/health")
	public Map<String, String> health() {
		return Map.of("service", "gateway-service", "status", "UP");
	}
}
