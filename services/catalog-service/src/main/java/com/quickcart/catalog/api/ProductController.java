package com.quickcart.catalog.api;

import com.quickcart.catalog.common.ApiResponse;
import com.quickcart.catalog.dto.ProductDtos.ProductResponse;
import com.quickcart.catalog.dto.ProductDtos.UpsertProductRequest;
import com.quickcart.catalog.service.ProductService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/catalog/products")
@RequiredArgsConstructor
public class ProductController {
	private final ProductService productService;

	@GetMapping
	public ApiResponse<List<ProductResponse>> products() {
		log.info("got the request : - - - - - - - - - ");
		return ApiResponse.ok(productService.activeProducts().stream().map(ProductResponse::from).toList());
	}

	@GetMapping("/{sku}")
	public ApiResponse<ProductResponse> product(@PathVariable String sku) {
		return ApiResponse.ok(ProductResponse.from(productService.get(sku)));
	}

	@PostMapping
	public ApiResponse<ProductResponse> create(@Valid @RequestBody UpsertProductRequest request) {
		return ApiResponse.ok(ProductResponse.from(productService.create(request)));
	}

	@PutMapping("/{sku}")
	public ApiResponse<ProductResponse> upsert(@PathVariable String sku,
			@Valid @RequestBody UpsertProductRequest request) {
		return ApiResponse.ok(ProductResponse.from(productService.update(sku, new UpsertProductRequest(sku, request.name(),
				request.price(), request.category(), request.description(), request.active()))));
	}

	@PatchMapping("/{sku}/activate")
	public ApiResponse<String> activate(@PathVariable String sku) {
		productService.activate(sku);
		return ApiResponse.ok("Product activated");
	}

	@PatchMapping("/{sku}/deactivate")
	public ApiResponse<String> deactivateProduct(@PathVariable String sku) {
		productService.deactivate(sku);
		return ApiResponse.ok("Product deactivated");
	}

	@DeleteMapping("/{sku}")
	public ApiResponse<String> delete(@PathVariable String sku) {
		productService.delete(sku);
		return ApiResponse.ok("Product deleted");
	}

	@PostMapping("/evict-cache")
	public ApiResponse<String> evict() {
		productService.evictCache();
		return ApiResponse.ok("Product cache evicted after product update");
	}
}
