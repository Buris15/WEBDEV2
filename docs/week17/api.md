# WEBDEV2 Week 17 — API Reference

The frontend is served from the Spring Boot application at the same origin. All `/api/**` data routes require an authenticated session except the CSRF bootstrap and login endpoints. Mutating requests require a valid CSRF token in the `X-CSRF-TOKEN` header.

## Authentication and session

| Method | Route | Access | Purpose / response |
|---|---|---|---|
| `GET` | `/api/auth/csrf` | Anonymous | Returns `headerName` and `token`; use the returned header name (configured as `X-CSRF-TOKEN`) for state-changing requests. |
| `POST` | `/api/auth/login` | Anonymous + CSRF | Spring Security form login. Send `application/x-www-form-urlencoded` fields `username` and `password`. Returns `200` with `{ "username": "...", "roles": ["MANAGER"] }` on success; `401` on invalid credentials. |
| `GET` | `/api/auth/me` | Authenticated | Returns the current username and role names. Anonymous request returns `401`. |
| `POST` | `/api/auth/logout` | Any authenticated role + CSRF | Invalidates the HTTP session and deletes `JSESSIONID`; returns `200` with a sign-out message. |

The browser must keep the session cookie and refresh/read a valid CSRF token after authentication as the frontend does. Do not send database credentials to the browser.

## Pet endpoints

`PetWriteRequest` fields: `microchipNumber` (required, max 50), `name` (required, max 100), `species` (required, max 50), `breed` (required, max 100), `age` (required integer, minimum 0), and `ownerId` (required integer identifier).

| Method | Route | Role | Success |
|---|---|---|---|
| `GET` | `/api/pets` | Reader or Manager | `200`, list of `PetResponse` records. |
| `POST` | `/api/pets` | Manager | `201`, created `PetResponse`. |
| `GET` | `/api/pets/{id}` | Reader or Manager | `200`, one `PetResponse`; missing pet is `404`. |
| `PUT` | `/api/pets/{id}` | Manager | `200`, updated `PetResponse`. |
| `DELETE` | `/api/pets/{id}` | Manager | `204` with no response body. Pet history/relationship conflicts are rejected rather than silently removed. |
| `GET` | `/api/pets/species?name={species}` | Reader or Manager | `200`, filtered list. |
| `GET` | `/api/pets/search?keyword={text}` | Reader or Manager | `200`, name-search list. |
| `GET` | `/api/pets/species-list` | Reader or Manager | `200`, distinct species names. |
| `POST` | `/api/pets/batch` | Manager | `201` if the transactional batch completes. |

`PetResponse` fields are `id`, `microchipNumber`, `name`, `species`, `breed`, `age`, and `ownerId`.

## Paginated pet read endpoints

| Method | Route | Role | Purpose |
|---|---|---|---|
| `GET` | `/api/v1/pets?page=0&size=10&sort=name,asc` | Reader or Manager | Returns a Spring Data `Page` of pet list items. Default page size is 10 and default sort is pet name ascending. |
| `GET` | `/api/v1/pets/{id}` | Reader or Manager | Returns pet details, owner name/phone, appointment summaries and vaccination summaries. Missing ID returns `404`. |

## Relationship and availability lookups

| Method | Route | Role | Response fields |
|---|---|---|---|
| `GET` | `/api/owners` | Reader or Manager | Owner choices: ID, full name and phone number. |
| `GET` | `/api/veterinarians` | Reader or Manager | Veterinarian choices: ID, full name and specialization. |
| `GET` | `/api/vet-availability?date=YYYY-MM-DD` | Reader or Manager | Veterinarian ID/name/specialization, date, total slots and available slots. Past dates return `400`. |

## Appointment endpoints

`AppointmentWriteRequest` fields: `appointmentDate` (required, today or future), `reasonForVisit` (required, max 255), `petId` (required) and `vetId` (required).

| Method | Route | Role | Success |
|---|---|---|---|
| `GET` | `/api/appointments` | Reader or Manager | `200`, appointments ordered by appointment date and ID. |
| `GET` | `/api/appointments/{id}` | Reader or Manager | `200`, one appointment; missing ID returns `404`. |
| `POST` | `/api/appointments` | Manager | `201`, appointment created and one veterinarian/date slot reserved in the same transaction. |
| `PUT` | `/api/appointments/{id}` | Manager | `200`, appointment updated; capacity changes are applied atomically. |
| `DELETE` | `/api/appointments/{id}` | Manager | `204`; appointment removed and its reserved slot restored in one transaction. |

`AppointmentResponse` fields: `id`, `appointmentDate`, `reasonForVisit`, `petId`, `petName`, `vetId`, and `veterinarianName`.

## Report and filtering notes

The API provides pet species/name filters and paginated pet reads. SQL report views belong to the paired INFOMAN1 schema release; this application source does not define a separate `/api/reports` controller route. Verify report output using the view names and SQL documented by the matching INFOMAN1 release (including `vw_appointment_overview` and `vw_pet_vaccination_history` where included). Do not document a report URL unless a report controller is added and verified.

## Status and error behavior

| Status | Meaning in this API |
|---:|---|
| `200` | Successful read, update, login, or logout. |
| `201` | Successful create or batch create. |
| `204` | Successful delete/cancel with no response body. |
| `400` | Request validation failure or invalid date/query input. |
| `401` | No authenticated session or invalid login. |
| `403` | Insufficient role or missing/invalid CSRF token. |
| `404` | Requested pet/appointment does not exist. |
| `409` | Duplicate/referential conflict, missing schedule, or unavailable capacity. |

Validation and domain errors are returned as JSON with `status`, `error`, and `message` fields when handled by the application advice. Security errors also return JSON messages. Always use actual response bodies from a live test when updating examples.
