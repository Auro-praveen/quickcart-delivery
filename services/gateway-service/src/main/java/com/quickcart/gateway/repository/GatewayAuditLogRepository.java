package com.quickcart.gateway.repository;

import com.quickcart.gateway.domain.GatewayAuditLog;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GatewayAuditLogRepository extends JpaRepository<GatewayAuditLog, String> {
}
