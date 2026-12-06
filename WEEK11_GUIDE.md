# Week 11 — Setup and Submission Guide

This project continues the Week 10 Spring Boot capstone. The existing Pig CRUD API remains the main resource; Week 11 adds validation, structured errors, CORS, pagination/filtering, API documentation, and a Postman collection.

## What's changed

- `CreatePigRequest`, `UpdatePigRequest`, and `PatchPigRequest` now use Bean Validation annotations. PUT uses a request DTO with required fields; PATCH has a separate DTO so omitted fields remain optional.
- `PigController` uses `@Valid` for every request body.
- `GlobalExceptionHandler` returns a consistent `ErrorResponse` for validation errors, not-found errors, existing business-rule errors, malformed JSON, and unexpected errors.
- `ResourceNotFoundException` is used by service methods when a pig ID does not exist.
- `WebConfig` configures CORS for `http://localhost:3000` on `/api/**`.
- `GET /api/pigs` returns a paginated response and accepts an optional `breed` filter.
- Page size is limited to 100; sort fields are allow-listed.
- `API.md` documents every Pig API endpoint.
- `api_tests.json` is a Postman v2.1 collection.
- The Week 10 answer sheet is preserved as `week10_answers.md`; `answers.md` is now the Week 11 answer template.

## Before running

1. Use JDK 17 or later.
2. Start the same local MariaDB/MySQL server you used for Week 10.
3. Check `src/main/resources/application.properties`. The Week 10 configuration is preserved:
   - JDBC URL: `jdbc:mariadb://localhost:3306/webdev2_week8`
   - Username: `root`
   - Password: empty by default
4. Make sure the database `webdev2_week8` exists. If your local Week 10 database uses another name or password, update the properties file to match your machine.

The project already includes Spring Boot Validation, Spring Data JPA, and a MariaDB driver in `pom.xml`.

## Run in VS Code on Windows

1. Extract the project ZIP.
2. Open the folder containing `pom.xml` in VS Code.
3. Start MySQL/MariaDB in XAMPP if that is your local database server.
4. Open Terminal in VS Code.
5. Run:

```powershell
.\mvnw.cmd clean spring-boot:run
```

6. Wait for the Spring Boot started message. The API runs on `http://localhost:8080`.

## Test with Postman

1. Open Postman.
2. Select **Import**.
3. Choose `api_tests.json` from the project root.
4. Open the imported collection named `Week11 - Adrian Lacsamana API`.
5. Confirm the collection variable `baseUrl` is `http://localhost:8080`.
6. Run the collection in its listed order. The Create Pig request creates a unique tag and saves the generated ID for later requests. The Delete Pig request is last because it removes that test record.
7. Save a screenshot of the Postman Collection Runner showing the completed requests and their passing test results.

The collection includes create, list, get-by-ID, full update, partial update, pagination, breed filtering, validation failure, not-found, and delete requests.

## Verify the CORS preflight request

With the API running, open PowerShell and execute this as one line:

```powershell
curl.exe -v -X OPTIONS http://localhost:8080/api/pigs -H "Origin: http://localhost:3000" -H "Access-Control-Request-Method: POST"
```

Look for:

```text
Access-Control-Allow-Origin: http://localhost:3000
```

Capture the terminal output or a screenshot for `answers.md`.

## Useful requests

```text
GET    http://localhost:8080/api/pigs
GET    http://localhost:8080/api/pigs?page=0&size=5&sort=name,asc
GET    http://localhost:8080/api/pigs?breed=Landrace
GET    http://localhost:8080/api/pigs?size=999
GET    http://localhost:8080/api/pigs/999999999
```

For `?size=999`, check the returned `size` metadata. It must be 100 or less. For the invalid ID request, expect a structured `404` ErrorResponse.

## GitHub branch workflow

The lab requires a new `week11` branch based on your existing `week10` branch. In your already-cloned repository:

```powershell
git status
git switch week10
git pull origin week10
git switch -c week11
```

Copy the Week 11 project files into the same project location used by Week 10. Do not copy over or delete the `.git` folder. The Week 11 project in this ZIP has its Maven files (`pom.xml`, `src`, `mvnw.cmd`) at the top level of the extracted project folder. Keep your repository's existing layout consistent with where the Week 10 `pom.xml` currently lives.

Suggested commits after you have copied the updated project files and checked the changes:

```powershell
git add -A
git status
git commit -m "Complete Week 11 core REST API milestone"
git push -u origin week11
```

The `git add -A` command stages all changed files in this branch, including `API.md`, `api_tests.json`, and `answers.md`. Review `git status` before committing and unstage anything unrelated.

## Evidence still needs to be captured locally

The code and test collection are prepared, but responses and screenshots must come from your own running database and Postman session. Do not claim the collection passed until you have actually run it. Fill these in `answers.md`:

- Actual 400 response with `errors` array.
- Actual 404 response for a non-existent pig ID.
- Actual CORS preflight output.
- Actual paginated response.
- Actual filtered response.
- Actual page-size metadata from `size=999`.
- Screenshot/link showing the Postman collection run.

## Important note about decimal validation

The existing Pig model stores `weightKg` as `Double`. The project therefore uses `@DecimalMin("0.1")`, which is the appropriate Bean Validation constraint for a decimal value. `@Min` is intended for integral numeric values; the domain type has deliberately not been changed just to force a different annotation.
