# QuickCart In-Project Study Guide

Use this file as the project map. The source files also contain `STUDY NOTE` comments above the exact code that implements each topic.

## Request Path

```text
React UI
  -> axios client
  -> optional AES-GCM payload encryption for request bodies
  -> gateway-service /api/{service}/...
  -> EncryptedPayloadFilter decrypts request body when X-Encrypted=true
  -> JwtAuthenticationFilter validates Bearer access token and roles
  -> ProxyController forwards to auth/catalog/orders/etc through RestTemplate
  -> downstream service returns ApiResponse
  -> gateway encrypts response when original request was encrypted
  -> React decrypts response and renders UI
```

Study these files:

- `customer-ui/src/lib/axios.js` and `admin-ui/src/lib/axios.js`: request/response interceptors, Authorization header, encryption marker.
- `customer-ui/src/lib/api.js` and `admin-ui/src/lib/secureApi.js`: what the UI does after 401.
- `services/gateway-service/src/main/java/com/quickcart/gateway/crypto/EncryptedPayloadFilter.java`: decrypt request before controllers, encrypt response back to browser.
- `services/gateway-service/src/main/java/com/quickcart/gateway/security/JwtAuthenticationFilter.java`: validates access token and rejects expired/revoked tokens.
- `services/gateway-service/src/main/java/com/quickcart/gateway/api/ProxyController.java`: sends the request to the real service and returns the service response to the client.

## Auth, Access Token, Refresh Token

Access token:

- Short-lived JWT, default 15 minutes.
- Sent on normal protected API calls as `Authorization: Bearer <accessToken>`.
- Validated at gateway before the request reaches internal services.
- Blacklisted in Redis on logout until natural expiry.

Refresh token:

- Long-lived random token, default 7 days.
- Stored server-side in Redis as `auth:refresh:<token> -> email`.
- Auth-service also stores `auth:user-refresh:<email> -> token`, so repeated
  login for the same account reuses the active refresh session instead of
  creating unnecessary refresh tokens.
- Logout deletes the refresh session and blacklists the refresh token as
  `auth:refresh:blacklist:<token>` for its remaining TTL.
- Used only by `POST /api/auth/refresh`.
- If refresh succeeds, UI retries the original request with the new access token.
- If refresh also fails, UI clears the session and the protected route sends the user to login.

Current demo storage:

- Access token and user profile stay in `localStorage` so reloads keep the demo session.
- Refresh token is kept in `sessionStorage`, not `localStorage`, so it disappears when the tab session ends.

Production upgrade:

- Best practice is for `auth-service` to set the refresh token as `Secure; HttpOnly; SameSite=Lax/Strict`.
- JavaScript cannot create an HttpOnly cookie, so this must move to the backend response.
- Then `/refresh` should read the refresh token from the cookie instead of request JSON.
- CORS must set `allowCredentials(true)` and specific allowed origins, not wildcard origins.

Study these files:

- `services/auth-service/src/main/java/com/quickcart/auth/api/AuthController.java`
- `services/auth-service/src/main/java/com/quickcart/auth/security/JwtService.java`
- `services/auth-service/src/main/java/com/quickcart/auth/security/SecurityConfig.java`
- `admin-ui/src/lib/auth.js`
- `customer-ui/src/lib/auth.js`

## Cookies And Consent

Cookies are small browser-stored values automatically sent to matching servers. They are good for session identifiers, CSRF tokens, language preference, cart id, and consent state. They are not a database.

Do not store large or sensitive business data in cookies:

- Users belong in `auth-service` and `user-service` databases.
- Products belong in `catalog-service`.
- Product search history can be stored server-side by user id, or locally in `localStorage` only if it is non-sensitive and you explain it clearly.
- Redis is good for temporary personalization/cache data, not permanent user history.

Cookie consent:

- Strictly necessary cookies, such as login/session security cookies, usually do not need an accept-cookies banner.
- Analytics, ads, tracking, cross-site personalization, or non-essential preference cookies should ask consent before storing/using them.
- If this app later tracks searched products for recommendations, add a small consent/privacy setting and store the accepted state.

## Gateway Routing

Gateway routes are configured in `services/gateway-service/src/main/resources/application.yml`.

The active routes use Eureka names such as `http://order-service`. `LoadBalancerConfig` makes the `RestTemplate` load-balanced so Spring can resolve service names through Eureka.

`ProxyController` maps `/api/{service}/**`:

- `/api/catalog/products` -> route key `catalog` -> `http://catalog-service/api/catalog/products`
- `/api/orders` -> route key `orders` -> `http://order-service/api/orders`
- `/api/auth/login` -> route key `auth` -> `http://auth-service/api/auth/login`

