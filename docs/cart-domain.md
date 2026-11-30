# Cart Domain

## Cart

Represents a user's shopping cart.

| Attribute | Type | Description |
|---|---|---|
| `id` | `UUID` | Cart identifier |
| `userId` | `UUID` | Associated user |
| `items` | `List<CartItem>` | Products in the cart |
| `createdAt` | `Instant` | Creation timestamp |
| `updatedAt` | `Instant` | Last modification timestamp |

## CartItem

Represents a product within a cart.

| Attribute | Type | Description |
|---|---|---|
| `productId` | `UUID` | Product identifier |
| `quantity` | `int` | Requested quantity |

## Business Rules

The following rules define the intended cart behavior. The current model contains the data fields but does not yet implement or enforce these operations and validations.

- A cart can contain multiple products.
- A product must appear only once per cart.
- Adding an existing product increases its quantity.
- Updating a quantity replaces the existing quantity.
- Quantity must be greater than zero.
- Removing a product does not delete the cart.
- Cart Service does not store product prices.
- Cart Service does not reserve inventory.
