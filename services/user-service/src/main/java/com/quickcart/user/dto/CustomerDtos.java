package com.quickcart.user.dto;

import com.quickcart.user.domain.CustomerAddress;
import com.quickcart.user.domain.CustomerProfile;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import java.util.List;

public final class CustomerDtos {
  private CustomerDtos() {}

  public record UpsertProfileRequest(
    @NotBlank String userId,
    @NotBlank String fullName,
    @Email @NotBlank String email,
    String phoneNumber,
    String tenantId,
    boolean marketingOptIn
  ) {}

  public record AddressRequest(String label, String line1, String line2, String city, String state, String postalCode, String country, boolean defaultAddress) {}

  public record ProfileResponse(String userId, String fullName, String email, String phoneNumber, String tenantId, boolean marketingOptIn, List<AddressResponse> addresses) {
    public static ProfileResponse from(CustomerProfile profile) {
      return new ProfileResponse(
        profile.getUserId(),
        profile.getFullName(),
        profile.getEmail(),
        profile.getPhoneNumber(),
        profile.getTenantId(),
        profile.isMarketingOptIn(),
        profile.getAddresses().stream().map(AddressResponse::from).toList()
      );
    }
  }

  public record AddressResponse(Long id, String label, String line1, String city, String state, String postalCode, String country, boolean defaultAddress) {
    public static AddressResponse from(CustomerAddress address) {
      return new AddressResponse(address.getId(), address.getLabel(), address.getLine1(), address.getCity(), address.getState(), address.getPostalCode(), address.getCountry(), address.isDefaultAddress());
    }
  }
}
