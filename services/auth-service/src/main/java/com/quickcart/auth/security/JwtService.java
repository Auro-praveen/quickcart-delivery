package com.quickcart.auth.security;
 
import com.quickcart.auth.domain.UserAccount;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class JwtService {
	private final SecretKey signingKey;
	private final Duration accessTokenTtl;
	private final String issuer;

	public JwtService(@Value("${security.jwt.secret}") String secret,
			@Value("${security.jwt.access-token-minutes:15}") long accessTokenMinutes,
			@Value("${spring.application.name:auth-service}") String issuer) {
		this.signingKey = Keys.hmacShaKeyFor(sha256(secret));
		this.accessTokenTtl = Duration.ofMinutes(accessTokenMinutes);
		this.issuer = issuer;
	}

	/*
	 * STUDY NOTE - access JWT contents:
	 * The access token carries identity and roles so the gateway can authorize
	 * without calling auth-service on every request. Keep it short-lived because
	 * it is sent by the browser on every protected API call.
	 */
	public TokenIssue issueAccessToken(UserAccount user) {
		Instant now = Instant.now();
		Instant expiresAt = now.plus(accessTokenTtl);
		String token = Jwts.builder().issuer(issuer).subject(user.getEmail()).id(java.util.UUID.randomUUID().toString())
				.issuedAt(Date.from(now)).expiration(Date.from(expiresAt)).claim("userId", user.getId())
				.claim("name", user.getName()).claim("roles", user.getRoles()).claim("tenantId", user.getTenantId())
				.signWith(signingKey, Jwts.SIG.HS256).compact();
		return new TokenIssue(token, expiresAt, accessTokenTtl.toSeconds());
	}

	public Jws<Claims> parse(String token) {
		return Jwts.parser().verifyWith(signingKey).build().parseSignedClaims(token);
	}

	public long secondsUntilExpiry(String token) {
		Date expiration = parse(token).getPayload().getExpiration();
		long seconds = Duration.between(Instant.now(), expiration.toInstant()).toSeconds();
		return Math.max(seconds, 1);
	}

	private byte[] sha256(String value) {
		try {
			return MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8));
		} catch (Exception ex) {
			throw new IllegalStateException("Unable to prepare JWT signing key", ex);
		}
	}

	public record TokenIssue(String token, Instant expiresAt, long expiresInSeconds) {
	}
}
