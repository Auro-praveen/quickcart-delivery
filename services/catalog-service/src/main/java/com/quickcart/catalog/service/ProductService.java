package com.quickcart.catalog.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.quickcart.catalog.domain.Product;
import com.quickcart.catalog.dto.ProductDtos.UpsertProductRequest;
import com.quickcart.catalog.repository.ProductRepository;
import java.time.Duration;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductService {
	private static final String PRODUCT_CACHE_KEY = "catalog:products:home";
	private static final String PRODUCT_BY_SKU_CACHE_PREFIX = "catalog:products:sku:";
	private static final Duration PRODUCT_CACHE_TTL = Duration.ofMinutes(10);
	private static final TypeReference<List<Product>> PRODUCT_LIST_TYPE = new TypeReference<>() {
	};

	private final ProductRepository repository;
	private final StringRedisTemplate redis;
	private final ObjectMapper objectMapper;

	
	
	
	// Commented are the cached product using StringRedisTemplate

	@Transactional(readOnly = true)
	/*
	 * STUDY NOTE - product list caching:
	 * The active product list is a good Redis candidate because the customer home
	 * page reads it often. Cache invalidation happens when products are updated or
	 * deactivated.
	 */
	
	
	/**
	 * It stores as catalog:product::home [product1, product2, product 3]
	 * when evict using key like 
	 * @CacheEvict(value = "catalog:product", key: "'home'") })
	 * catalog:product::home gets deleted and all the data within it. 
	 * 
	 * suppose we have like
	 * catalog:product::home [product1, product2, product 3, product 4]
	 * catalog:product::electronics [electronics 1, electronics 2]
	 * catalog:product::cloths [cloth 1, cloth 2]
	 * 
	 * @CacheEvict(value = "catalog:product", allEntries = true) })
	 * using allEntries gonna delete all the above entries with the key catalog:product.
	 * 
	 * in caching term catalog:product -> cache name
	 * home -> cache key
	 * 
	 * catalog:product::home -> redis key
	 * 
	 * @return
	 */
	
	
	@Cacheable(value = "catalog:products", key = "'home'")	
	public List<Product> activeProducts() {

//    List<Product> cachedProducts = readListFromCache(PRODUCT_CACHE_KEY);
//    log.info("data from redis : - {}", cachedProducts);
//    if (cachedProducts != null) { 
//      return cachedProducts;
//    }

		log.info("not a cached product");

		List<Product> products = repository.findByActiveTrueOrderByNameAsc();
//    writeCache(PRODUCT_CACHE_KEY, products);
//    products.forEach(this::cacheProduct);		// its like product.forEach((product) => cacheProduct(product))	// to update every single product

		log.info("products : {} ", products);
		return products;
	}
	

	@Transactional(readOnly = true)
	@Cacheable(value = "product", key = "#sku")
	public Product get(String sku) {
//    Product cachedProduct = readProductFromCache(productCacheKey(sku));
//    if (cachedProduct != null) {
//      return cachedProduct;
//    }

		Product product = repository.findById(sku)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));
