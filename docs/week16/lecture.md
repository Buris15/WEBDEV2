# WEBDEV2 Week 16 Lecture — Test Strategy and Diagnosis

## Test layers and limits

**Service unit tests** use Mockito to isolate a business decision. The Week 16 service tests cover pet normalization/owner validation/delete conflict and appointment schedule/capacity/booking behavior. Mocked repositories make these tests fast and repeatable, but they cannot prove real foreign-key enforcement, SQL mappings, or transaction rollback.

**API/security tests** use MockMvc with the actual Spring Security filter chain. They exercise anonymous access, form login, role authorization, request validation, and logout. They obtain a real CSRF token from `/api/auth/csrf`; they do not disable filters or confuse a CSRF denial with a role denial.

**MySQL integration tests** are opt-in and target only `infoman1_vetclinic_test`. They invoke the Spring-managed `AppointmentService` proxy and inspect committed state through JdbcTemplate after the service transaction completes. The tests deliberately do not annotate the test methods with `@Transactional`.

**Browser acceptance tests** verify that the user can complete the workflow through the actual vanilla-JS interface, including session restoration, role controls, CRUD, appointment flow, report data, errors and narrow viewport/keyboard access. The automated tests do not replace these manual acceptance cases.

## Rollback false-positive risk

A test method annotated `@Transactional` may wrap the service invocation in a test-managed transaction. The service may join that outer transaction, and test teardown can roll everything back even if the service's production transaction boundary is wrong. To avoid this false positive, the MySQL integration test is not transactional at the test-method level. It calls the proxied service, lets its own `@Transactional` method finish or throw, then reads the schedule and appointment on a separate JDBC operation.

## Security test validity

Role tests must use a valid authenticated session and valid CSRF token. A missing CSRF token also causes 403, so it cannot prove that a READER role is rejected. `SecurityApiTest.readerCannotCreatePetWhenCsrfIsValid` obtains CSRF from the endpoint and then expects the backend role rule to return 403. Anonymous requests expect 401. Manager requests with valid CSRF are expected to reach the controller.

## Configuration and logging

Normal application configuration reads `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD`; the runtime identity is the restricted `capstone_app`, not root. The MySQL transaction tests use separate `MYSQL_IT_*` variables and a database name that must equal `infoman1_vetclinic_test`. The test account is scoped to that schema. Logs may include operation and status categories but must not include passwords, session IDs, cookies, CSRF tokens, private connection strings, or full sensitive request bodies.

## Defect diagnosis

The first observed compile defect was an `accessDeniedHandler` method chained to the CSRF configurer rather than exception handling; the Week 16 source relocates it. A second code-review issue was that the broad Manager-only POST matcher also matched `/api/auth/logout`, preventing a Reader from ending their own session. The Week 16 source adds an authenticated-only, endpoint-specific logout matcher before the broader Manager-only write matcher. `defects.md` records reproduction and retest status.
