# WEBDEV2 Week 16 F4 Checkpoint

## Continuity and source location

- Project: Pet Veterinary Clinic.
- Branch: `week16`, created from submitted `week15`.
- Application location: repository root (`pom.xml`, `mvnw.cmd`, `src/`).
- INFOMAN1 shared database: `infoman1_vetclinic_finals`.
- Disposable integration database: `infoman1_vetclinic_test`.
- Runtime database username: `capstone_app` (password supplied by local `DB_PASSWORD` environment variable; no credential stored here).

## Feature-complete checklist

- [ ] Authentication uses BCrypt and server-side session.
- [ ] Anonymous protected API requests return 401.
- [ ] Reader GET is allowed; Reader mutation is denied with a valid CSRF token.
- [ ] Manager mutation works with valid CSRF token.
- [ ] Logout is available to any authenticated role and invalidates session.
- [ ] Pet and appointment CRUD remain functional.
- [ ] Delete policy protects pets with appointment/vaccination history.
- [ ] Appointment service commit and post-write rollback pass against MySQL test schema.
- [ ] Report values and database access privileges are checked.
- [ ] All minimum automated and browser tests have actual results.

## Requirement → implementation → evidence

| Requirement | Implementation | Evidence |
|---|---|---|
| Service rule coverage | `src/test/java/.../service/*Test.java` | test report + Maven output |
| API/security coverage | `src/test/java/.../security/SecurityApiTest.java` | MockMvc status assertions |
| MySQL commit and rollback | `src/test/java/.../integration/AppointmentTransactionMySqlTest.java` | independent before/after SQL reads |
| Browser UAT | actual browser | `evidence/05_browser_uat/` |
| Safe config | `application.properties`, `.env.example`, test profile | no secrets committed |

## Test setup commands (Windows)

```powershell
.\mvnw.cmd test
```

For real MySQL integration, configure `RUN_MYSQL_IT`, `MYSQL_IT_URL`, `MYSQL_IT_USERNAME`, and `MYSQL_IT_PASSWORD` for the disposable `_test` schema, then run:

```powershell
.\mvnw.cmd -Dtest=AppointmentTransactionMySqlTest test
```

## Actual result summary

See `test_report.md`. Current package entries are PENDING until the tests have been executed locally. Record known failures/skips and remaining limitations accurately.
