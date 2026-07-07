# Runtime Background, Kafka, Redis, Cookies, And Dashboard Flow

This file answers the questions: who produces Kafka events, who listens in the background, where Redis is used, who should own cookies, and how a placed order reaches the admin UI.

## Kafka Producers

Kafka producers are services that call `KafkaTemplate.send(...)`.

| Producer service | File | Topic | Events |
|---|---|---|---|
| order-service | `services/order-service/src/main/java/com/quickcart/order/service/OrderEventPublisher.java` | `order-events` | `ORDER_CREATED`, `PAYMENT_SUCCESS`, `PAYMENT_FAILED`, `ORDER_STATUS_CHANGED`, `ORDER_CANCELLED` |
| payment-service | `services/payment-service/src/main/java/com/quickcart/payment/service/PaymentService.java` | `payment-events` | `PAYMENT_SUCCESS`, `PAYMENT_FAILED` |
| delivery-service | `services/delivery-service/src/main/java/com/quickcart/delivery/service/DeliveryEventPublisher.java` | `delivery-events` | delivery status events such as assigned, picked up, delivered |

Important: in this demo, producers send Map-based JSON-like event payloads. In a production system, prefer versioned event DTOs, schema validation, idempotency keys, and an outbox table.

## Kafka Listeners

Kafka listeners are background consumers. Spring starts listener containers when the service boots. They keep running while the service process is alive, even if no HTTP request is currently being handled.

| Listener service | File | Listens to | What it does |
|---|---|---|---|
| payment-service | `services/payment-service/src/main/java/com/quickcart/payment/messaging/EventConsumer.java` | `order-events` | On `ORDER_CREATED`, creates a pending payment record. |
| inventory-service | `services/inventory-service/src/main/java/com/quickcart/inventory/messaging/OrderEventConsumer.java` | `order-events` | Reserves stock on order create; releases stock on cancel/payment failure. |
| order-service | `services/order-service/src/main/java/com/quickcart/order/messaging/PaymentEventConsumer.java` | `payment-events` | Updates order status to `PAID` or `PAYMENT_FAILED`. |
| order-service | `services/order-service/src/main/java/com/quickcart/order/messaging/DeliveryEventConsumer.java` | `delivery-events` | Marks an order delivered after delivery-service confirms delivery. |
| delivery-service | `services/delivery-service/src/main/java/com/quickcart/delivery/messaging/OrderEventConsumer.java` | `payment-events` | Assigns a demo delivery agent after `PAYMENT_SUCCESS`. |
| notification-service | `services/notification-service/src/main/java/com/quickcart/notification/messaging/EventConsumer.java` | `order-events`, `payment-events`, `delivery-events` | Creates notification records from business events. |
| audit-service | `services/audit-service/src/main/java/com/quickcart/audit/messaging/EventConsumer.java` | `order-events`, `payment-events`, `delivery-events`, `inventory-events`, `notification-events` | Logs events for audit learning. |
| analytics-service | `services/analytics-service/src/main/java/com/quickcart/analytics/messaging/EventConsumer.java` | `order-events`, `payment-events`, `delivery-events` | Receives business events for dashboard/analytics learning. |

## Background Things Running

Backend background work:

- Kafka listener containers from every `@KafkaListener`.
- Eureka client registration/heartbeat for services that register with Eureka.
- Redis cache expiration, refresh token expiration, and access-token blacklist expiration happen inside Redis.
- Spring Boot web server threads handle HTTP requests through controllers.

Frontend background work:

- `admin-ui/src/pages/Dashboard.jsx` polls dashboard data every 8 seconds.
- `admin-ui/src/pages/TablePage.jsx` polls table endpoints every 8 seconds.
- `customer-ui/src/lib/cart.js` emits a browser event when cart state changes so the cart badge updates.

There is no WebSocket/SSE implementation yet. The admin dashboard is near-real-time by polling, not push-based.

## Redis Usage

