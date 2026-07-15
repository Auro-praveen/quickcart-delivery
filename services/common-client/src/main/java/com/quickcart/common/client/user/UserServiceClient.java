package com.quickcart.common.client.user;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

import com.quickcart.common.model.user.UserDto;

@FeignClient(name = "user-service")
public interface UserServiceClient {
	

	@GetMapping("/api/user")
	UserDto getUser();
}
