package com.quickcart.auth.api;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import com.quickcart.common.client.user.UserServiceClient;
import com.quickcart.common.model.user.UserDto;

import lombok.extern.slf4j.Slf4j;

import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/auth")
public class HealthController {
	
	@Autowired
	private UserServiceClient userServiceClient;
	
	@GetMapping("/health")
	public Map<String, String> health() {
		
//		User
		return Map.of("service", "auth-service", "status", "UP");
	}
	
	@GetMapping("/user")
	public UserDto getUser() {
		System.out.println("within auth-service got the request to the user and calling user service");
		UserDto deto = userServiceClient.getUser();
		log.info("user dto {} ", deto);
		return deto;
	}
}
