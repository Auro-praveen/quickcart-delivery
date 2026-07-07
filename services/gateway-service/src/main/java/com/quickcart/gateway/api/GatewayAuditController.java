package com.quickcart.gateway.api;

import com.quickcart.gateway.common.ApiResponse;
import com.quickcart.gateway.domain.GatewayAuditLog;
import com.quickcart.gateway.repository.GatewayAuditLogRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/gateway/audit")
@RequiredArgsConstructor
public class GatewayAuditController {
  private final GatewayAuditLogRepository repository;

  @GetMapping
  public ApiResponse<List<GatewayAuditLog>> auditLogs() {
    return ApiResponse.ok(repository.findAll());
  }
}
