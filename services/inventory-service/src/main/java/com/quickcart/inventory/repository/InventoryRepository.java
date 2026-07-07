package com.quickcart.inventory.repository;

import com.quickcart.inventory.domain.InventoryItem;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InventoryRepository extends JpaRepository<InventoryItem, String> {
  List<InventoryItem> findByActiveTrueOrderByProductNameAsc();
}
