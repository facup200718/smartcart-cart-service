# Redis Persistence

## Storage

Cart Service uses Redis as its persistence layer.

Spring Data Redis repositories manage cart persistence through `CartRepository`.

## Key Configuration

- Redis host: `localhost` (configured in `src/main/resources/application.yaml`)
- Redis port: `6379` (configured in `src/main/resources/application.yaml`)
- Key prefix: `carts` (declared by `@RedisHash` on `Cart`)
- Cart expiration: `86400` seconds (24 hours, declared by `@RedisHash`)

## Expiration

Carts expire after 24 hours. Spring Data Redis applies the configured TTL when the cart is saved; saving it again refreshes the expiration period.

## Stored Data

Each cart stores:

- Cart ID
- User ID
- Product IDs
- Product quantities
- Creation timestamp
- Last modification timestamp

Product descriptions, prices and inventory quantities are not stored.
