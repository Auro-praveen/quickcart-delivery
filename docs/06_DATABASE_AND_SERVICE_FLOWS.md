# Database Tables and Service Flows

This project is structured as a microservices learning demo. Each service owns
its own database schema. Services do not create foreign keys into another
service database. They store reference IDs, then communicate through REST or
Kafka events.

## Why reference IDs instead of cross-service foreign keys?

An order needs a `customerId`, a payment needs an `orderId`, delivery needs an
`orderId`, and notification may store `orderId`, `paymentId`, `deliveryId`,
`customerId`, and `itemIds`.

Those IDs are copied into the local table as references. This keeps each service
deployable and recoverable on its own. If payment-service is down, order-service
can still keep the order and publish an event. Payment can catch up later.

## Service tables

### auth-service

- `user_accounts`
- `user_roles`

Owns login identity, password hash, roles, active flag, created time, updated
time, and last login time.

### user-service

- `customer_profiles`
- `customer_addresses`

Owns customer profile details and delivery addresses. It stores `userId` from
auth-service as a reference.

### catalog-service

- `products`

Owns product data such as SKU, name, category, description, and price.

### inventory-service

- `inventory_items`

Owns stock counts. It stores SKU references from catalog-service. When
order-service emits `ORDER_CREATED`, inventory reserves stock.

### order-service

- `customer_orders`
- `order_line_items`

Owns order lifecycle. An order starts as `PENDING_PAYMENT`, becomes `PAID` after
payment-service emits `PAYMENT_SUCCESS`, and becomes `DELIVERED` after
delivery-service emits `DELIVERY_DELIVERED`.

### payment-service

- `payments`

Owns payment records. It stores `orderId` as a reference and publishes
`PAYMENT_SUCCESS` or `PAYMENT_FAILED`.

### delivery-service

- `delivery_assignments`

Owns delivery assignment and delivery status. It stores `orderId` and customer
snapshot fields, then emits delivery events.

### notification-service

- `notification_messages`
- `notification_item_refs`

Owns customer messages created from order, payment, and delivery events.

### gateway-service

- `gateway_audit_logs`

A gateway database is not required for routing, but it is useful for audit logs,
request tracing, client policy, and rate limiting. The gateway must not store
business records like orders or payments.

## Happy path event flow

```text
customer-ui creates order
order-service saves order as PENDING_PAYMENT
order-service publishes ORDER_CREATED
inventory-service reserves stock
payment-service creates pending payment
admin/support marks payment success
payment-service publishes PAYMENT_SUCCESS
order-service marks order PAID
order-service publishes PAYMENT_SUCCESS to order-events
delivery-service assigns an agent
delivery-service publishes DELIVERY_ASSIGNED
delivery agent marks delivery DELIVERED
delivery-service publishes DELIVERY_DELIVERED
order-service marks order DELIVERED
notification-service records messages throughout the flow
admin dashboard polls gateway and shows fresh state
```

## Failure handling pattern

- Use events for async work.
- Store enough IDs in each event payload for the consumer to update its own DB.
- Make consumers idempotent in production by storing processed `eventId` values.
- Prefer retries/dead-letter topics when downstream processing fails.
- Use gateway audit logs for edge-level debugging, not business truth.
