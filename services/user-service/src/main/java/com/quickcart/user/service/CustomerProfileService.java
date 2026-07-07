package com.quickcart.user.service;

import com.quickcart.user.domain.CustomerAddress;
import com.quickcart.user.domain.CustomerProfile;
import com.quickcart.user.dto.CustomerDtos.AddressRequest;
import com.quickcart.user.dto.CustomerDtos.UpsertProfileRequest;
import com.quickcart.user.repository.CustomerProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class CustomerProfileService {
  private final CustomerProfileRepository repository;

  @Transactional(readOnly = true)
  public CustomerProfile get(String userId) {
    return repository.findById(userId)
      .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Customer profile not found"));
  }

  @Transactional
  public CustomerProfile upsert(UpsertProfileRequest request) {
    CustomerProfile profile = repository.findById(request.userId()).orElseGet(() -> CustomerProfile.builder()
      .userId(request.userId())
      .build());
    profile.setFullName(request.fullName());
    profile.setEmail(request.email());
    profile.setPhoneNumber(request.phoneNumber());
    profile.setTenantId(request.tenantId() == null ? "quickcart" : request.tenantId());
    profile.setMarketingOptIn(request.marketingOptIn());
    return repository.save(profile);
  }

  @Transactional
  public CustomerProfile addAddress(String userId, AddressRequest request) {
    CustomerProfile profile = get(userId);
    if (request.defaultAddress()) {
      profile.getAddresses().forEach(address -> address.setDefaultAddress(false));
    }
    profile.addAddress(CustomerAddress.builder()
      .label(request.label())
      .line1(request.line1())
      .line2(request.line2())
      .city(request.city())
      .state(request.state())
      .postalCode(request.postalCode())
      .country(request.country())
      .defaultAddress(request.defaultAddress())
      .build());
    return repository.save(profile);
  }
}
