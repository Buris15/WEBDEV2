# Pet Veterinary Clinic — Week 18 API Reference

This reference is based on the controllers and security configuration in the supplied Week 17 source archive. Recheck it against the pushed `finals` branch before submission.

The static frontend is served by Spring Boot at the same origin. Data routes under `/api/**` require a signed-in application session except the CSRF bootstrap and login endpoints. Mutating requests require the current CSRF token in the `X-CSRF-TOKEN` header.

## 1. Authentication and session

| Method | Route | Access | Purpose |
|---|---|---|---|
| `GET` | `/api/auth/csrf` | Anonymous | Returns CSRF `headerName` and `token`. |
| `POST` | `/api/auth/login` | Anonymous + CSRF | Form login using `username` and `password`; successful response returns username and roles; invalid credentials return 401. |
| `GET` | `/api/auth/me` | Authenticated | Returns current username and role names. |
| `POST` | `/api/auth/logout` | Authenticated + CSRF | Invalidates the session and deletes `JSESSIONID`. |

The configured CSRF header is `X-CSRF-TOKEN`. Obtain the token from `/api/auth/csrf` and send the current value on state-changing browser requests. Do not expose MySQL credentials to the frontend.

## 2. Pet endpoints

`PetWriteRequest` fields:

| Field | Requirement |
|---|---|
| `microchipNumber` | Required, maximum 50 characters |
| `name` | Required, maximum 100 characters |
| `species` | Required, maximum 50 characters |
| `breed` | Required, maximum 100 characters |
| `age` | Required integer, minimum 0 |
| `ownerId` | Required owner identifier |

| Method | Route | Role | Success |
|---|---|---|---|
| `GET` | `/api/pets` | Reader or Manager | 200; list of pets |
| `POST` | `/api/pets` | Manager | 201; created pet |
| `GET` | `/api/pets/{id}` | Reader or Manager | 200; one pet, or 404 if missing |
| `PUT` | `/api/pets/{id}` | Manager | 200; updated pet |
| `DELETE` | `/api/pets/{id}` | Manager | 204; deletion; history/relationship conflicts are rejected |
| `GET` | `/api/pets/species?name={species}` | Reader or Manager | 200; filtered list |
| `GET` | `/api/pets/search?keyword={text}` | Reader or Manager | 200; pet name search |
| `GET` | `/api/pets/species-list` | Reader or Manager | 200; distinct species names |
| `POST` | `/api/pets/batch` | Manager | 201; transactional batch response |

## 3. Paginated pet read endpoints

| Method | Route | Role | Purpose |
|---|---|---|---|
| `GET` | `/api/v1/pets?page=0&size=10&sort=name,asc` | Reader or Manager | Returns a Spring Data page. Default size is 10 and default sorting is pet name ascending. |
| `GET` | `/api/v1/pets/{id}` | Reader or Manager | Pet detail, owner information, appointment summaries, and vaccination summaries; 404 if missing. |

## 4. Relationship and availability lookups

| Method | Route | Role | Purpose |
|---|---|---|---|
| `GET` | `/api/owners` | Reader or Manager | Owner selection options |
| `GET` | `/api/veterinarians` | Reader or Manager | Veterinarian selection options |
| `GET` | `/api/vet-availability?date=YYYY-MM-DD` | Reader or Manager | Veterinarian/date availability and remaining slot information; past dates return 400 |

## 5. Appointment endpoints

`AppointmentWriteRequest` fields:

| Field | Requirement |
|---|---|
| `appointmentDate` | Required; today or a future date |
| `reasonForVisit` | Required; maximum 255 characters |
| `petId` | Required pet identifier |
| `vetId` | Required veterinarian identifier |

| Method | Route | Role | Success |
|---|---|---|---|
| `GET` | `/api/appointments` | Reader or Manager | 200; appointments ordered by appointment date and ID |
| `GET` | `/api/appointments/{id}` | Reader or Manager | 200; one appointment, or 404 |
| `POST` | `/api/appointments` | Manager | 201; creates appointment and reserves an available slot transactionally |
| `PUT` | `/api/appointments/{id}` | Manager | 200; updates appointment and capacity transactionally |
| `DELETE` | `/api/appointments/{id}` | Manager | 204; cancels appointment and restores capacity transactionally |

## 6. Status and error behavior

| Status | Meaning |
|---:|---|
| 200 | Successful read, update, login, or logout |
| 201 | Successful create or batch create |
| 204 | Successful delete/cancel with no response body |
| 400 | Request validation failure or invalid date/query input |
| 401 | No authenticated session or invalid login |
| 403 | Insufficient role or missing/invalid CSRF token |
| 404 | Requested pet or appointment does not exist |
| 409 | Duplicate/referential conflict or unavailable capacity, when mapped by the application |

`ApiExceptionHandler` formats validation, request-status, and data-integrity errors as JSON with `status`, `error`, and `message`. Security failures are also returned as JSON by `SecurityConfig`.

## 7. Reports

The inspected application source does not define a dedicated `/api/reports` endpoint. Reports are supplied as SQL views in the paired INFOMAN1 release, including `vw_appointment_overview` and `vw_pet_vaccination_history` where those views are included in the final schema. Query the exact views from MySQL Workbench; do not document an API route unless a controller is added and verified.
