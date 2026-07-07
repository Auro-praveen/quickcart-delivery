package com.quickcart.auth.service;

import com.quickcart.auth.domain.UserAccount;
import com.quickcart.auth.repository.UserAccountRepository;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class UserAccountService {
  private final UserAccountRepository repository;
  private final PasswordEncoder passwordEncoder;

  @Transactional(readOnly = true)
  public List<UserAccount> findAll() {
    return repository.findAll();
  }

  @Transactional(readOnly = true)
  public UserAccount findByEmail(String email) {
    return repository.findByEmailIgnoreCase(email)
      .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password"));
  }

  @Transactional
  public UserAccount authenticate(String email, String password) {
    UserAccount user = findByEmail(email);
    if (!user.isActive() || !passwordEncoder.matches(password, user.getPasswordHash())) {
      throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password");
    }
    user.setLastLoggedInAt(Instant.now());
    return repository.save(user);
  }

  @Transactional
  public UserAccount createUser(String email, String name, String tenantId, List<String> roles, String rawPassword, boolean active) {
    if (repository.existsByEmailIgnoreCase(email)) {
      throw new ResponseStatusException(HttpStatus.CONFLICT, "Email is already registered");
    }
    // Auth-service owns identity. Other services store only user/customer IDs so their databases stay independent.
    return repository.save(UserAccount.builder()
      .id("usr-" + UUID.randomUUID())
      .email(email)
      .name(name)
      .tenantId(tenantId == null ? "quickcart" : tenantId)
      .roles(roles)
      .passwordHash(passwordEncoder.encode(rawPassword))
      .active(active)
      .build());
  }

  @Transactional
  public UserAccount updateUser(String id, String email, String name, String tenantId, List<String> roles, String rawPassword, boolean active) {
    UserAccount user = repository.findById(id)
      .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
    repository.findByEmailIgnoreCase(email)
      .filter(existing -> !existing.getId().equals(id))
      .ifPresent(existing -> {
        throw new ResponseStatusException(HttpStatus.CONFLICT, "Email is already registered");
      });
    user.setEmail(email);
    user.setName(name);
    user.setTenantId(tenantId == null ? "quickcart" : tenantId);
    user.setRoles(roles);
    if (rawPassword != null && !rawPassword.isBlank()) {
      user.setPasswordHash(passwordEncoder.encode(rawPassword));
    }
    user.setActive(active);
    return repository.save(user);
  }

  @Transactional
  public UserAccount setActive(String id, boolean active) {
    UserAccount user = repository.findById(id)
      .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
    user.setActive(active);
    return repository.save(user);
  }

  @Transactional
  public void deleteUser(String id) {
    if (!repository.existsById(id)) {
      throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found");
    }
    repository.deleteById(id);
  }

  @Transactional
  public UserAccount createDemoUser(String id, String email, String name, String tenantId, List<String> roles) {
    return repository.findByEmailIgnoreCase(email).orElseGet(() -> repository.save(UserAccount.builder()
      .id(id == null ? UUID.randomUUID().toString() : id)
      .email(email)
      .name(name)
      .tenantId(tenantId)
      .roles(roles)
      .passwordHash(passwordEncoder.encode("password123"))
      .active(true)
      .build()));
  }
}
