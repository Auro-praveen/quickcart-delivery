package com.quickcart.inventory.config;

import com.quickcart.inventory.dto.InventoryDtos.UpsertInventoryRequest;
import com.quickcart.inventory.service.InventoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@RequiredArgsConstructor
public class DemoInventorySeeder {
  private final InventoryService inventoryService;

  @Bean
  CommandLineRunner seedInventory() {
    return args -> {
      inventoryService.upsert(new UpsertInventoryRequest("KB-104", "Wireless Keyboard", 42, 8, 10, true));
      inventoryService.upsert(new UpsertInventoryRequest("USB-C-8", "USB-C Hub", 18, 3, 8, true));
      inventoryService.upsert(new UpsertInventoryRequest("BAG-22", "Travel Backpack", 9, 2, 5, true));
    };
  }
}
