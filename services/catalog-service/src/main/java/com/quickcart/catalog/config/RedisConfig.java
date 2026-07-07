package com.quickcart.catalog.config;

import java.time.Duration;

import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.StringRedisSerializer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

@EnableCaching
@Configuration
public class RedisConfig {

	/*
	 * STUDY NOTE - Redis cache manager:
	 * @Cacheable, @CachePut, and @CacheEvict in ProductService use this bean.
	 * Redis stores temporary serialized product data with a TTL; MySQL remains the
	 * source of truth.
	 */

	// to access the redis caching using @annotation caching configuration. this
	// RedisCacheManager allows to use redis Caching annotation and Time to leave is
	// mentioned here
	// @Cacheable("products") caching products list
	// @CachePut(value = "product", key = "#result.sku") // for updating the product
	// in the cache if the product is updated.
	// @CacheEvict(value = "products", allEntries = true) to remove the cache if the
	// product is updated or removed
	/**
	 * Todo: More operations to updated the single product and remove the products
	 * List. in case of update product @Caching( put = {
	 * 
	 * @CachePut(value = "product", key = "#result.sku") }, evict = {
	 * @CacheEvict(value = "products", allEntries = true) } )
	 * 
	 *                   // if the product is deleted we need to remove the product
	 *                   from both the list and product @Caching( evict = {
	 * @CacheEvict(value = "products", allEntries = true),
	 * @CacheEvict(value = "product", key = "#sku") } )
	 * 
	 * 
	 * @param factory
	 * @return
	 */

	@Bean
	public RedisCacheManager cacheManager(RedisConnectionFactory factory) {
		ObjectMapper redisObjectMapper = new ObjectMapper();
		redisObjectMapper.registerModule(new JavaTimeModule());
		redisObjectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

		redisObjectMapper.activateDefaultTyping(
				redisObjectMapper.getPolymorphicTypeValidator(),
		        ObjectMapper.DefaultTyping.NON_FINAL
		);

		GenericJackson2JsonRedisSerializer serializer =
		        new GenericJackson2JsonRedisSerializer(redisObjectMapper);

		RedisCacheConfiguration config = RedisCacheConfiguration.defaultCacheConfig().entryTtl(Duration.ofMinutes(20))
				.serializeKeysWith(
						RedisSerializationContext.SerializationPair.fromSerializer(new StringRedisSerializer()))
				.serializeValuesWith(RedisSerializationContext.SerializationPair.fromSerializer(serializer))
				.disableCachingNullValues();

		return RedisCacheManager.builder(factory).cacheDefaults(config).build();
	}
}
