# WEBDEV2 Week 17 — Release UAT and Regression Report

> All results start as `PENDING`. Replace them only after executing the packaged release. Record actual values, evidence paths, date and tested commit. Do not reuse Week 16 screenshots as Week 17 release evidence.

## Environment record

| Item | Actual value |
|---|---|
| Test date/time | PENDING |
| OS / PowerShell | PENDING |
| Git branch and commit | PENDING |
| Java version | PENDING |
| Maven/Spring Boot | Maven Wrapper / Spring Boot 3.5.5 |
| MySQL version and port | PENDING (`SELECT VERSION(), @@port;`) |
| Application schema | PENDING (record `SELECT DATABASE();`) |
| Database identity | PENDING (record `CURRENT_USER();`) |
| Packaged artifact | `pet-veterinary-clinic-0.0.1-SNAPSHOT.jar` (verify actual file) |
| Deployment location | PENDING (local packaged rehearsal or approved host) |

## Release scenarios (minimum six)

| ID | Scenario | Procedure | Expected outcome | Actual outcome | Evidence |
|---|---|---|---|---|---|
| REL-01 | Anonymous protection and login | Open the app anonymously; request `/api/auth/me`; sign in with provisioned Manager; confirm `/api/auth/me`. | Protected API returns 401 before login; valid Manager login succeeds and reports MANAGER. | PENDING | `evidence/01_anonymous_login.png` |
| REL-02 | Authorized Manager CRUD | Create a unique test pet; read detail; update; attempt delete according to history policy. | Manager writes succeed with CSRF; data persists; delete policy is respected. | PENDING | `evidence/02_manager_crud.png` |
| REL-03 | Reader read-only denial | Sign in as Reader; read pet list; attempt a write with valid CSRF; verify no row was inserted. | GET is allowed; write returns 403; database remains unchanged. | PENDING | `evidence/03_reader_denied.png` |
| REL-04 | Report, filter and pagination | Exercise species/name filters and paginated `/api/v1/pets`; query the matching INFOMAN1 SQL views. | Correct filtered/page results; report view returns expected joined rows. | PENDING | `evidence/04_report_filter_page.png` |
| REL-05 | Successful and failed business transaction | Book a slot with capacity; verify capacity decreases and appointment row exists. Then use the authorized test procedure to force a post-write failure and verify rollback. | Successful booking changes capacity and appointment together; failed workflow leaves both unchanged. | PENDING | `evidence/05_transaction.png` |
| REL-06 | Logout and restart persistence | Sign out; call protected API; stop and restart packaged app; sign in again and verify saved pet/appointment data. | After logout protected API returns 401; after restart committed data remains in MySQL. | PENDING | `evidence/06_logout_restart.png` |

## Build and packaged start record

| Check | Command | Actual result |
|---|---|---|
| Clean verification | `.\mvnw.cmd clean verify` | PENDING |
| Packaged startup | `java -jar .\target\pet-veterinary-clinic-0.0.1-SNAPSHOT.jar` | PENDING |
| Frontend smoke | Open `/` | PENDING |
| CSRF bootstrap | `GET /api/auth/csrf` | PENDING |

Use the exact commands from `setup.md` and record the output from the packaged executable, not only an IDE run.

## Defects and retests

| ID | Finding | Fix | Retest | Status |
|---|---|---|---|---|
| REL-DEF-01 | Week 16 browser UAT reported HTTP 500 while loading veterinarian availability. Source inspection showed the query dereferenced a LAZY veterinarian relation with Open-Session-in-View disabled. | Added `@EntityGraph(attributePaths = "veterinarian")` to `findByIdAvailabilityDate` so the required relation is fetched with the availability rows. | Re-run Maven tests and browser availability lookup against the local Week 17 release; inspect server log if it remains 500. | PENDING |

Add any further actual failures, their messages, root causes, fixes and retest outcomes. Do not delete a failed test row; retain its history.

## Known limitations

- Public hosting is not required if institutional/network access is unavailable; document a reproducible local packaged-release rehearsal and the actual blocker.
- This source package does not expose an Actuator health endpoint or a dedicated `/api/reports` route. Database views are installed and verified through the paired INFOMAN1 release.
- Final production-like HTTPS cookie behavior must be tested in an HTTPS environment before claiming remote deployment readiness.
