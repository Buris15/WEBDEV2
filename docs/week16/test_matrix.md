# WEBDEV2 Week 16 Test Matrix

All actual results begin as PENDING. Record the tested branch, date, exact command, actual HTTP status/assertion, evidence path, and any skips/failures. Do not mark a case PASS until it has run.

## Automated service tests (minimum 3)

| ID | Test | Arrange / act | Expected | Actual | Evidence |
|---|---|---|---|---|---|
| SVC-01 | Pet creation trims fields | Existing owner; register pet with surrounding spaces | Stored DTO values are trimmed | PENDING | `evidence/01_service_tests.png` |
| SVC-02 | Pet create rejects unknown owner | Owner ID 999999 | 400; repository save not called | PENDING | `evidence/01_service_tests.png` |
| SVC-03 | Pet delete protects history | Delete repository flush throws FK conflict | 409 response status | PENDING | `evidence/01_service_tests.png` |
| SVC-04 | Booking rejects missing schedule | Lock returns empty | 409; no writes | PENDING | `evidence/01_service_tests.png` |
| SVC-05 | Booking rejects no capacity | `availableSlots=0` | 409; no write | PENDING | `evidence/01_service_tests.png` |
| SVC-06 | Booking decrements and saves | One available slot and valid pet | Slot decreases; appointment response fields correct | PENDING | `evidence/01_service_tests.png` |
| SVC-07 | Missing pet occurs after slot write | Slot exists; pet ID missing | 404 propagates after mocked slot save; unit test is not rollback proof | PENDING | `evidence/01_service_tests.png` |

## Automated API/security tests (minimum 5)

| ID | Test | Preconditions | Expected | Actual | Evidence |
|---|---|---|---|---|---|
| API-01 | Anonymous pet list | No session | 401 | PENDING | `evidence/02_api_security_tests.png` |
| API-02 | Invalid login | CSRF token present; wrong password | 401 | PENDING | `evidence/02_api_security_tests.png` |
| API-03 | Reader list allowed | Reader session | 200 | PENDING | `evidence/02_api_security_tests.png` |
| API-04 | Reader create denied | Reader session and valid CSRF token | 403; service not called | PENDING | `evidence/02_api_security_tests.png` |
| API-05 | Manager create allowed | Manager session and valid CSRF token | 201; service called | PENDING | `evidence/02_api_security_tests.png` |
| API-06 | Manager invalid payload | Manager session and valid CSRF token; age=-1 | 400; service not called | PENDING | `evidence/02_api_security_tests.png` |
| API-07 | Manager write without CSRF | Manager session; omit CSRF header | 403 before service; service not called | PENDING | `evidence/02_api_security_tests.png` |
| API-08 | Missing pet detail | Manager session; GET ID 999999 | 404 | PENDING | `evidence/02_api_security_tests.png` |
| API-09 | Reader logout | Reader session and valid CSRF token | 200 logout; session invalidated; subsequent pet GET=401 | PENDING | `evidence/02_api_security_tests.png` |

## MySQL integration tests (minimum 2)

| ID | Test | Exact precondition | Expected | Actual | Evidence |
|---|---|---|---|---|---|
| MYSQL-01 | Service booking commits multi-record change | Test schema; vet 93001 / 2099-01-10 has 1 slot; pet 92001 exists | After service returns, slot=0 and one appointment row exists | PENDING | `evidence/03_mysql_commit.png` |
| MYSQL-02 | Service rollback after first write | Test schema; vet 93001 / 2099-01-11 has 1 slot; use missing pet 99999999 | Service throws 404; after return slot=1 and appointment count=0 | PENDING | `evidence/04_mysql_rollback.png` |

Run with `RUN_MYSQL_IT=true`, `MYSQL_IT_URL` pointing at `infoman1_vetclinic_test`, and `MYSQL_IT_USERNAME/PASSWORD` for the dedicated test account. The integration class is disabled by default.

## Browser acceptance tests (minimum 8)

| ID | Scenario | Steps | Expected | Actual | Evidence |
|---|---|---|---|---|---|
| UAT-01 | Login / session restore | Login as Manager; refresh page | Identity remains Manager while session is valid | PENDING | `evidence/05_browser_uat/uat01_login.png` |
| UAT-02 | List/detail | Open Pets and view seeded pet detail | Correct pet and related history display | PENDING | `evidence/05_browser_uat/uat02_list_detail.png` |
| UAT-03 | Create | Manager creates unique test pet | 201; row persists after reload | PENDING | `evidence/05_browser_uat/uat03_create.png` |
| UAT-04 | Update | Manager edits test pet | 200; changed values persist | PENDING | `evidence/05_browser_uat/uat04_update.png` |
| UAT-05 | Delete policy | Try deleting a pet with history | Conflict message; history remains | PENDING | `evidence/05_browser_uat/uat05_delete_policy.png` |
| UAT-06 | Invalid form | Submit negative age/blank required field | Client/server validation; no row inserted | PENDING | `evidence/05_browser_uat/uat06_invalid_form.png` |
| UAT-07 | Forbidden/session expiry | Reader attempts write with valid CSRF; then logout | Reader write=403; after logout protected GET=401 | PENDING | `evidence/05_browser_uat/uat07_forbidden_logout.png` |
| UAT-08 | Appointment/report workflow | Create appointment; verify schedule change and appointment/report result | Successful transaction; report shows correct joined values | PENDING | `evidence/05_browser_uat/uat08_appointment_report.png` |

Also check a small viewport and keyboard operation of login, navigation, and forms. Add outcomes to `test_report.md`.
