# Kafka Event Flows

Kafka is used where one business action should trigger many independent reactions.

## Main topics

```text
order-events
payment-events
delivery-events
notification-events
audit-events
inventory-events
```

## Order flow

```text
Customer places order
↓
order-service saves order as PENDING_PAYMENT
↓
order-service publishes ORDER_CREATED
↓
payment-service consumes ORDER_CREATED and creates payment attempt
notification-service consumes ORDER_CREATED and sends confirmation
audit-service consumes ORDER_CREATED and stores audit log
analytics-service consumes ORDER_CREATED and updates dashboard counters
```

## Payment flow

```text
payment-service publishes PAYMENT_SUCCESS or PAYMENT_FAILED
↓
order-service consumes payment event and updates order status
notification-service sends customer message
audit-service records event
analytics-service updates revenue metrics
```

## Delivery flow

```text
DELIVERY_ASSIGNED
DELIVERY_PICKED_UP
DELIVERY_COMPLETED
```

These events update order status, notify customer, and feed admin dashboard.

## Important real-world problems

Kafka consumers must be idempotent. Same event can be consumed twice, so use `eventId` to avoid duplicate processing.

Use dead-letter topics for failed events:

```text
order-events.DLT
payment-events.DLT
delivery-events.DLT
```
