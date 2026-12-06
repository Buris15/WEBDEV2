# Week 11 — Pig REST API Documentation

**Base URL:** `http://localhost:8080`  
**Resource:** `/api/pigs`  
**Content type:** `application/json`

This API manages pig records in the Week 10 capstone project. The list endpoint returns Spring Data pagination metadata and supports an optional case-insensitive breed filter.

## Common error response

All handled API errors use this structure:

```json
{
  "status": 400,
  "message": "Validation failed",
  "timestamp": "2026-12-06T02:00:00Z",
  "errors": [
    {
      "field": "name",
      "message": "Name is required"
    }
  ]
}
```

`errors` is a list for field-level validation problems and is `null` for errors that do not have field-specific details.

## 1. List pigs (paginated)

**Method and path:** `GET /api/pigs`  
**Purpose:** Returns a page of pig records, optionally filtered by breed.

### Query parameters

| Parameter | Type | Required | Default | Description |
|---|---|---:|---|---|
| `page` | integer | No | `0` | Zero-based page number; must be 0 or greater. |
| `size` | integer | No | `20` | Page size; minimum 1 and maximum 100. Larger values are capped at 100. |
| `sort` | string | No | `id` | Entity field to sort by. Supports `field` or `field,asc` / `field,desc`. Allowed fields: `id`, `tagNumber`, `name`, `breed`, `weightKg`. |
| `direction` | string | No | `asc` | Sort direction when it is not supplied in `sort`; `asc` or `desc`. |
| `breed` | string | No | — | Case-insensitive partial match against the pig breed. |

### Example requests

```http
GET /api/pigs?page=0&size=5&sort=name,asc
GET /api/pigs?breed=Landrace
GET /api/pigs?size=999
```

### Success response — `200 OK`

The response is a Spring Data `Page` of `PigDTO` values. Pagination fields include `content`, `totalElements`, and `totalPages`.

```json
{
  "content": [
    {
      "id": 1,
      "tagNumber": "PIG-001",
      "name": "Bantay",
      "breed": "Landrace",
      "weightKg": 45.5
    }
  ],
  "pageable": {
    "pageNumber": 0,
    "pageSize": 5
  },
  "totalElements": 1,
  "totalPages": 1,
  "last": true,
  "first": true,
  "size": 5,
  "number": 0,
  "numberOfElements": 1,
  "empty": false
}
```

Other response codes:

- `400 Bad Request` — invalid page/size, unsupported sort field, or invalid direction.
- `500 Internal Server Error` — unexpected server-side failure.

## 2. Get a pig by ID

**Method and path:** `GET /api/pigs/{id}`  
**Purpose:** Returns the pig record with the supplied database ID.

### Path parameters

| Parameter | Type | Required | Description |
|---|---|---:|---|
| `id` | long | Yes | ID of the pig to retrieve. |

### Example request

```http
GET /api/pigs/1
```

### Success response — `200 OK`

```json
{
  "id": 1,
  "tagNumber": "PIG-001",
  "name": "Bantay",
  "breed": "Landrace",
  "weightKg": 45.5
}
```

Other response codes:

- `404 Not Found` — no pig exists with that ID.
- `500 Internal Server Error` — unexpected server-side failure.

## 3. Create a pig

**Method and path:** `POST /api/pigs`  
**Purpose:** Validates and saves a new pig record.

### Request body

| Field | Type | Required | Rules |
|---|---|---:|---|
| `tagNumber` | string | Yes | Must not be blank; maximum 50 characters; must be unique. |
| `name` | string | Yes | Must not be blank; maximum 100 characters. |
| `breed` | string | No | Maximum 50 characters. |
| `weightKg` | number | No | If supplied, must be at least 0.1 kg. |

### Example request

```http
POST /api/pigs
Content-Type: application/json
```

```json
{
  "tagNumber": "PIG-W11-001",
  "name": "Bantay",
  "breed": "Landrace",
  "weightKg": 45.5
}
```

