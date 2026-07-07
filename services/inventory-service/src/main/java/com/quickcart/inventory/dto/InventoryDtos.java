package com.quickcart.inventory.dto;

import com.quickcart.inventory.domain.InventoryItem;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import java.time.Instant;

public final class InventoryDtos {
  private InventoryDtos() {}

  public record UpsertInventoryRequest(
    @NotBlank String sku,
    @NotBlank String productName,
    @Min(0) Integer availableQuantity,
    @Min(0) Integer reservedQuantity,
    @Min(0) Integer reorderLevel,
    Boolean active
  ) {}

  public record AdjustInventoryRequest(@Min(1) int quantity) {}

  public record InventoryResponse(
    String sku,
    String productName,
    Integer availableQuantity,
    Integer reservedQuantity,
    Integer reorderLevel,
    boolean active,
    boolean lowStock,
    Instant createdAt,
    Instant updatedAt
  ) {
    public static InventoryResponse from(InventoryItem item) {
      return new InventoryResponse(
        item.getSku(),
        item.getProductName(),
        item.getAvailableQuantity(),
        item.getReservedQuantity(),
        item.getReorderLevel(),
        item.isActive(),
        item.getAvailableQuantity() <= item.getReorderLevel(),
        item.getCreatedAt(),
        item.getUpdatedAt()
      );
    }
  }
}
