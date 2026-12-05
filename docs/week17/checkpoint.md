# WEBDEV2 Week 17 — F5 Release Checkpoint

## Release identity

- Project: Pet Veterinary Clinic.
- Course milestone: WEBDEV2 Week 17 — F5 Deployment, Documentation and Release.
- Target branch: `week17`, created from the completed `week16` branch.
- Application location: repository root (`pom.xml`, `mvnw.cmd`, `src/`).
- Artifact: `target/pet-veterinary-clinic-0.0.1-SNAPSHOT.jar` (verify actual filename after build).
- Matching database: INFOMAN1 Week 17 release schema; record exact schema revision and SQL bundle commit before submission.
- Local application schema: `infoman1_vetclinic_finals` (use a separate empty target for restore rehearsal).
- Runtime DB account: `capstone_app`; password is supplied using local `DB_PASSWORD`, not committed.

## Release notes — changes since Week 16

- Freeze optional features and retain the approved Pet Veterinary Clinic scope.
- Add Week 17 setup, API, user and UAT documentation.
- Update stale Week 15 labels in the frontend so the UI describes the cumulative clinic system without a historical milestone label.
- Fetch the veterinarian relation explicitly for the availability lookup using `@EntityGraph(attributePaths = "veterinarian")`. This is intended to address the availability lookup HTTP 500 observed in Week 16; actual retest is still required.
- Keep `spring.jpa.hibernate.ddl-auto=validate`; SQL release files own schema changes.

## Requirement → implementation → evidence

| Requirement | Implementation | Evidence / status |
|---|---|---|
| Clean build | Maven Wrapper and `pom.xml` | `evidence/01_clean_build.png` — PENDING |
| Packaged app startup | Spring Boot executable JAR | `evidence/02_packaged_startup.png` — PENDING |
| Frontend/API/database integration | Static frontend, REST controllers, JPA repositories, MySQL | `evidence/03_frontend_smoke.png` — PENDING |
| Authentication and role enforcement | `security/SecurityConfig.java`, `DatabaseUserDetailsService.java` | `evidence/04_manager_reader_security.png` — PENDING |
| Business transaction | `AppointmentService.java` | `evidence/05_release_workflow.png` — PENDING |
| Restart persistence | MySQL-backed records after packaged app restart | `evidence/06_restart_persistence.png` — PENDING |
| Handoff documents | `setup.md`, `api.md`, `user_guide.md`, `uat.md` | Drafts included; review against actual environment |

## Actual deployment / rehearsal

- Type: Local packaged-release rehearsal unless an instructor-accessible host is available.
- Host/URL: PENDING.
- Build command and actual result: PENDING.
- Packaged startup command and actual result: PENDING.
- Java version: PENDING.
- MySQL version/port: PENDING.
- Database schema revision / INFOMAN1 branch or commit: PENDING.
- Restore source and target identifiers: PENDING.

## Known limitations and release risks

- UAT-availability HTTP 500 from Week 16 has a source-level fetch-plan correction; it remains an open item until the browser regression passes.
- The application package does not include a dedicated report controller or Actuator health endpoint. Report verification uses the SQL views defined by the paired INFOMAN1 release.
- HTTPS cookie behavior must be checked in the actual HTTPS deployment environment. Local HTTP rehearsal uses `SESSION_COOKIE_SECURE=false` only for local development.
- Actual Maven, MySQL, backup/restore and UAT outcomes must be copied from local execution; no test is assumed passed because source files exist.

## Week 18 walkthrough outline

1. Project purpose, user roles and system topology.
2. Database ERD, normalization and key constraints.
3. Pet CRUD, detail history and deletion policy.
4. Appointment booking, capacity reservation and cancellation.
5. SQL report views and representative joined results.
6. Manager/Reader authorization, BCrypt and CSRF/session flow.
7. Successful transaction and forced rollback evidence.
8. Clean setup, packaged JAR, backup/restore and persistence verification.
9. Known limitations and possible future improvements.

## Final pre-submission checklist

- [ ] `week17` branch is based on `week16`; `week16` remains unchanged.
- [ ] `mvnw.cmd clean verify` actual result recorded.
- [ ] Packaged JAR started successfully using the setup guide.
- [ ] Frontend, API and MySQL connection verified using the release configuration.
- [ ] Manager and Reader security tested in the release environment.
- [ ] Six UAT scenarios have actual outcomes and evidence.
- [ ] Restore rehearsal is completed or the exact blocker is documented.
- [ ] Schema version and INFOMAN1 release reference match.
- [ ] No passwords, tokens, cookies, `.env` files or private seed scripts are committed.
- [ ] Repository pushed and Week 17 branch URL submitted to both Moodle assignments.
