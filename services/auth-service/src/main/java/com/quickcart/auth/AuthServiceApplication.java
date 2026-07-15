package com.quickcart.auth;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

//import com.quickcart.common.client.user.UserServiceClient;

@SpringBootApplication
//@EnableFeignClients(basePackageClasses = UserServiceClient.class)
@EnableFeignClients(basePackages = "com.quickcart.common.client.user")
public class AuthServiceApplication {
	public static void main(String[] args) {
		SpringApplication.run(AuthServiceApplication.class, args);
	}
}
