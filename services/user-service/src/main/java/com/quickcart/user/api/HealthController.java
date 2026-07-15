package com.quickcart.user.api;

import org.springframework.web.bind.annotation.*;

import com.quickcart.common.model.user.UserDto;

import java.util.Map;

@RestController
@RequestMapping("/api/user")
public class HealthController {
	@GetMapping("/health")
	public Map<String, String> health() {
		return Map.of("service", "user-service", "status", "UP");
	}
	
	
	
	@GetMapping
	public UserDto getUser() {
		
		System.out.println("within user service -- got request");
		return UserDto.builder()
				.id(000001)
				.name("john")
				.mail("john@gmail.com")
				.build();
	}
	
	
	
	
}
