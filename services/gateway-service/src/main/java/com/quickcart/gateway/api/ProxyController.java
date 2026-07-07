package com.quickcart.gateway.api;

import jakarta.servlet.http.HttpServletRequest;
import com.quickcart.gateway.service.GatewayAuditService;

import java.net.URI;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StreamUtils;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

@RestController
public class ProxyController {
  private static final List<String> HOP_BY_HOP_HEADERS = List.of(
    HttpHeaders.HOST,
    HttpHeaders.CONTENT_LENGTH,
    HttpHeaders.TRANSFER_ENCODING,
    HttpHeaders.CONNECTION,
    "X-Encrypted"
  );
  private static final List<String> RESPONSE_HEADERS_MANAGED_BY_GATEWAY = List.of(
    HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN,
    HttpHeaders.ACCESS_CONTROL_ALLOW_CREDENTIALS,
    HttpHeaders.ACCESS_CONTROL_ALLOW_HEADERS,
    HttpHeaders.ACCESS_CONTROL_ALLOW_METHODS,
    HttpHeaders.ACCESS_CONTROL_EXPOSE_HEADERS,
    HttpHeaders.ACCESS_CONTROL_MAX_AGE
  );

  private final RestTemplate restTemplate;
  private final Map<String, String> routes;
  private final GatewayAuditService auditService;

  public ProxyController(
      RestTemplate restTemplate,
      @Value("${gateway.routes.auth}") String authUrl,
      @Value("${gateway.routes.users}") String usersUrl,
      @Value("${gateway.routes.catalog}") String catalogUrl,
      @Value("${gateway.routes.orders}") String ordersUrl,
      @Value("${gateway.routes.inventory}") String inventoryUrl,
      @Value("${gateway.routes.payments}") String paymentsUrl,
      @Value("${gateway.routes.notifications}") String notificationsUrl,
      @Value("${gateway.routes.delivery}") String deliveryUrl,
      @Value("${gateway.routes.analytics}") String analyticsUrl,
      @Value("${gateway.routes.audit}") String auditUrl,
      GatewayAuditService auditService) {
    this.restTemplate = restTemplate;
    this.auditService = auditService;
    this.routes = Map.of(
      "auth", authUrl,
      "users", usersUrl,
      "catalog", catalogUrl,
      "orders", ordersUrl,
      "inventory", inventoryUrl,
      "payments", paymentsUrl,
      "notifications", notificationsUrl,
      "delivery", deliveryUrl,
      "analytics", analyticsUrl,
      "audit", auditUrl
    );
  }

  /*
   * STUDY NOTE - gateway request forwarding:
   * Browser requests enter as /api/{service}/... (for example /api/orders).
   * The gateway picks the route from application.yml, copies safe headers/body,
   * sends the request through RestTemplate, then returns the downstream status,
   * safe headers, and body back to the original client. CORS response headers are
   * intentionally not copied from downstream services because Spring Security CORS
   * on the gateway already writes them. Copying both creates browser errors like:
   * Access-Control-Allow-Origin: http://localhost:5175, http://localhost:5175.
   */
  @RequestMapping("/api/{service}/**")
  public ResponseEntity<byte[]> proxy(HttpServletRequest request) throws Exception {
    long startedAt = System.currentTimeMillis();
    String service = request.getRequestURI().split("/")[2];
    String targetBaseUrl = routes.get(service);
    if (targetBaseUrl == null) {
      return ResponseEntity.notFound().build();
    }

    URI targetUri = UriComponentsBuilder.fromHttpUrl(targetBaseUrl)
      .path(request.getRequestURI())
      .query(request.getQueryString())
      .build(true)
      .toUri();

    HttpHeaders headers = new HttpHeaders();
    request.getHeaderNames().asIterator().forEachRemaining(name -> {
      if (!containsHeader(HOP_BY_HOP_HEADERS, name)) {
        headers.put(name, java.util.Collections.list(request.getHeaders(name)));
      }
    });
    headers.add("X-Gateway-Service", "quickcart-gateway");

    byte[] body = StreamUtils.copyToByteArray(request.getInputStream());
    ResponseEntity<byte[]> response = restTemplate.exchange(
      targetUri,
      HttpMethod.valueOf(request.getMethod()),
      new HttpEntity<>(body, headers),
      byte[].class
    );

    HttpHeaders responseHeaders = new HttpHeaders();
    response.getHeaders().forEach((name, values) -> {
      if (!containsHeader(HOP_BY_HOP_HEADERS, name) && !containsHeader(RESPONSE_HEADERS_MANAGED_BY_GATEWAY, name)) {
        responseHeaders.put(name, values);
      }
    });
    auditService.record(request, service, response.getStatusCode().value(), System.currentTimeMillis() - startedAt);
    return new ResponseEntity<>(response.getBody(), responseHeaders, response.getStatusCode());
  }

  private boolean containsHeader(List<String> headers, String candidate) {
    return headers.stream().anyMatch(header -> header.equalsIgnoreCase(candidate));
  }
}
