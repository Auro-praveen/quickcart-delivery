package com.quickcart.gateway.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.List;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {
  private final SecretKey signingKey;
  private final StringRedisTemplate redis;

  public JwtAuthenticationFilter(@Value("${security.jwt.secret}") String secret, StringRedisTemplate redis) {
    this.signingKey = Keys.hmacShaKeyFor(sha256(secret));
    this.redis = redis;
  }

  @Override
  protected boolean shouldNotFilter(HttpServletRequest request) {
    String path = request.getRequestURI();
    return HttpMethod.OPTIONS.matches(request.getMethod())
      || path.equals("/api/health")
      || path.equals("/api/gateway/health")
      || path.equals("/api/auth/health")
      || path.equals("/api/auth/user")
      || path.startsWith("/actuator/")
      || path.equals("/api/auth/login")
      || path.equals("/api/auth/register")
      || path.equals("/api/auth/refresh")
      || path.startsWith("/api/crypto/");
  }

  @Override
  /*
   * STUDY NOTE - access token validation:
   * Protected API calls must include Authorization: Bearer <access-token>.
   * The gateway checks Redis blacklist first, then verifies JWT signature and
   * expiry. If the token expired, the UI receives 401 and tries /auth/refresh.
   */
  protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
      throws ServletException, IOException {
    String authorization = request.getHeader(HttpHeaders.AUTHORIZATION);
    if (authorization == null || !authorization.startsWith("Bearer ")) {
      response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Missing bearer token");
      return;
    }

    String token = authorization.substring("Bearer ".length());
    if (Boolean.TRUE.equals(redis.hasKey("auth:blacklist:" + token))) {
      response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Access token has been revoked");
      return;
    }

    try {
      Claims claims = Jwts.parser().verifyWith(signingKey).build().parseSignedClaims(token).getPayload();
      List<?> roles = claims.get("roles", List.class);
      List<SimpleGrantedAuthority> authorities = roles == null ? List.of() : roles.stream()
        .map(String::valueOf)
        .map(role -> new SimpleGrantedAuthority("ROLE_" + role))
        .toList();
      UsernamePasswordAuthenticationToken authentication =
        new UsernamePasswordAuthenticationToken(claims.getSubject(), token, authorities);
      authentication.setDetails(claims);
      SecurityContextHolder.getContext().setAuthentication(authentication);
      chain.doFilter(request, response);
    } catch (Exception ex) {
      SecurityContextHolder.clearContext();
      response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Invalid or expired bearer token");
    }
  }

  private byte[] sha256(String value) {
    try {
      return MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8));
    } catch (Exception ex) {
      throw new IllegalStateException("Unable to prepare JWT signing key", ex);
    }
  }
}