//    cacheProduct(product);
		return product;
	}

	
	// evict deletes the item from the list or with key and value deletes the key-value pair, allEntries = true is necessory if to remove all the entries. best way
	@Transactional
	@Caching(put = { @CachePut(value = "product", key = "#result.sku") }, evict = {
			@CacheEvict(value = "catalog:products", allEntries = true) })
	public Product upsert(UpsertProductRequest request) {
		log.info("before updating request : {} ", request.sku());
		Product product = repository.findById(request.sku())
				.orElseGet(() -> Product.builder().sku(request.sku()).active(true).build());
		
		log.info("after updating request : {} ", product.getSku());
		
		product.setName(request.name());
		product.setPrice(request.price());
		product.setCategory(request.category());
		product.setDescription(request.description());
		product.setActive(request.active() == null || request.active());
		log.info("smoothly updated till here");
		Product savedProduct = repository.saveAndFlush(product);
		log.info("if not printed  saveAndFlush is the error");
//		cacheProduct(savedProduct);
//		updateActiveProductListCache(savedProduct);
		return savedProduct;
	}

	@Transactional
	@Caching(put = { @CachePut(value = "product", key = "#result.sku") }, evict = {
			@CacheEvict(value = "catalog:products", allEntries = true) })
	public Product create(UpsertProductRequest request) {
		if (repository.existsById(request.sku())) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Product already exists");
		}
		Product product = Product.builder().sku(request.sku()).active(request.active() == null || request.active()).build();
		applyProductRequest(product, request);
		return repository.saveAndFlush(product);
	}

	@Transactional
	@Caching(put = { @CachePut(value = "product", key = "#result.sku") }, evict = {
			@CacheEvict(value = "catalog:products", allEntries = true) })
	public Product update(String sku, UpsertProductRequest request) {
		Product product = repository.findById(sku)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));
		applyProductRequest(product, request);
		return repository.saveAndFlush(product);
	}

	@Transactional
	@Caching(evict = { @CacheEvict(value = "product", key = "#sku"),
			@CacheEvict(value = "catalog:products", allEntries = true) })
	public void deactivate(String sku) {
		Product product = get(sku);
		product.setActive(false);
		Product savedProduct = repository.saveAndFlush(product);
		deleteProductCache(savedProduct.getSku());
		updateActiveProductListCache(savedProduct);
	}

	@Transactional
	@Caching(evict = { @CacheEvict(value = "product", key = "#sku"),
			@CacheEvict(value = "catalog:products", allEntries = true) })
	public void activate(String sku) {
		Product product = get(sku);
		product.setActive(true);
		repository.saveAndFlush(product);
	}

	@Transactional
	@Caching(evict = { @CacheEvict(value = "product", key = "#sku"),
			@CacheEvict(value = "catalog:products", allEntries = true) })
	public void delete(String sku) {
		if (!repository.existsById(sku)) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found");
		}
		repository.deleteById(sku);
	}

	@CacheEvict(value = "catalog:products", allEntries = true)
	public void evictCache() {
		deleteCache(PRODUCT_CACHE_KEY);
	}

	private void applyProductRequest(Product product, UpsertProductRequest request) {
		product.setName(request.name());
		product.setPrice(request.price());
		product.setCategory(request.category());
		product.setDescription(request.description());
		product.setActive(request.active() == null || request.active());
	}

	private void cacheProduct(Product product) {
		writeCache(productCacheKey(product.getSku()), product);
	}

	private void deleteProductCache(String sku) {
		deleteCache(productCacheKey(sku));
	}

	private String productCacheKey(String sku) {
		return PRODUCT_BY_SKU_CACHE_PREFIX + sku;
	}

	private void updateActiveProductListCache(Product savedProduct) {
		List<Product> cachedProducts = readListFromCache(PRODUCT_CACHE_KEY);
		if (cachedProducts == null) {
			return;
		}

		List<Product> updatedProducts = cachedProducts.stream()
				.filter(product -> !product.getSku().equals(savedProduct.getSku())).toList();
		if (savedProduct.isActive()) {
			updatedProducts = new java.util.ArrayList<>(updatedProducts);
			updatedProducts.add(savedProduct);
			updatedProducts.sort(java.util.Comparator.comparing(Product::getName, String.CASE_INSENSITIVE_ORDER));
		}
		writeCache(PRODUCT_CACHE_KEY, updatedProducts);
	}

	private List<Product> readListFromCache(String key) {
		String cachedJson = readCache(key);
		if (cachedJson == null) {
			return null;
		}

		try {
			return objectMapper.readValue(cachedJson, PRODUCT_LIST_TYPE);
		} catch (Exception ex) {
			log.warn("Invalid Redis cache value for key {}", key, ex);
			deleteCache(key);
			return null;
		}
	}

	private Product readProductFromCache(String key) {
		String cachedJson = readCache(key);
		if (cachedJson == null) {
			return null;
		}

		try {
			return objectMapper.readValue(cachedJson, Product.class);
		} catch (Exception ex) {
			log.warn("Invalid Redis cache value for key {}", key, ex);
			deleteCache(key);
			return null;
		}
	}

	private String readCache(String key) {
		try {
			return redis.opsForValue().get(key);
		} catch (Exception ex) {
			log.warn("Unable to read Redis cache value for key {}", key, ex);
			return null;
		}
	}

	private void writeCache(String key, Object value) {
		try {
			redis.opsForValue().set(key, objectMapper.writeValueAsString(value), PRODUCT_CACHE_TTL);
		} catch (Exception ex) {
			log.warn("Unable to write Redis cache value for key {}", key, ex);
		}
	}

	private void deleteCache(String key) {
		try {
			redis.delete(key);
		} catch (Exception ex) {
			log.warn("Unable to delete Redis cache value for key {}", key, ex);
		}
	}
}