| Service | File | Redis use |
|---|---|---|
| auth-service | `services/auth-service/src/main/java/com/quickcart/auth/api/AuthController.java` | Stores refresh tokens as `auth:refresh:<token> -> email`, stores the active user refresh token as `auth:user-refresh:<email> -> token`, blacklists revoked refresh tokens as `auth:refresh:blacklist:<token>`, and stores blacklisted access tokens on logout as `auth:blacklist:<token>`. |
| gateway-service | `services/gateway-service/src/main/java/com/quickcart/gateway/security/JwtAuthenticationFilter.java` | Checks `auth:blacklist:<access-token>` before accepting a JWT. |
| catalog-service | `services/catalog-service/src/main/java/com/quickcart/catalog/config/RedisConfig.java` | Configures Redis-backed Spring cache annotations. |
| catalog-service | `services/catalog-service/src/main/java/com/quickcart/catalog/service/ProductService.java` | Caches product list and individual products; invalidates cache on product update/deactivation. |

Redis should be treated as temporary fast state, not the source of truth. MySQL-backed service databases remain the source of truth for users, products, orders, payments, deliveries, and notifications.

## Cookies And Auth Ownership

Current demo:

- Access token is kept in frontend `localStorage`.
- Refresh token is kept in frontend `sessionStorage`.
- Customer cart is kept in `localStorage` because cart contents are non-secret convenience state.

Production target:

- `auth-service` should own refresh-cookie creation.
- Login and refresh should set the refresh token as `Secure; HttpOnly; SameSite=Lax` or `SameSite=Strict`.
- JavaScript cannot create HttpOnly cookies, so this must be done by `auth-service` in the HTTP response.
- `gateway-service` must configure CORS with explicit origins and `allowCredentials(true)` if browser cookies are sent cross-origin.

Current backend refresh-session behavior:

- `auth-service` keeps one active refresh token per user with `auth:user-refresh:<email>`.
- Repeated login for the same account reuses the active refresh token instead of creating unlimited tokens.
- Refresh validates that the token exists, is not refresh-blacklisted, and is still the active token for that user.
- Logout deletes the active refresh token and blacklists it for its remaining TTL.
- The UI only reacts to `401`: call refresh, save the new access token, retry the original request once, then logout if refresh fails.

Do not store users, products, orders, or searched-product history in cookies. Store those in services. Use cookies only for small state such as session id/refresh token, consent choice, language, or UI preference.

## Order Placed To Admin Dashboard

Current flow:

```text
customer-ui Cart
  -> POST /api/orders through gateway-service
  -> order-service saves CustomerOrder in its database
  -> order-service publishes ORDER_CREATED to Kafka order-events
  -> payment-service creates pending payment in background
  -> inventory-service reserves stock in background
  -> notification/audit/analytics consume the same event in background
  -> admin-ui dashboard/table poll gateway every 8 seconds
  -> gateway validates admin JWT and proxies to order-service
  -> admin sees new order on the next poll
```

How fast is "ASAP" right now:

- Order list/dashboard reflection is usually within the next admin polling interval, currently 8 seconds.
- Kafka side effects may happen quickly, but each listener is independent and eventually consistent.
- If order-service is running but Kafka is down, the order can still be saved, but downstream side effects will not happen.

Production upgrade for true instant dashboard:

1. order-service writes order and outbox row in one DB transaction.
2. Outbox publisher sends `ORDER_CREATED`.
3. analytics-service consumes Kafka and updates Redis dashboard counters.
4. gateway exposes Server-Sent Events or WebSocket.
5. admin-ui subscribes and updates immediately without waiting for the 8-second poll.

## What To Watch While Running

When testing one placed order, watch these pieces:

- `customer-ui`: Cart page creates order.
- `gateway-service`: proxy/audit logs show `/api/orders`.
- `order-service`: saves order and publishes `ORDER_CREATED`.
- `payment-service`: listener consumes `ORDER_CREATED`.
- `inventory-service`: listener consumes `ORDER_CREATED`.
- `notification-service`, `audit-service`, `analytics-service`: listeners consume event fan-out.
- `admin-ui`: Orders table and dashboard update on their next poll.

## Study Shortcut

Start with this order path:

1. `customer-ui/src/pages/Cart.jsx`
2. `customer-ui/src/lib/api.js`
3. `services/gateway-service/src/main/java/com/quickcart/gateway/api/ProxyController.java`
4. `services/order-service/src/main/java/com/quickcart/order/api/OrderController.java`
5. `services/order-service/src/main/java/com/quickcart/order/service/OrderService.java`
6. `services/order-service/src/main/java/com/quickcart/order/service/OrderEventPublisher.java`
7. Kafka listener files listed above
8. `admin-ui/src/pages/Dashboard.jsx`
9. `admin-ui/src/pages/TablePage.jsx`
