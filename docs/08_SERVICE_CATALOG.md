# Service Catalog And Responsibilities

This file lists every major app/service, what it does, and what is important to study inside it.

## Frontend Apps

| App | What it does | Important files |
|---|---|---|
| customer-ui | Customer shopping app: login, product browsing, cart, checkout, orders. | `src/pages/Home.jsx`, `src/pages/Cart.jsx`, `src/pages/Orders.jsx`, `src/lib/api.js`, `src/lib/cart.js`, `src/lib/auth.js`, `src/lib/axios.js` |
| admin-ui | Admin operations console: dashboard, users, products, orders, payments, delivery, notifications, audit, monitors. | `src/pages/Dashboard.jsx`, `src/pages/ProductManagement.jsx`, `src/pages/UserManagement.jsx`, `src/pages/TablePage.jsx`, `src/pages/MonitorPage.jsx`, `src/lib/secureApi.js`, `src/lib/auth.js`, `src/lib/axios.js` |

Important frontend concepts:

- Axios interceptors attach access tokens and encrypt/decrypt payloads.
- UI route guards improve navigation, but backend security still happens in gateway-service.
- Customer cart is local browser state until checkout.
- Admin dashboard/table screens poll backend APIs every 8 seconds.

## Backend Platform Services

| Service | Main job | Important files |
|---|---|---|
| gateway-service | Single browser-facing API entry point. Handles CORS, JWT auth, role rules, encrypted payload filter, Eureka load-balanced proxying, and gateway audit logs. | `security/SecurityConfig.java`, `security/JwtAuthenticationFilter.java`, `crypto/EncryptedPayloadFilter.java`, `api/ProxyController.java`, `config/LoadBalancerConfig.java`, `api/GatewayAuditController.java` |
| eureka-server | Service discovery registry. Services register here; gateway resolves service names through it. | `EurekaServerApplication.java`, `application.yml` |

Why gateway-service matters:

- Browser should call gateway, not internal services directly.
- It is the best place to centralize CORS, JWT validation, role enforcement, payload encryption/decryption, and routing.
- It should be the only layer writing browser CORS response headers.

## Business Services

| Service | Main job | Owns | Important files |
|---|---|---|---|
| auth-service | Login, register, users, roles, access JWT, refresh tokens, logout blacklist. | User identity and auth tokens. | `api/AuthController.java`, `api/UserAdminController.java`, `security/JwtService.java`, `security/SecurityConfig.java`, `service/UserAccountService.java` |
| user-service | Customer profile and address ownership. | Customer profile, addresses, preferences. | `api/CustomerProfileController.java`, `service/CustomerProfileService.java`, `domain/CustomerProfile.java`, `domain/CustomerAddress.java` |
| catalog-service | Product catalog. | Product name, price, category, description, active flag. | `api/ProductController.java`, `service/ProductService.java`, `config/RedisConfig.java`, `domain/Product.java` |
| inventory-service | Stock and reservations. | Available quantity, reserved quantity, reorder level. | `api/InventoryController.java`, `service/InventoryService.java`, `messaging/OrderEventConsumer.java`, `domain/InventoryItem.java` |
| order-service | Checkout and order lifecycle. | Orders, line items, order status. | `api/OrderController.java`, `service/OrderService.java`, `service/OrderEventPublisher.java`, `messaging/PaymentEventConsumer.java`, `messaging/DeliveryEventConsumer.java` |
| payment-service | Payment records and payment result events. | Payment attempts, amount, status, provider reference. | `api/PaymentController.java`, `service/PaymentService.java`, `messaging/EventConsumer.java`, `domain/Payment.java` |
| delivery-service | Delivery assignment and delivery status. | Delivery assignment, agent, delivery status. | `api/DeliveryController.java`, `service/DeliveryService.java`, `service/DeliveryEventPublisher.java`, `messaging/OrderEventConsumer.java` |
| notification-service | Customer/admin notifications from business events. | Notification records and send status. | `api/NotificationController.java`, `service/NotificationService.java`, `messaging/EventConsumer.java` |
| audit-service | Event audit learning service. | Immutable-style audit/event log idea. | `messaging/EventConsumer.java`, `api/HealthController.java` |
| analytics-service | Analytics/dashboard learning service. | Aggregated dashboard metrics idea. | `messaging/EventConsumer.java`, `api/HealthController.java` |

## Service Boundaries

Keep these ownership rules clear:

- auth-service owns credentials, roles, JWT creation, refresh tokens, and auth users.
- user-service owns profile/address data, not passwords.
- catalog-service owns product information, not stock.
- inventory-service owns stock, not product descriptions.
- order-service owns order lifecycle, not payment execution.
- payment-service owns payment state, not order line items.
- delivery-service owns delivery assignment and tracking, not payment decisions.
- notification-service reacts to events; it should not decide business state.
- audit-service records what happened; it should not own current business state.
- analytics-service aggregates; it should not be the source of truth.

## Critical Runtime Flows

### Login

```text
UI -> gateway-service -> auth-service
auth-service verifies password
auth-service returns access token + refresh token
UI stores access token and session-scoped refresh token for this demo
```

Production change: auth-service should set refresh token as an HttpOnly cookie.

### Protected API Request

```text
UI -> gateway-service
gateway decrypts body if X-Encrypted=true
gateway validates Bearer access token
gateway checks roles
gateway proxies to target service
gateway returns response to UI
```

### Expired Access Token

```text
gateway returns 401
UI calls /api/auth/refresh
auth-service checks Redis refresh token
if valid: UI gets a new access token and retries original request
if invalid: UI clears session and redirects to login
```

### Order

```text
customer-ui cart -> order-service
order-service saves order
order-service produces ORDER_CREATED
payment/inventory/notification/audit/analytics listeners react in background
admin-ui sees new order on next poll
```

## Important Infrastructure

| Infrastructure | Why it matters |
|---|---|
| MySQL | Persistent data for each service. |
| Redis | Temporary fast data: refresh tokens, blacklist, cache. |
| Kafka | Event fan-out between services. |
| Zookeeper | Required by the current Kafka image. |
| Eureka | Service registry for gateway routing. |
| Docker Compose | Local infra startup. |
| Jenkinsfile | Future CI/CD learning path. |

## Current Gaps Worth Building Later

1. Backend-set HttpOnly refresh cookies.
2. Login rate limiting in auth-service with Redis.
3. WebSocket or SSE gateway stream for instant admin dashboard updates.
4. Analytics-service writes dashboard counters to Redis.
5. Kafka idempotency table keyed by `eventId`.
6. Kafka dead-letter topics.
7. Outbox pattern for reliable DB + Kafka publishing.
8. Exact CORS origins and HTTPS-only production settings.
