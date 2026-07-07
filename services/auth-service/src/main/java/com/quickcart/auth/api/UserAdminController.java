package com.quickcart.auth.api;

import com.quickcart.auth.api.AuthController.UserProfile;
import com.quickcart.auth.common.ApiResponse;
import com.quickcart.auth.service.UserAccountService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth/users")
@RequiredArgsConstructor
public class UserAdminController {
  private final UserAccountService userAccountService;

  @GetMapping
  public ApiResponse<List<UserProfile>> users() {
    return ApiResponse.ok(userAccountService.findAll().stream()
      .map(user -> new UserProfile(
        user.getId(),
        user.getEmail(),
        user.getName(),
        user.getTenantId(),
        user.getRoles(),
        user.isActive(),
        user.getCreatedAt(),
        user.getLastLoggedInAt()
      ))
      .toList());
  }

  @PostMapping
  public ApiResponse<UserProfile> createUser(@Valid @RequestBody CreateUserRequest request) {
    var user = userAccountService.createUser(
      request.email(),
      request.name(),
      request.tenantId(),
      request.roles(),
      request.password(),
      request.active() == null || request.active()
    );
    return ApiResponse.ok(new UserProfile(user.getId(), user.getEmail(), user.getName(), user.getTenantId(),
      user.getRoles(), user.isActive(), user.getCreatedAt(), user.getLastLoggedInAt()));
  }

  @PutMapping("/{id}")
  public ApiResponse<UserProfile> updateUser(@PathVariable String id, @Valid @RequestBody UpdateUserRequest request) {
    var user = userAccountService.updateUser(
      id,
      request.email(),
      request.name(),
      request.tenantId(),
      request.roles(),
      request.password(),
      request.active() == null || request.active()
    );
    return ApiResponse.ok(new UserProfile(user.getId(), user.getEmail(), user.getName(), user.getTenantId(),
      user.getRoles(), user.isActive(), user.getCreatedAt(), user.getLastLoggedInAt()));
  }

  @PatchMapping("/{id}/activate")
  public ApiResponse<UserProfile> activate(@PathVariable String id) {
    var user = userAccountService.setActive(id, true);
    return ApiResponse.ok(new UserProfile(user.getId(), user.getEmail(), user.getName(), user.getTenantId(),
      user.getRoles(), user.isActive(), user.getCreatedAt(), user.getLastLoggedInAt()));
  }

  @PatchMapping("/{id}/deactivate")
  public ApiResponse<UserProfile> deactivate(@PathVariable String id) {
    var user = userAccountService.setActive(id, false);
    return ApiResponse.ok(new UserProfile(user.getId(), user.getEmail(), user.getName(), user.getTenantId(),
      user.getRoles(), user.isActive(), user.getCreatedAt(), user.getLastLoggedInAt()));
  }

  @DeleteMapping("/{id}")
  public ApiResponse<String> deleteUser(@PathVariable String id) {
    userAccountService.deleteUser(id);
    return ApiResponse.ok("User deleted");
  }

  public record CreateUserRequest(
    @Email @NotBlank String email,
    @NotBlank String name,
    String tenantId,
    @NotEmpty List<String> roles,
    @NotBlank String password,
    Boolean active
  ) {}

  public record UpdateUserRequest(
    @Email @NotBlank String email,
    @NotBlank String name,
    String tenantId,
    @NotEmpty List<String> roles,
    String password,
    Boolean active
  ) {}
}
