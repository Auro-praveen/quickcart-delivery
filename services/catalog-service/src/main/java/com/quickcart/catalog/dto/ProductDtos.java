package com.quickcart.catalog.dto;

import com.quickcart.catalog.domain.Product;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import java.math.BigDecimal;
import java.time.Instant;

public final class ProductDtos {
  private ProductDtos() {}

  public record UpsertProductRequest(
    @NotBlank String sku,
    @NotBlank String name,
    @DecimalMin("0.01") BigDecimal price,
    String category,
    String description,
    Boolean active
  ) {}

  public record ProductResponse(
    String sku,
    String name,
    BigDecimal price,
    String category,
    String description,
    boolean active,
    Instant createdAt,
    Instant updatedAt
  ) {
    public static ProductResponse from(Product product) {
      return new ProductResponse(
        product.getSku(),
        product.getName(),
        product.getPrice(),
        product.getCategory(),
        product.getDescription(),
        product.isActive(),
        product.getCreatedAt(),
        product.getUpdatedAt()
      );
    }
  }
}
