# WEBDEV2 Week 18 — Individual Technical Explanation

> Personalize the contributor statement and limitation section before submission. This explanation is based on the uploaded Week 17 source package and must be checked against the final `finals` branch.

## 1. Project and architecture

The Pet Veterinary Clinic Management System uses a same-origin browser frontend served by Spring Boot. The frontend is implemented with static HTML, CSS, and vanilla JavaScript under `src/main/resources/static/`.

The JavaScript sends HTTP requests to Spring REST controllers. The controllers receive and return DTOs, apply request validation where defined, and delegate business operations to service classes. The service layer contains application rules and transaction boundaries. Spring Data JPA repositories read and write MySQL entities.

The request path is:

`Browser (HTML/CSS/JavaScript) → Controller/DTO → Service → Repository/JPA → MySQL`

The response returns through the controller to the frontend. The browser does not connect directly to MySQL and must never receive the database password.

Relevant implementation files:

- `src/main/resources/static/index.html`
- `src/main/resources/static/css/styles.css`
- `src/main/resources/static/js/app.js`
- `src/main/java/com/example/webdev2/controller/`
- `src/main/java/com/example/webdev2/dto/`
- `src/main/java/com/example/webdev2/service/`
- `src/main/java/com/example/webdev2/repository/`
- `src/main/java/com/example/webdev2/entity/`
- `src/main/java/com/example/webdev2/exception/ApiExceptionHandler.java`

The API uses DTOs to avoid binding browser requests directly to JPA entity objects. Bean Validation is applied to write requests. `ApiExceptionHandler` formats validation, request-status, and integrity-conflict errors as JSON.

## 2. Data and persistence boundary

The shared database is `infoman1_vetclinic_finals`. The domain model includes owners, veterinarians, pets, appointments, vaccination records, and veterinarian availability; application accounts are stored separately.

The application uses `spring.jpa.hibernate.ddl-auto=validate`. Hibernate checks that entity mappings agree with the installed schema; it does not create or alter the schema at runtime. Schema creation, seed data, views, migration scripts, and database privilege templates belong to the paired INFOMAN1 release.

The matching INFOMAN1 `week18/release/` files and commit must be identified in `submission.md`. The schema and application must be tested together before the release is described as reproducible.

## 3. Authentication and authorization

`SecurityConfig.java` configures Spring Security with a BCrypt password encoder using cost 12, a DAO authentication provider, server-side HTTP sessions, session-fixation protection, and CSRF protection.

The CSRF repository stores tokens in the HTTP session and uses the `X-CSRF-TOKEN` header. The frontend obtains a token through `GET /api/auth/csrf` and includes it with state-changing requests. The application returns JSON security responses: unauthenticated access is `401`; role denial or missing/invalid CSRF is `403`.

Authenticated GET requests under `/api/**` are available to `READER` and `MANAGER`. POST, PUT, PATCH, and DELETE API operations require `MANAGER`, except that an authenticated user may POST to the logout endpoint to end their own session. Logout invalidates the session and deletes `JSESSIONID`.

Application accounts and MySQL database accounts have different purposes. Application roles determine what a signed-in person may do. MySQL privileges restrict what the application runtime or reporting connection can do at the database level. The runtime account is `capstone_app` in the checked-in configuration defaults; its password is supplied locally with `DB_PASSWORD`, never committed or sent to the browser.

The session cookie is configured HttpOnly and SameSite=Lax. The default `SESSION_COOKIE_SECURE=false` is for local HTTP rehearsal only. An HTTPS deployment must set it to `true` and verify cookie, CSRF, and origin behavior in that environment.

## 4. Business transaction and concurrency

Appointment booking, appointment updates, and cancellation are business operations involving both appointment records and veterinarian/date availability. These changes must succeed or fail together.

The repository `VetAvailabilityRepository` has a normal availability lookup that uses an entity graph to fetch the veterinarian relation for display. Its separate locking method uses `PESSIMISTIC_WRITE` to lock only the matching `VetAvailability` row. Keeping the locking query focused on the availability row avoids unnecessarily locking a joined veterinarian row and supports a restricted database account.

