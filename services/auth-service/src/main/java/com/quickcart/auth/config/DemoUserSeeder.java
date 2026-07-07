package com.quickcart.auth.config;

import com.quickcart.auth.service.UserAccountService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@RequiredArgsConstructor
public class DemoUserSeeder {
  private final UserAccountService userAccountService;

  @Bean
  CommandLineRunner seedUsers() {
    return args -> {
      userAccountService.createDemoUser("usr-admin", "admin@quickcart.dev", "Asha Admin", "quickcart", List.of("ADMIN"));
      userAccountService.createDemoUser("usr-manager", "manager@quickcart.dev", "Mira Store", "quickcart", List.of("STORE_MANAGER"));
      userAccountService.createDemoUser("usr-support", "support@quickcart.dev", "Dev Support", "quickcart", List.of("SUPPORT"));
      userAccountService.createDemoUser("usr-customer", "customer@quickcart.dev", "Ravi Customer", "quickcart", List.of("CUSTOMER"));
      userAccountService.createDemoUser("usr-delivery", "delivery@quickcart.dev", "Kiran Rider", "quickcart", List.of("DELIVERY_AGENT"));
    };
  }
}
