package com.quickcart.catalog.api;

import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/catalog")
public class HealthController {
	@GetMapping("/health")
	public Map<String, String> health() {
		return Map.of("service", "catalog-service", "status", "UP");
	}
}
