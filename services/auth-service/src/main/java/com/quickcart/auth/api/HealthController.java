package com.quickcart.auth.api;

import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class HealthController {
	@GetMapping("/health")
	public Map<String, String> health() {
		return Map.of("service", "auth-service", "status", "UP");
	}
}
