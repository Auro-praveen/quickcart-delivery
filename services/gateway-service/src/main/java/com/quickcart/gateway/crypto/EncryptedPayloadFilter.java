package com.quickcart.gateway.crypto;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingResponseWrapper;

@Component
public class EncryptedPayloadFilter extends OncePerRequestFilter {
  private static final String ENCRYPTED_HEADER = "X-Encrypted";

  private final CryptoService cryptoService;
  private final ObjectMapper objectMapper;

  public EncryptedPayloadFilter(CryptoService cryptoService, ObjectMapper objectMapper) {
    this.cryptoService = cryptoService;
    this.objectMapper = objectMapper;
  }

  @Override
  /*
   * STUDY NOTE - where request decrypt/response encrypt happens:
   * The React UI encrypts request bodies and sends X-Encrypted=true. This filter
   * runs before ProxyController, replaces the encrypted body with decrypted JSON,
   * lets the downstream service produce a normal response, then encrypts that
   * response before it leaves the gateway.
   */
  protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
      throws ServletException, IOException {
    if (!isEncrypted(request)) {
      filterChain.doFilter(request, response);
      return;
    }

    HttpServletRequest requestToUse = request;
    byte[] requestBody = request.getInputStream().readAllBytes();
    if (requestBody.length > 0) {
      JsonNode encryptedBody = objectMapper.readTree(requestBody);
      byte[] decryptedBody = cryptoService.decryptPayload(encryptedBody.path("payload").asText());
      requestToUse = new CachedBodyHttpServletRequest(request, decryptedBody);
    }

    ContentCachingResponseWrapper responseWrapper = new ContentCachingResponseWrapper(response);
    filterChain.doFilter(requestToUse, responseWrapper);

    byte[] plainResponse = responseWrapper.getContentAsByteArray();
    if (plainResponse.length == 0) {
      responseWrapper.copyBodyToResponse();
      return;
    }

    String encryptedPayload = cryptoService.encryptToPayload(plainResponse);
    byte[] encryptedResponse = objectMapper
      .writeValueAsBytes(Map.of("payload", encryptedPayload, "algorithm", "AES/GCM/NoPadding"));
    response.setHeader(ENCRYPTED_HEADER, "true");
    response.setContentType(MediaType.APPLICATION_JSON_VALUE);
    response.setContentLength(encryptedResponse.length);
    response.getOutputStream().write(encryptedResponse);
  }

  private boolean isEncrypted(HttpServletRequest request) {
    return "true".equalsIgnoreCase(request.getHeader(ENCRYPTED_HEADER));
  }
}
