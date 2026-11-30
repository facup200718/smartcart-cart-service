# Cart API

Base URL: `/api/v1/carts`

## Endpoints

| Method | Endpoint | Description | Success |
|---|---|---|---|
| POST | `/` | Create cart | 201 |
| GET | `/{cartId}` | Retrieve cart | 200 |
| POST | `/{cartId}/items` | Add product | 200 |
| PATCH | `/{cartId}/items/{productId}` | Update quantity | 200 |
| DELETE | `/{cartId}/items/{productId}` | Remove product | 200 |
| DELETE | `/{cartId}/items` | Clear cart | 200 |

## Create cart

Creates a new cart without associating it with a user.

**Request:**

```http
POST /api/v1/carts
```

No request body is required.

**Response:**

```json
{
  "id": "UUID-generated",
  "userId": null,
  "items": [],
  "createdAt": "2026-11-30T18:00:00Z",
  "updatedAt": "2026-11-30T18:00:00Z"
}
```

## Add product request

```json
{
  "productId": "UUID",
  "quantity": 2
}
```

## Update quantity request

```json
{
  "quantity": 5
}
```

## Error responses

| Status | Description |
|---|---|
| 400 | Invalid request or quantity |
| 404 | Cart or product not found in cart |
| 500 | Unexpected server error |