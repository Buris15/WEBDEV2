# Pet Veterinary Clinic — WEBDEV2 Week 17 Release

Cumulative final project for WEBDEV2 and INFOMAN1. The application uses a vanilla HTML/CSS/JavaScript frontend served by Spring Boot, a Spring REST API, and MySQL persistence.

## Release contents

- Java 17 / Spring Boot 3.5.5 application and Maven Wrapper.
- Static frontend under `src/main/resources/static/`.
- BCrypt-backed application login, server-side sessions, Manager and Reader roles, and CSRF protection.
- Pet CRUD, paginated pet list/detail, clinic lookup endpoints, and appointment booking/update/cancellation.
- Transactional veterinarian-capacity reservation and release.
- Service, MockMvc security/API, and opt-in MySQL transaction tests.
- Week 14–17 course documentation and evidence folders.

## Requirements

- JDK 17 or later.
- MySQL 8.0.16 or later with InnoDB (record the actual server version and port).
- Windows PowerShell/CMD or a compatible shell.
- Network access for the first Maven Wrapper/dependency download if not cached.
- The matching database release scripts from the INFOMAN1 Week 17 `release/` folder.

## Start here

Read `docs/week17/setup.md` before building. It explains clean checkout, schema installation using the paired INFOMAN1 release, least-privilege runtime configuration, build/package/start commands, and smoke checks.

## Important configuration facts

- Database schema: `infoman1_vetclinic_finals` for the local application; use a separate empty target only for the documented restore rehearsal.
- Runtime database username: `capstone_app`. Its password is supplied locally through `DB_PASSWORD` and is not stored in this repository.
- Hibernate uses `ddl-auto=validate`; schema changes are owned by the reviewed INFOMAN1 SQL release, not runtime Hibernate.
- Local app URL: `http://localhost:8080/`.
- The app serves its own static frontend, so normal local use is same-origin. A separate development frontend origin must be configured explicitly with `APP_CORS_ALLOWED_ORIGIN`.
- For HTTPS deployment, set `SESSION_COOKIE_SECURE=true`; never expose MySQL directly to the public internet.

## Build and package

From the directory containing `pom.xml`:

```powershell
.\mvnw.cmd clean verify
```

The Maven artifact coordinates in `pom.xml` produce:

```text
target/pet-veterinary-clinic-0.0.1-SNAPSHOT.jar
```

Run the packaged artifact—not only the IDE process—with the environment configured as described in `docs/week17/setup.md`:

```powershell
java -jar .\target\pet-veterinary-clinic-0.0.1-SNAPSHOT.jar
```

Do not report build, MySQL, UAT, or restore checks as passed until they have actually run in the target environment. All Week 17 actual-result fields begin as `PENDING`.

## Documentation map

- `docs/week17/setup.md` — clean setup, build, run, schema ownership, configuration and troubleshooting.
- `docs/week17/api.md` — authentication, CSRF, routes, request fields and response status codes.
- `docs/week17/user_guide.md` — Manager and Reader instructions.
- `docs/week17/uat.md` — six release acceptance scenarios and actual-results table.
- `docs/week17/lecture.md` — deployment and release reasoning draft; personalize the UAT finding from actual results.
- `docs/week17/checkpoint.md` — release notes, branch/source mapping, evidence and Week 18 walkthrough outline.