### Success response — `201 Created`

The response includes a `Location` header pointing to the new resource and the created `PigDTO` in the body.

```json
{
  "id": 1,
  "tagNumber": "PIG-W11-001",
  "name": "Bantay",
  "breed": "Landrace",
  "weightKg": 45.5
}
```

Other response codes:

- `400 Bad Request` — required fields are blank/missing, a field exceeds its maximum length, or weight is below 0.1.
- `409 Conflict` — the tag number is already in use.
- `500 Internal Server Error` — unexpected server-side failure.

## 4. Replace a pig (full update)

**Method and path:** `PUT /api/pigs/{id}`  
**Purpose:** Replaces the pig's editable values using the supplied request body.

### Path parameters

| Parameter | Type | Required | Description |
|---|---|---:|---|
| `id` | long | Yes | ID of the pig to update. |

### Request body

Uses the `UpdatePigRequest` fields:

| Field | Type | Required for PUT | Rules |
|---|---|---:|---|
| `tagNumber` | string | Yes | Nonblank; maximum 50 characters; must be unique. |
| `name` | string | Yes | Nonblank; maximum 100 characters. |
| `breed` | string | No | Maximum 50 characters. |
| `weightKg` | number | No | If supplied, must be at least 0.1 kg. |

### Example request

```http
PUT /api/pigs/1
Content-Type: application/json
```

```json
{
  "tagNumber": "PIG-W11-001",
  "name": "Bantay Updated",
  "breed": "Duroc",
  "weightKg": 50.0
}
```

### Success response — `200 OK`

Returns the updated `PigDTO`.

Other response codes:

- `400 Bad Request` — required PUT fields are blank/missing or a supplied value fails validation.
- `404 Not Found` — no pig exists with that ID.
- `409 Conflict` — the tag number belongs to another pig.
- `500 Internal Server Error` — unexpected server-side failure.

## 5. Partially update a pig

**Method and path:** `PATCH /api/pigs/{id}`  
**Purpose:** Updates only the fields supplied in the request body.

### Path parameters

| Parameter | Type | Required | Description |
|---|---|---:|---|
| `id` | long | Yes | ID of the pig to update. |

### Request body

Uses the `PatchPigRequest` DTO. All fields are optional for PATCH, but at least one field must be provided. Supplied strings have the same length limits as PUT. A supplied `weightKg` must be at least 0.1.

### Example request

```http
PATCH /api/pigs/1
Content-Type: application/json
```

```json
{
  "weightKg": 55.0
}
```

### Success response — `200 OK`

Returns the updated `PigDTO`.

Other response codes:

- `400 Bad Request` — no fields were provided, a supplied required string is blank, or a supplied value fails validation.
- `404 Not Found` — no pig exists with that ID.
- `409 Conflict` — the tag number belongs to another pig.
- `500 Internal Server Error` — unexpected server-side failure.

## 6. Delete a pig

**Method and path:** `DELETE /api/pigs/{id}`  
**Purpose:** Deletes the pig record with the supplied ID.

### Path parameters

| Parameter | Type | Required | Description |
|---|---|---:|---|
| `id` | long | Yes | ID of the pig to delete. |

### Example request

```http
DELETE /api/pigs/1
```

### Success response — `204 No Content`

No response body is returned.

Other response codes:

- `404 Not Found` — no pig exists with that ID.
- `500 Internal Server Error` — unexpected server-side failure.

## CORS configuration

The API allows browser requests from `http://localhost:3000` for `/api/**`. It allows `GET`, `HEAD`, `POST`, `PUT`, `PATCH`, `DELETE`, and `OPTIONS`, accepts all request headers, and allows credentials.

Preflight verification command for Windows PowerShell:

```powershell
curl.exe -v -X OPTIONS http://localhost:8080/api/pigs -H "Origin: http://localhost:3000" -H "Access-Control-Request-Method: POST"
```

Expected response header:

```text
Access-Control-Allow-Origin: http://localhost:3000
```
