package com.quickcart.gateway.api;

import com.quickcart.gateway.common.ApiResponse;
import com.quickcart.gateway.crypto.CryptoService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import java.nio.charset.StandardCharsets;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/crypto")
public class CryptoController {
  private final CryptoService cryptoService;

  public CryptoController(CryptoService cryptoService) {
    this.cryptoService = cryptoService;
  }

  @PostMapping("/encrypt")
  public ApiResponse<CryptoPayload> encrypt(@Valid @RequestBody PlainTextRequest request) {
    return ApiResponse.ok(new CryptoPayload(
      cryptoService.encryptToPayload(request.plainText().getBytes(StandardCharsets.UTF_8)),
      "AES/GCM/NoPadding"));
  }

  @PostMapping("/decrypt")
  public ApiResponse<PlainTextResponse> decrypt(@Valid @RequestBody CryptoPayload request) {
    return ApiResponse.ok(new PlainTextResponse(cryptoService.decryptToString(request.payload())));
  }

  public record PlainTextRequest(@NotBlank String plainText) {}
  public record PlainTextResponse(String plainText) {}
  public record CryptoPayload(@NotBlank String payload, String algorithm) {}
}