## Spring Security And CORS

Gateway security is the main browser boundary:

- Public routes: login, register, refresh, health, crypto helpers.
- Protected routes: all other APIs.
- Role rules are centralized in gateway `SecurityConfig`.
- CORS exposes `X-Encrypted` so the browser can detect encrypted responses.

Current CORS is demo-friendly:

- wildcard origins
- credentials disabled

Production CORS should be stricter:

- explicit UI origins
- credentials enabled only if HttpOnly refresh cookies are used
- HTTPS-only deployment

## Encryption And Decryption

This project encrypts JSON request bodies at the application layer with AES-GCM:

- UI encrypts request body in `payloadCrypto.js`.
- UI sends `{ payload, algorithm }` with `X-Encrypted: true`.
- Gateway `EncryptedPayloadFilter` decrypts body before proxying.
- Downstream services receive normal JSON.
- Gateway encrypts the downstream response body.
- UI decrypts response before application code reads it.

Important limitation:

- This does not replace HTTPS. It is a learning layer on top of transport security.
- The demo key is present in frontend code, so it is not a real secret in production.

## Redis

Redis is temporary fast storage:

- refresh token lookup
- access token blacklist
- product cache
- possible rate limit counters
- possible dashboard cache

Study these files:

- `services/auth-service/src/main/java/com/quickcart/auth/api/AuthController.java`
- `services/gateway-service/src/main/java/com/quickcart/gateway/security/JwtAuthenticationFilter.java`
- `services/catalog-service/src/main/java/com/quickcart/catalog/config/RedisConfig.java`
- `services/catalog-service/src/main/java/com/quickcart/catalog/service/ProductService.java`

## Kafka

Kafka is used when one event should trigger multiple independent services.

Main flow:

```text
order-service creates order
  -> publishes ORDER_CREATED to order-events
  -> payment-service creates pending payment
  -> inventory-service reserves stock
  -> notification/audit/analytics services consume the same event

payment-service marks payment success/failure
  -> publishes payment-events
  -> order-service updates status
  -> delivery-service assigns delivery after success

delivery-service publishes delivery-events
  -> order-service can mark delivered
  -> notification/audit/analytics can react
```

Study producers:

- `services/order-service/src/main/java/com/quickcart/order/service/OrderEventPublisher.java`
- `services/payment-service/src/main/java/com/quickcart/payment/service/PaymentService.java`
- `services/delivery-service/src/main/java/com/quickcart/delivery/service/DeliveryEventPublisher.java`

Study consumers:

- `services/payment-service/src/main/java/com/quickcart/payment/messaging/EventConsumer.java`
- `services/inventory-service/src/main/java/com/quickcart/inventory/messaging/OrderEventConsumer.java`
- `services/order-service/src/main/java/com/quickcart/order/messaging/PaymentEventConsumer.java`
- `services/delivery-service/src/main/java/com/quickcart/delivery/messaging/OrderEventConsumer.java`
- `services/notification-service/src/main/java/com/quickcart/notification/messaging/EventConsumer.java`
- `services/audit-service/src/main/java/com/quickcart/audit/messaging/EventConsumer.java`
- `services/analytics-service/src/main/java/com/quickcart/analytics/messaging/EventConsumer.java`

## React UI

Customer UI:

- `src/pages/Home.jsx`: product browsing.
- `src/pages/Cart.jsx`: checkout request.
- `src/pages/Orders.jsx`: order list experience.
- `src/lib/api.js`: customer API wrapper and refresh-on-401.
- `src/components/ProtectedRoute.jsx`: redirects unauthenticated/unauthorized users.

Admin UI:

- `src/pages/Dashboard.jsx`: operational metrics.
- `src/pages/TablePage.jsx`: CRUD-style admin tables.
- `src/pages/UserManagement.jsx`: user/role operations.
- `src/pages/MonitorPage.jsx`: monitoring/audit style view.
- `src/lib/secureApi.js`: admin API wrapper and refresh-on-401.
- `src/components/ProtectedRoute.jsx`: role boundary before rendering admin pages.

## What To Build Next

1. Move refresh token from JSON response to backend-set HttpOnly cookie.
2. Add login rate limiting in auth-service with Redis.
3. Add persistent search history endpoint instead of putting product history in cookies.
4. Add consent banner only for analytics/preferences/search-personalization, not for required auth cookies.
5. Add Kafka idempotency tables keyed by `eventId`.
6. Add dead-letter topics for failed Kafka events.
7. Replace wildcard CORS with exact UI origins.
8. Add tests for refresh-token expiry, gateway 401 retry, and failed-refresh logout behavior.
