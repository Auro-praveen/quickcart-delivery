package com.quickcart.gateway.config;

import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.ResponseErrorHandler;
import org.springframework.web.client.RestTemplate;

/** Resolves http://service-name gateway targets through Eureka. */
@Configuration
public class LoadBalancerConfig {
  /*
   * STUDY NOTE - Eureka service-name resolution:
   * @LoadBalanced teaches RestTemplate to resolve URLs like http://order-service
   * through the Eureka registry instead of treating them as normal DNS names.
   */
  @Bean
  @LoadBalanced
  RestTemplate loadBalancedRestTemplate(RestTemplateBuilder builder) {
    return builder.errorHandler(new PassThroughErrorHandler()).build();
  }

  private static class PassThroughErrorHandler implements ResponseErrorHandler {
    @Override public boolean hasError(org.springframework.http.client.ClientHttpResponse response) { return false; }
    @Override public void handleError(org.springframework.http.client.ClientHttpResponse response) { }
  }
}