The service layer is responsible for the transaction boundary. A successful booking should insert the appointment and reserve one availability slot in the same transaction. A failure after a write should roll back both changes. Updating or cancelling an appointment should adjust the old/new capacity consistently.

The final defense must show:
1. A successful booking and its persisted appointment/capacity change.
2. A controlled post-write failure using the authorized integration-test path.
3. Database verification that the failed operation left no partial changes.

Do not describe the rollback path as verified unless the MySQL integration test actually ran against the release schema and passed.

## 5. Error diagnosis and repair

The Week 17 notes identify a locking-query permission problem: a `PESSIMISTIC_WRITE` query that joined/fetched the veterinarian relation could require permission to lock the `veterinarian` table. The repository source separates the display lookup (which fetches the veterinarian relation) from the locking query (which locks the `VetAvailability` row only). This is a least-privilege-compatible design.

During final setup, the supplied PowerShell log also showed `Access denied for user 'capstone_app'@'localhost' (using password: NO)`. The application configuration uses `spring.datasource.password=${DB_PASSWORD:}`, and the `DB_PASSWORD` variable was not set in that PowerShell session. A subsequent MySQL 8 client login to `127.0.0.1:3307` succeeded and `CURRENT_USER()` returned `capstone_app@127.0.0.1` for `infoman1_vetclinic_finals`. This identifies the immediate cause as a missing runtime environment variable rather than proof that the MySQL password itself is invalid. The application must be restarted after setting `DB_PASSWORD`, and successful Spring Boot startup must be recorded before claiming this is fixed.

## 6. Testing evidence and limitations

The uploaded Week 17 archive contains Surefire reports with these results:

| Test class | Reported | Failures | Errors | Skipped |
|---|---:|---:|---:|---:|
| `SecurityApiTest` | 9 | 0 | 0 | 0 |
| `AppointmentServiceTest` | 4 | 0 | 0 | 0 |
| `PetServiceTest` | 3 | 0 | 0 | 0 |
| `AppointmentTransactionMySqlTest` | 2 | 0 | 0 | 2 |
| **Total** | **18** | **0** | **0** | **2** |

These are archived Week 17 test-report results, not a fresh Week 18 `finals` branch run. The two MySQL transaction integration tests were skipped in those reports. They do not prove that the final MySQL integration/rollback test has passed.

For the submitted release, record a fresh `.\mvnw.cmd clean verify` execution on `finals`, the actual Surefire totals, MySQL integration-test activation/result, packaged-JAR startup, Manager/Reader checks, CSRF checks, appointment workflow, and restore verification in `test_report.md`.

The source package does not expose an Actuator health endpoint or a dedicated `/api/reports` controller. SQL reporting is performed through the views supplied by INFOMAN1. Public hosting and HTTPS behavior should only be claimed when actually configured and tested.

## 7. Design tradeoff and individual contribution

**Design tradeoff — complete this in your own words:** The application uses a same-origin Spring Boot-served frontend and server-side sessions instead of a separate frontend service with token-based authentication. This keeps the local deployment simpler and allows the browser to use the session cookie, but it requires correct CSRF handling and HTTPS cookie configuration for a remote deployment.

**Individual contribution — edit to match your work:** I developed and integrated the clinic frontend, Spring Boot REST API, persistence layer, authentication/authorization, appointment workflow, tests, and release documentation. Identify any work completed with assistance or approved group members according to the course authorship rules.

## 8. Known limitations to declare

Before submission, update this section with the final test evidence. From the inspected source package, the following limitations require honest treatment:

- No dedicated `/api/reports` controller; report views are queried in MySQL.
- No Spring Boot Actuator health endpoint is included.
- MySQL transaction integration tests were skipped in the archived Week 17 Surefire results and must be explicitly run for final evidence.
- The final packaged JAR startup and restore rehearsal must be documented from actual execution.
- HTTPS/session-cookie behavior must be tested in an HTTPS environment before claiming remote deployment readiness.
- The WEBDEV2 source archive does not contain the INFOMAN1 schema/seed/view/release SQL files. The matching INFOMAN1 Week 18 release must be linked and verified.

Replace this list if later changes in `finals` resolve any of the limitations. Do not remove a limitation solely because it was not demonstrated.
