# Week 17 Release Notes

## Release scope

Pet Veterinary Clinic cumulative F5 release. Optional feature work is frozen; this checkpoint emphasizes reproducible installation, packaged startup, secure configuration, documentation, UAT and handoff.

## Included application capabilities

- Session authentication backed by BCrypt application-user hashes.
- Manager/Reader authorization with server-side enforcement and CSRF protection.
- Pet CRUD, paginated list/detail, species and name lookup.
- Appointment CRUD with atomic veterinarian/date capacity management.
- Static frontend served by the Spring Boot application.
- Service, MockMvc and opt-in MySQL transaction tests.

## Week 17 changes

- Added clean setup, API, user and release UAT documentation.
- Removed stale Week 15 milestone labels from the frontend.
- Updated veterinarian availability lookup to fetch its veterinarian relation eagerly for DTO mapping while Open-Session-in-View is disabled.

## Compatibility

- Java 17 or later.
- Spring Boot 3.5.5; dependency versions remain managed by the existing Spring Boot parent.
- MySQL 8.0.16 or later with InnoDB.
- Database schema changes are applied through the matching INFOMAN1 SQL release; Hibernate runs with `ddl-auto=validate`.

## Verification

Build, packaged startup, MySQL connectivity, security UAT, transaction UAT, report verification, restore rehearsal and restart persistence: PENDING until run locally. See `uat.md` and `checkpoint.md`.
