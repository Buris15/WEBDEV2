# Product Catalog API Documentation

Base URL: `http://localhost:8080`

Content type for request bodies: `application/json`.

## Data models

### CategoryRequestDTO

| Field | Type | Required | Rules |
|---|---|---:|---|
| `name` | string | Yes | 2–50 characters; must not be blank; unique |
| `description` | string | No | Maximum 255 characters |

### ProductRequestDTO

| Field | Type | Required | Rules |
|---|---|---:|---|
| `name` | string | Yes | 2–100 characters; must not be blank |
| `sku` | string | Yes | Unique; uppercase letters/numbers with optional hyphens, e.g. `PROD-101` |
| `price` | decimal | Yes | At least `1.00` |
| `stockQuantity` | integer | Yes | Zero or greater |
| `status` | string | No | `ACTIVE` or `DISCONTINUED`; defaults to `ACTIVE` |
| `categoryId` | integer | Yes | Existing category ID |

Product responses include the category ID and category name. Entities are not returned directly.

## Category endpoints

### GET `/api/categories`

Returns all categories.

**Responses:** `200 OK`.

**Example response:**

```json
[
  {
    "id": 1,
    "name": "Electronics",
    "description": "Electronic devices and accessories"
  }
]
```

### POST `/api/categories`

Creates a category.

**Request body:**

```json
{
  "name": "Electronics",
  "description": "Electronic devices and accessories"
}
```

**Responses:** `201 Created` with the created category and a `Location` header; `400 Bad Request` for invalid fields; `409 Conflict` for a duplicate category name.

### GET `/api/categories/{id}`

Returns one category by ID.

**Responses:** `200 OK`; `404 Not Found` if the category does not exist.

**Example response:**

```json
{
  "id": 1,
  "name": "Electronics",
  "description": "Electronic devices and accessories"
}
```

### PUT `/api/categories/{id}`

Replaces a category's name and description.

**Request body:** same fields as `POST /api/categories`.

**Responses:** `200 OK`; `400 Bad Request`; `404 Not Found`; `409 Conflict` for duplicate names.

### DELETE `/api/categories/{id}`

Deletes a category only when no products are assigned to it.

**Responses:** `204 No Content`; `404 Not Found`; `409 Conflict` if products still use the category.

## Product endpoints

### GET `/api/products`

Returns a paginated product list.

**Query parameters:**

| Parameter | Default | Description |
|---|---|---|
| `page` | `0` | Zero-based page index |
| `size` | `20` | Requested page size; maximum is capped at `50` |
| `sort` | `id,asc` | Sort property and direction, e.g. `name,asc` |
| `categoryId` | none | Optional category filter |
| `status` | none | Optional `ACTIVE` or `DISCONTINUED` filter |

**Example request:** `GET /api/products?page=0&size=2&sort=name,asc`

**Responses:** `200 OK`; `404 Not Found` if a supplied `categoryId` does not exist.

**Example response shape:**

```json
{
  "content": [
    {
      "id": 1,
      "name": "Wireless Mouse",
      "sku": "PROD-101",
      "price": 599.00,
      "stockQuantity": 25,
      "status": "ACTIVE",
      "categoryId": 1,
      "categoryName": "Electronics"
    }
  ],
  "totalElements": 1,
  "totalPages": 1,
  "size": 2,
  "number": 0,
  "first": true,
  "last": true,
  "numberOfElements": 1,
  "empty": false
}
```

Spring Data also returns `pageable` and `sort` metadata.

### POST `/api/products`

Creates a product assigned to an existing category.

**Request body:**

```json
{
  "name": "Wireless Mouse",
  "sku": "PROD-101",
  "price": 599.00,
  "stockQuantity": 25,
  "status": "ACTIVE",
  "categoryId": 1
}
```

The `status` field may be omitted; new products default to `ACTIVE`.

**Responses:** `201 Created` with the created product and a `Location` header; `400 Bad Request` for invalid fields; `404 Not Found` if the category does not exist; `409 Conflict` for a duplicate SKU.

### GET `/api/products/{id}`

Returns one product by ID.

**Responses:** `200 OK`; `404 Not Found` if the product does not exist.

### PUT `/api/products/{id}`

Replaces a product's editable fields. The body uses the same fields as product creation. If `status` is omitted, it defaults to `ACTIVE`.

**Responses:** `200 OK`; `400 Bad Request`; `404 Not Found` for a missing product or category; `409 Conflict` for a duplicate SKU.

### DELETE `/api/products/{id}`

Deletes a product.

**Responses:** `204 No Content`; `404 Not Found` if the product does not exist.

## Standard error response

Validation errors return field-level details:

```json
{
  "status": 400,
  "message": "Validation failed. Check the errors for details.",
  "timestamp": "2026-12-10T10:00:00Z",
  "errors": [
    {
      "field": "name",
      "message": "Product name is required."
    }
  ]
}
```

Not-found and conflict responses use the same `status`, `message`, `timestamp`, and nullable `errors` fields. Generic unexpected errors return `500 Internal Server Error` with a safe message.

## Status code summary

| Code | Meaning |
|---|---|
| `200` | Successful read or update |
| `201` | Resource created |
| `204` | Resource deleted |
| `400` | Request body failed validation |
| `404` | Requested product or category does not exist |
| `409` | Duplicate unique value or category still contains products |
| `500` | Unexpected server error |
