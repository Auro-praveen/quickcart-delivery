package com.quickcart.inventory.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "inventory_items")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InventoryItem {
  @Id
  private String sku;

  @Column(nullable = false)
  private String productName;

  @Column(nullable = false)
  private Integer availableQuantity;

  @Column(nullable = false)
  private Integer reservedQuantity;

  @Column(nullable = false)
  private Integer reorderLevel;

  @Column(nullable = false)
  private boolean active;

  private Instant createdAt;
  private Instant updatedAt;

  public void reserve(int quantity) {
    if (availableQuantity < quantity) {
      throw new IllegalArgumentException("Insufficient inventory for " + sku);
    }
    availableQuantity -= quantity;
    reservedQuantity += quantity;
  }

  public void release(int quantity) {
    int releasable = Math.min(reservedQuantity, quantity);
    reservedQuantity -= releasable;
    availableQuantity += releasable;
  }

  @PrePersist
  void onCreate() {
    Instant now = Instant.now();
    createdAt = now;
    updatedAt = now;
  }

  @PreUpdate
  void onUpdate() {
    updatedAt = Instant.now();
  }
}
