package com.quickcart.gateway.service;

import com.quickcart.gateway.domain.GatewayAuditLog;
import com.quickcart.gateway.repository.GatewayAuditLogRepository;
import jakarta.servlet.http.HttpServletRequest;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class GatewayAuditService {
  private final GatewayAuditLogRepository repository;

  public void record(HttpServletRequest request, String serviceName, int statusCode, long durationMs) {
    Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
    System.out.println("user name is :-- "+String.valueOf(authentication.getPrincipal()));
    String subject = authentication == null ? "anonymous" : String.valueOf(authentication.getPrincipal());
    // Gateway DB is useful for edge audit data. It should not store business entities owned by other services.
    repository.save(GatewayAuditLog.builder()
      .id("gw-" + UUID.randomUUID())
      .serviceName(serviceName)
      .method(request.getMethod())
      .path(request.getRequestURI())
      .statusCode(statusCode)
      .subject(subject)
      .clientIp(request.getRemoteAddr())
      .durationMs(durationMs)
      .build());
  }
}
