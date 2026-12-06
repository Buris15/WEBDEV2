# Lab 11 — Answer Template

**Course:** Web Development 2 &nbsp;|&nbsp; **Week:** 11 &nbsp;|&nbsp; **Lab:** Capstone Milestone 3

> **Instructions:** Fill in each section with links to your code and screenshots/recordings. Do not paste full file contents here — link to the file in your repository instead. Submit your GitHub repository URL to Moodle.

---

## Student Information

| Field | Value |
|---|---|
| Name | Adrian D. Lacsamana |
| Student ID | 2510955 |
| GitHub Repository URL | https://github.com/Buris15/WEBDEV2 |
| Branch (if not `main`) | `week11` |

---

## Task 1 — Input Validation on DTOs

**DTO files with annotations** *(link to files in your repo)*:

- `CreatePigRequest.java`: [src/main/java/com/example/webdev2/dto/CreatePigRequest.java](src/main/java/com/example/webdev2/dto/CreatePigRequest.java)
- `UpdatePigRequest.java`: [src/main/java/com/example/webdev2/dto/UpdatePigRequest.java](src/main/java/com/example/webdev2/dto/UpdatePigRequest.java)
- `PatchPigRequest.java`: [src/main/java/com/example/webdev2/dto/PatchPigRequest.java](src/main/java/com/example/webdev2/dto/PatchPigRequest.java)

**Evidence of 400 response for missing field:**

> After running the Postman request **Validation Error — Missing Name**, paste the actual JSON response body here. Do not use an expected/example response as evidence:

```json
// TODO: paste the actual 400 response from your running API
```

---

## Task 2 — Global Exception Handler

**Files created:**

- `GlobalExceptionHandler.java`: [src/main/java/com/example/webdev2/exception/GlobalExceptionHandler.java](src/main/java/com/example/webdev2/exception/GlobalExceptionHandler.java)
- `ErrorResponse.java`: [src/main/java/com/example/webdev2/dto/ErrorResponse.java](src/main/java/com/example/webdev2/dto/ErrorResponse.java)
- `ResourceNotFoundException.java`: [src/main/java/com/example/webdev2/exception/ResourceNotFoundException.java](src/main/java/com/example/webdev2/exception/ResourceNotFoundException.java)

**Evidence — 404 response:**

> Run **Not Found — Non-existent Pig** in Postman and paste the actual response body:

```json
// TODO: paste the actual 404 response from your running API
```

**Evidence — 400 response with field errors:**

> Paste the actual 400 response from **Validation Error — Missing Name**, including its `errors` array:

```json
// TODO: paste the actual 400 response with the errors array
```

---

## Task 3 — CORS Configuration

**File created:**

- `WebConfig.java`: [src/main/java/com/example/webdev2/config/WebConfig.java](src/main/java/com/example/webdev2/config/WebConfig.java)

**Evidence — CORS headers present:**

> Paste the curl output or describe the browser Network tab result showing `Access-Control-Allow-Origin`:

```
// TODO: run the curl.exe OPTIONS command from WEEK11_GUIDE.md and paste the output showing Access-Control-Allow-Origin: http://localhost:3000
```

---

## Task 4 — Pagination and Filtering

**Files updated:**

- Repository method added: [PigRepository.java](src/main/java/com/example/webdev2/repository/PigRepository.java) — `findByBreedContainingIgnoreCase(String breed, Pageable pageable)`.
- Service method updated: [PigService.java](src/main/java/com/example/webdev2/service/PigService.java) — returns `Page<PigDTO>`, caps page size at 100, and applies the optional breed filter.
- Controller method updated: [PigController.java](src/main/java/com/example/webdev2/controller/PigController.java) — `GET /api/pigs` accepts page, size, sort, direction, and breed.

**Evidence — paginated response:**

> Paste the actual JSON response for `GET /api/pigs?page=0&size=5&sort=name%2Casc`:

```json
// TODO: paste the actual paginated response, including totalElements, totalPages, size, and content
```

**Evidence — filtered response:**

> Paste the actual JSON response for `GET /api/pigs?breed=Landrace`:

```json
// TODO: paste the actual filtered page response
```

**Evidence — max size cap:**

> What response did you get when you requested `?size=999`? What was the actual page size in the metadata?

```
// TODO: run GET /api/pigs?size=999 and record the actual returned size metadata (must be 100 or less)
```

---

## Task 5 — Documentation and Test Collection

**Files committed:**

- `API.md` location in repo: [API.md](API.md)
- `api_tests.json` location in repo: [api_tests.json](api_tests.json)

**Test collection run evidence:**

> Paste a screenshot link or describe the test run result (e.g., "5/5 requests passed"):

```
// TODO: import api_tests.json into Postman, run the full collection in order, and insert your actual result (for example, X/X tests passed) plus a screenshot link.
```

**List the requests in your collection:**

| Request name | Method | Path | Expected status |
|---|---|---|---|
| Create Pig | POST | `/api/pigs` | 201 |
| Get All Pigs | GET | `/api/pigs` | 200 |
| Paginated Pigs | GET | `/api/pigs?page=0&size=5&sort=name,asc` | 200 |
| Filter Pigs by Breed | GET | `/api/pigs?breed=Landrace` | 200 |
| Get Pig by ID | GET | `/api/pigs/{id}` | 200 |
| Update Pig | PUT | `/api/pigs/{id}` | 200 |
| Partially Update Pig | PATCH | `/api/pigs/{id}` | 200 |
| Validation Error | POST | `/api/pigs` | 400 |
| Non-existent Pig | GET | `/api/pigs/999999999` | 404 |
| Maximum Page Size | GET | `/api/pigs?size=999` | 200 |
| Delete Pig | DELETE | `/api/pigs/{id}` | 204 |

---

## Reflection

> In 2–3 sentences: which of the five topics from Week 11 had the biggest impact on your capstone API? What surprised you most when implementing it?

**Suggested reflection — personalize this after you run the lab:** Input validation and the global exception handler had the biggest impact because they make the API reject invalid data and return predictable error responses. I was surprised that pagination can return useful metadata such as the total number of records and pages, while still limiting how many records are returned in one request.
