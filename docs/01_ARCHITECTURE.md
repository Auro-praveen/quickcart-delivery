# Architecture

## High-level architecture

```text
Customer UI (Vite React)       Admin UI (Vite React)
        \                         /
         \                       /
              API Gateway
                  |
 --------------------------------------------------
 | Auth | Users | Catalog | Inventory | Orders |
 | Payment | Delivery | Notification | Audit | Analytics |
 --------------------------------------------------
                  |
    MySQL databases per service + Redis + Kafka
```

## Service ownership

| Service | Owns | Does not own |
|---|---|---|
| auth-service | login, JWT, refresh tokens | customer profile details |
| user-service | users, roles, addresses | passwords/tokens |
| catalog-service | products, categories, public product info | stock quantities |
| inventory-service | stock, reservations, low-stock alerts | order lifecycle |
| order-service | carts, checkout, order status | payments, delivery execution |
| payment-service | payment attempts, refunds | order item list |
| delivery-service | assignment, pickup, delivery tracking | payment decisions |
| notification-service | email/SMS/push records | business decisions |
| audit-service | immutable event logs | current business state |
| analytics-service | dashboard metrics | source-of-truth records |

## Why no cross-database foreign keys?

Each microservice owns its database. Other services store IDs and snapshots.

Example: `order-service` stores `customerId`, but it does not join directly to `user_db.users`.

This avoids hidden coupling but means you must handle delete/update carefully using soft deletes and events.

## Event-driven design

Order creation does not directly call payment, notification, audit, and analytics services one by one. It publishes an event:

```text
ORDER_CREATED → Kafka → payment-service, notification-service, audit-service, analytics-service
```

This is where Kafka is useful.
