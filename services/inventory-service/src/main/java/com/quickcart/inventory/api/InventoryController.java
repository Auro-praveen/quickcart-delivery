package com.quickcart.inventory.api;

import com.quickcart.inventory.common.ApiResponse;
import com.quickcart.inventory.dto.InventoryDtos.AdjustInventoryRequest;
import com.quickcart.inventory.dto.InventoryDtos.InventoryResponse;
import com.quickcart.inventory.dto.InventoryDtos.UpsertInventoryRequest;
import com.quickcart.inventory.service.InventoryService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/inventory")
@RequiredArgsConstructor
public class InventoryController {
  private final InventoryService inventoryService;

  @GetMapping
  public ApiResponse<List<InventoryResponse>> items() {
    return ApiResponse.ok(inventoryService.activeItems().stream().map(InventoryResponse::from).toList());
  }

  @GetMapping("/{sku}")
  public ApiResponse<InventoryResponse> item(@PathVariable String sku) {
    return ApiResponse.ok(InventoryResponse.from(inventoryService.get(sku)));
  }

  @PutMapping("/{sku}")
  public ApiResponse<InventoryResponse> upsert(@PathVariable String sku, @Valid @RequestBody UpsertInventoryRequest request) {
    return ApiResponse.ok(InventoryResponse.from(inventoryService.upsert(new UpsertInventoryRequest(
      sku,
      request.productName(),
      request.availableQuantity(),
      request.reservedQuantity(),
      request.reorderLevel(),
      request.active()
    ))));
  }

  @PostMapping("/{sku}/receive")
  public ApiResponse<InventoryResponse> receive(@PathVariable String sku, @Valid @RequestBody AdjustInventoryRequest request) {
    return ApiResponse.ok(InventoryResponse.from(inventoryService.receiveStock(sku, request.quantity())));
  }

  @PostMapping("/{sku}/reserve")
  public ApiResponse<InventoryResponse> reserve(@PathVariable String sku, @Valid @RequestBody AdjustInventoryRequest request) {
    return ApiResponse.ok(InventoryResponse.from(inventoryService.reserve(sku, request.quantity())));
  }

  @PostMapping("/{sku}/release")
  public ApiResponse<InventoryResponse> release(@PathVariable String sku, @Valid @RequestBody AdjustInventoryRequest request) {
    return ApiResponse.ok(InventoryResponse.from(inventoryService.release(sku, request.quantity())));
  }

  @DeleteMapping("/{sku}")
  public ApiResponse<String> deactivate(@PathVariable String sku) {
    inventoryService.deactivate(sku);
    return ApiResponse.ok("Inventory item deactivated");
  }
}
