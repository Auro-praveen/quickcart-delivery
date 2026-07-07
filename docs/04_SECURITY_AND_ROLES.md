# Security and Roles

## Roles

```text
CUSTOMER
ADMIN
STORE_MANAGER
SUPPORT
DELIVERY_AGENT
```

## JWT flow

```text
Login → access token + refresh token
Access token → short lived, sent to API Gateway
Refresh token → stored in Redis, used to get new access token
Logout → access token blacklisted in Redis, refresh token removed
```

Current Redis keys:

```text
auth:refresh:<refreshToken> -> email
auth:user-refresh:<email> -> refreshToken
auth:refresh:blacklist:<refreshToken> -> true, expires with remaining refresh TTL
auth:blacklist:<accessToken> -> true, expires with remaining access-token TTL
```

Repeated login for the same active user reuses the active refresh token instead
of creating a new one. Refresh succeeds only when the refresh token exists, is
not refresh-blacklisted, and is still the active token for that user.

JWT signing uses `JWT_SECRET`, with a fixed development fallback of
`quickcart-enterprise-jwt-signing-key-v1-2026`. Do not generate a random key
per boot, because that invalidates all existing tokens across services. Use a
strong environment-specific `JWT_SECRET` in production.

## API Gateway

All browser traffic should enter through `gateway-service` on port `8080`.
The gateway validates JWTs, checks Redis token blacklist entries, applies role
rules, decrypts inbound encrypted payloads, proxies to internal services, and
encrypts outbound responses.

Encrypted clients send:

```text
X-Encrypted: true
Content-Type: application/json

{ "payload": "<base64 iv+ciphertext+tag>", "algorithm": "AES/GCM/NoPadding" }
```

Payload encryption uses `PAYLOAD_ENCRYPTION_KEY`, with a fixed development
fallback of `quickcart-enterprise-payload-encryption-key-v1-2026`.

## Backend role examples

```java
@PreAuthorize("hasRole('ADMIN')")
@GetMapping("/admin/users")
public List<UserDto> allUsers() { ... }
```

## Frontend role examples

```jsx
<ProtectedRoute roles={["ADMIN", "SUPPORT"]}>
  <AuditLogs />
</ProtectedRoute>
```

## Security rules

- Customer cannot access admin dashboard.
- Store manager can manage products and inventory, but not roles.
- Support can view orders and notifications, but not change payments.
- Admin can access everything.
- Delivery agent can only view assigned deliveries.

## Clean service layering

The demo services now follow a standard Spring Boot learning structure:

```text
domain/      JPA entities and enums
repository/  Spring Data repositories
service/     Business rules, transactions, Redis/Kafka coordination
api/         REST controllers and request/response DTO mapping
dto/         API request/response records
config/      Demo seed data and configuration beans
messaging/   Kafka consumers/producers
```

Examples:

- `auth-service` stores real `UserAccount` entities with roles, active flag,
  created timestamp, updated timestamp, and last login timestamp.
- `catalog-service` provides product CRUD and cache eviction.
- `inventory-service` provides inventory CRUD and reserves/releases stock from
  order events.
- `order-service` stores orders and line items, exposes CRUD/status APIs, and
  publishes business events.
- `payment-service` stores payment records, reacts to order events, and
  publishes payment events.

## Dashboard update flow

```text
Admin UI polls gateway every 8 seconds
Gateway validates JWT + roles and decrypts request
Gateway proxies to order/inventory/payment services
Services return fresh database state
Gateway encrypts response
Dashboard metrics refresh without manual reload
```

## Refresh token storage and cookies

The demo UIs keep the refresh token in `sessionStorage`, not in `localStorage`.
That means a page refresh in the same tab can refresh the access token, but the
refresh token is not persisted like normal application data.

The UI should not decide token validity. It sends the access token, receives
`401` when the gateway rejects it, calls `/api/auth/refresh`, stores the new
access token, and retries the original request once. If refresh fails, it clears
session state and sends the user to login.

For production, the refresh token should be set by the backend as an `HttpOnly`,
`Secure`, `SameSite=Lax` cookie. JavaScript cannot create `HttpOnly` cookies,
so the demo code includes comments showing where the production boundary would
move.

Do not use cookies as a database for users, products, or searched products.
Cookies are small state carriers. Store users/products in services and use
cookies only for necessary session state or explicitly accepted preferences.
