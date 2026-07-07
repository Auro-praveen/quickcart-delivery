package com.quickcart.catalog.config;

import com.quickcart.catalog.dto.ProductDtos.UpsertProductRequest;
import com.quickcart.catalog.service.ProductService;
import java.math.BigDecimal;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@RequiredArgsConstructor
public class DemoProductSeeder {
	private final ProductService productService;

	@Bean
	CommandLineRunner seedProducts() {
		return args -> {
			productService.upsert(new UpsertProductRequest("KB-104", "Wireless Keyboard", BigDecimal.valueOf(1299),
					"Accessories", "Compact wireless keyboard", true));
			productService.upsert(new UpsertProductRequest("USB-C-8", "USB-C Hub", BigDecimal.valueOf(1899),
					"Accessories", "8-in-1 USB-C hub", true));
			productService.upsert(new UpsertProductRequest("BAG-22", "Travel Backpack", BigDecimal.valueOf(2499),
					"Travel", "Water-resistant backpack", true));
		};
	}
}
