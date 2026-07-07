# Redis Usage

Redis is used for fast temporary data, not as the main database.

## 1. JWT blacklist

When the user logs out, the JWT is placed in Redis until it naturally expires.

```text
blacklist:jwt:<tokenId> → expires in 15 minutes
```

## 2. Refresh token storage

```text
refresh:user:<userId>:<tokenId> → expires in 7 days
```

This lets you revoke refresh tokens during logout or suspicious activity.

## 3. Login rate limiting

```text
login:failed:<email> → count, expires in 15 minutes
```

After 5 failures, auth-service blocks login temporarily.

## 4. Product cache

```text
catalog:products:home → cached product list, expires in 10 minutes
```

When store manager updates product, catalog-service evicts the cache.

## 5. Admin dashboard cache

```text
dashboard:today:orders
dashboard:today:revenue
dashboard:failed-payments
```

Analytics service updates these from Kafka events. Admin dashboard reads fast metrics without heavy SQL queries.
