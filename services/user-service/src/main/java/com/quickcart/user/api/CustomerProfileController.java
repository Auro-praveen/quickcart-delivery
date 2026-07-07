package com.quickcart.user.api;

import com.quickcart.user.common.ApiResponse;
import com.quickcart.user.dto.CustomerDtos.AddressRequest;
import com.quickcart.user.dto.CustomerDtos.ProfileResponse;
import com.quickcart.user.dto.CustomerDtos.UpsertProfileRequest;
import com.quickcart.user.service.CustomerProfileService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users/customers")
@RequiredArgsConstructor
public class CustomerProfileController {
  private final CustomerProfileService customerProfileService;

  @GetMapping("/{userId}")
  public ApiResponse<ProfileResponse> profile(@PathVariable String userId) {
    return ApiResponse.ok(ProfileResponse.from(customerProfileService.get(userId)));
  }

  @PutMapping("/{userId}")
  public ApiResponse<ProfileResponse> upsert(@PathVariable String userId, @Valid @RequestBody UpsertProfileRequest request) {
    return ApiResponse.ok(ProfileResponse.from(customerProfileService.upsert(new UpsertProfileRequest(
      userId,
      request.fullName(),
      request.email(),
      request.phoneNumber(),
      request.tenantId(),
      request.marketingOptIn()
    ))));
  }

  @PostMapping("/{userId}/addresses")
  public ApiResponse<ProfileResponse> addAddress(@PathVariable String userId, @RequestBody AddressRequest request) {
    return ApiResponse.ok(ProfileResponse.from(customerProfileService.addAddress(userId, request)));
  }
}
