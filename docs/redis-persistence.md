# Redis Persistence

## Storage

Cart Service uses Redis through Spring Data Redis.

The Cart entity is stored using the Redis keyspace `carts`.

## Configuration

- Host: localhost
- Port: 6379
- Keyspace: carts
- Expiration: 86400 seconds (24 hours)

## Expiration

Each cart has a 24-hour expiration configured through `@RedisHash`.

Saving a cart refreshes its expiration according to the configured entity TTL.

## Stored Data

- Cart ID
- User ID (nullable for guest carts)
- Product IDs
- Product quantities
- Creation timestamp
- Last modification timestamp

## Testing

Redis persistence and expiration are tested using Testcontainers and a real Redis container.

## Business Rules

- Cart Service does not reserve inventory.
- Cart Service does not store authoritative product prices.
- Product Service remains the source of truth for catalog data.