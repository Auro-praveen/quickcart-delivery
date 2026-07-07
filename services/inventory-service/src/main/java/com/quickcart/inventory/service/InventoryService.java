package com.quickcart.inventory.service;

import com.quickcart.inventory.domain.InventoryItem;
import com.quickcart.inventory.dto.InventoryDtos.UpsertInventoryRequest;
import com.quickcart.inventory.repository.InventoryRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class InventoryService {
  private final InventoryRepository repository;

  @Transactional(readOnly = true)
  public List<InventoryItem> activeItems() {
    return repository.findByActiveTrueOrderByProductNameAsc();
  }

  @Transactional(readOnly = true)
  public InventoryItem get(String sku) {
    return repository.findById(sku)
      .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Inventory item not found"));
  }

  @Transactional
  public InventoryItem upsert(UpsertInventoryRequest request) {
    InventoryItem item = repository.findById(request.sku()).orElseGet(() -> InventoryItem.builder()
      .sku(request.sku())
      .reservedQuantity(0)
      .active(true)
      .build());
    item.setProductName(request.productName());
    item.setAvailableQuantity(request.availableQuantity());
    item.setReservedQuantity(request.reservedQuantity() == null ? item.getReservedQuantity() : request.reservedQuantity());
    item.setReorderLevel(request.reorderLevel());
    item.setActive(request.active() == null || request.active());
    return repository.save(item);
  }

  @Transactional
  public InventoryItem receiveStock(String sku, int quantity) {
    InventoryItem item = get(sku);
    item.setAvailableQuantity(item.getAvailableQuantity() + quantity);
    return repository.save(item);
  }

  @Transactional
  public InventoryItem reserve(String sku, int quantity) {
    InventoryItem item = get(sku);
    item.reserve(quantity);
    return repository.save(item);
  }

  @Transactional
  public InventoryItem release(String sku, int quantity) {
    InventoryItem item = get(sku);
    item.release(quantity);
    return repository.save(item);
  }

  @Transactional
  public void deactivate(String sku) {
    InventoryItem item = get(sku);
    item.setActive(false);
    repository.save(item);
  }
}
