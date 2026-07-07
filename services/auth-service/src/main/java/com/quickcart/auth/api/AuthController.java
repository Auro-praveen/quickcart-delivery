package com.quickcart.auth.api;

import com.quickcart.auth.common.ApiResponse;
import com.quickcart.auth.domain.UserAccount;
import com.quickcart.auth.security.JwtService;
import com.quickcart.auth.security.JwtService.TokenIssue;
import com.quickcart.auth.service.UserAccountService;
import io.jsonwebtoken.Claims;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
	private static final Duration REFRESH_TOKEN_TTL = Duration.ofDays(7);

	private final StringRedisTemplate redis;
	private final JwtService jwtService;
	private final UserAccountService userAccountService;

	public AuthController(StringRedisTemplate redis, JwtService jwtService, UserAccountService userAccountService) {
		this.redis = redis;
		this.jwtService = jwtService;
		this.userAccountService = userAccountService;
	}

	@PostMapping("/login")
	/*
	 * STUDY NOTE - login and refresh-token creation:
	 * Login verifies the password and issues a 15-minute access JWT. Refresh-token
	 * session ownership stays in Redis; an existing active refresh token is reused
	 * for the same user instead of creating unlimited refresh tokens. In production,
	 * return the refresh token as a Secure HttpOnly cookie instead of JSON so
	 * JavaScript cannot read it.
	 */
	public ApiResponse<AuthPayload> login(@Valid @RequestBody LoginRequest request) {
		UserAccount user = userAccountService.authenticate(request.email(), request.password());

		// The refresh token identifies the user's server-side session. This method
		// reuses an existing live refresh token for the same user instead of creating
		// unlimited refresh tokens when the same account logs in repeatedly.
		String refreshToken = activeOrNewRefreshToken(user);

		// payloadFor issues the JWT access token that the frontend sends as
		// Authorization: Bearer <access-token> on normal protected API requests.
		return ApiResponse.ok(payloadFor(user, refreshToken));
	}

	@PostMapping("/register")
	public ApiResponse<AuthPayload> register(@Valid @RequestBody RegisterRequest request) {
		UserAccount user = userAccountService.createUser(request.email(), request.name(), request.tenantId(),
				List.of("CUSTOMER"), request.password(), true);
		String refreshToken = activeOrNewRefreshToken(user);
		return ApiResponse.ok(payloadFor(user, refreshToken));
	}

	@PostMapping("/refresh")
	/*
	 * STUDY NOTE - expired access token flow:
	 * When the gateway returns 401 for an expired access token, the UI calls this
	 * endpoint with the refresh token. If Redis still has it, auth-service returns
	 * a new access token. If Redis does not have it, the UI clears session state
	 * and the user must login again.
	 */
	public ApiResponse<AuthPayload> refresh(@Valid @RequestBody RefreshRequest request) {
		String refreshToken = request.refreshToken();
		if (isRefreshBlacklisted(refreshToken)) {
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Refresh token has been revoked");
		}
		String email = redis.opsForValue().get(refreshKey(refreshToken));
		if (email == null) {
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Refresh token is invalid or expired");
		}
		String currentUserRefreshToken = redis.opsForValue().get(userRefreshKey(email));
		if (!refreshToken.equals(currentUserRefreshToken)) {
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Refresh token is no longer the active session");
		}
		UserAccount user = userAccountService.findByEmail(email);
		return ApiResponse.ok(payloadFor(user, refreshToken));
	}

	@GetMapping("/me")
	public ApiResponse<UserProfile> me(@RequestHeader("Authorization") String authorization) {
		String token = bearerToken(authorization);
		rejectBlacklisted(token);
		Claims claims = jwtService.parse(token).getPayload();
		return ApiResponse.ok(new UserProfile(claims.get("userId", String.class), claims.getSubject(),
				claims.get("name", String.class), claims.get("tenantId", String.class), claims.get("roles", List.class),
				true, null, null));
	}

	@PostMapping("/logout")
	public ApiResponse<String> logout(@RequestHeader(value = "Authorization", required = false) String authorization,
			@RequestBody(required = false) Map<String, String> request) {
		if (request != null && request.get("refreshToken") != null) {
			revokeRefreshToken(request.get("refreshToken"));
		}
		if (authorization != null && authorization.startsWith("Bearer ")) {
			String token = bearerToken(authorization);
			redis.opsForValue().set(blacklistKey(token), "true",
					Duration.ofSeconds(jwtService.secondsUntilExpiry(token)));
		}
		return ApiResponse.ok("Logged out. Refresh token removed and access token blacklisted.");
	}

	private AuthPayload payloadFor(UserAccount user, String refreshToken) {
		// A new short-lived access token is issued for login, registration, and refresh.
		// The refresh token is returned so the client can request another access token;
		// it must never be used as a Bearer token for protected endpoints.
		TokenIssue issue = jwtService.issueAccessToken(user);
		return new AuthPayload(issue.token(), refreshToken, "Bearer", issue.expiresInSeconds(), profileFor(user));
	}

	private String activeOrNewRefreshToken(UserAccount user) {
		String userKey = userRefreshKey(user.getEmail());
		String existingRefreshToken = redis.opsForValue().get(userKey);
		if (existingRefreshToken != null
				&& !isRefreshBlacklisted(existingRefreshToken)
				&& user.getEmail().equalsIgnoreCase(redis.opsForValue().get(refreshKey(existingRefreshToken)))) {
			return existingRefreshToken;
		}

		String refreshToken = UUID.randomUUID().toString();
		redis.opsForValue().set(refreshKey(refreshToken), user.getEmail(), REFRESH_TOKEN_TTL);
		redis.opsForValue().set(userKey, refreshToken, REFRESH_TOKEN_TTL);
		return refreshToken;
	}

	private void revokeRefreshToken(String refreshToken) {
		String key = refreshKey(refreshToken);
		String email = redis.opsForValue().get(key);
		long ttlSeconds = Math.max(redis.getExpire(key, TimeUnit.SECONDS), 1);
		redis.delete(key);
		if (email != null) {
			redis.delete(userRefreshKey(email));
		}
		redis.opsForValue().set(refreshBlacklistKey(refreshToken), "true", Duration.ofSeconds(ttlSeconds));
	}

	private UserProfile profileFor(UserAccount user) {
		return new UserProfile(user.getId(), user.getEmail(), user.getName(), user.getTenantId(), user.getRoles(),
				user.isActive(), user.getCreatedAt(), user.getLastLoggedInAt());
	}

	private String bearerToken(String authorization) {
		if (authorization == null || !authorization.startsWith("Bearer ")) {
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Missing bearer token");
		}
		return authorization.substring("Bearer ".length());
	}

	private void rejectBlacklisted(String token) {
		if (Boolean.TRUE.equals(redis.hasKey(blacklistKey(token)))) {
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Access token has been revoked");
		}
	}

	private String refreshKey(String token) {
		return "auth:refresh:" + token;
	}

	private String userRefreshKey(String email) {
		return "auth:user-refresh:" + email.toLowerCase();
	}

	private boolean isRefreshBlacklisted(String token) {
		return Boolean.TRUE.equals(redis.hasKey(refreshBlacklistKey(token)));
	}

	private String refreshBlacklistKey(String token) {
		return "auth:refresh:blacklist:" + token;
	}

	private String blacklistKey(String token) {
		return "auth:blacklist:" + token;
	}

	public record LoginRequest(@Email @NotBlank String email, @NotBlank String password) {
	}

	public record RegisterRequest(@Email @NotBlank String email, @NotBlank String name, String tenantId,
			@NotBlank String password) {
	}

	public record RefreshRequest(@NotBlank String refreshToken) {
	}

	/**
	 * Login/refresh response. The frontend uses accessToken for API authorization.
	 * refreshToken is only for POST /api/auth/refresh and is ideally kept in a
	 * Secure, HttpOnly cookie rather than JavaScript-readable storage.
	 */
	public record AuthPayload(String accessToken, String refreshToken, String tokenType, long expiresInSeconds,
			UserProfile user) {
	}

	public record UserProfile(String id, String email, String name, String tenantId, List<String> roles, boolean active,
			java.time.Instant createdAt, java.time.Instant lastLoggedInAt) {
	}
}
