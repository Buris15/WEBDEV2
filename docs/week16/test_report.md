# WEBDEV2 Week 16 Test Report

> Complete this report only after running tests on the submitted `week16` branch. Do not copy expected values into the actual-results fields.

## Environment

- Date/time: PENDING
- Git branch/commit: PENDING
- OS: Windows PowerShell (record version): PENDING
- Java: 17 (record `java -version` output): PENDING
- Spring Boot: 3.5.5
- MySQL: record `SELECT VERSION(), @@port`: PENDING
- Primary app schema: `infoman1_vetclinic_finals`
- Disposable MySQL integration schema: `infoman1_vetclinic_test`
- Runtime DB identity: `CURRENT_USER()` result: PENDING

## Commands run

```powershell
.\mvnw.cmd test
.\mvnw.cmd -Dtest=AppointmentTransactionMySqlTest test
```

Record which commands were actually run and do not list the MySQL command as run if `RUN_MYSQL_IT` was not enabled.

## Automated counts

| Suite | Required / present | Executed | Passed | Failed | Skipped |
|---|---:|---:|---:|---:|---:|
| Service unit tests | At least 3 (7 included) | PENDING | PENDING | PENDING | PENDING |
| API/security tests | At least 5 (9 included) | PENDING | PENDING | PENDING | PENDING |
| MySQL integration tests | 2 | PENDING | PENDING | PENDING | PENDING |

## MySQL transaction observations

| Case | Before | Operation | After | Result |
|---|---|---|---|---|
| Commit | 1 available slot, 0 matching appointments | `bookAppointment` for pet 92001 | Expected slot 0, appointment count 1 | PENDING |
| Rollback | 1 available slot, 0 matching appointments | `bookAppointment` for missing pet 99999999 after slot write | Expected slot 1, appointment count 0 | PENDING |

## Browser UAT

Record all eight UAT rows from `test_matrix.md`, including actual screenshot paths. Also record the narrow viewport and keyboard checks.

## Failures, skips, and regressions

PENDING — include exact test name, failure message category (not credentials), root cause, fix commit, and retest result. Never report skipped tests as passed.
