# WEBDEV2 Week 16 — F4 Tested Feature-Complete Application

Continue the Week 15 Pet Veterinary Clinic application on a new `week16` branch. Keep `pom.xml`, `mvnw.cmd`, `src/`, and frontend files at the repository root.

## What was added in this Week 16 package

- Fixed the Spring Security CSRF handler placement so the project compiles with the pinned Spring Boot 3.5.5 / Spring Security version.
- Allowed any authenticated role to POST `/api/auth/logout`; the rule appears before the broad Manager-only POST rule. CSRF remains enabled.
- Added three PetService unit tests and four AppointmentService unit tests.
- Added MockMvc security/API tests using the actual filter chain and valid CSRF tokens.
- Added opt-in Spring-managed MySQL integration tests for commit and post-write rollback.
- Added `application-mysql-it.properties`, which uses explicit MYSQL_IT environment variables and validates the schema.

## Branch setup

From your existing WEBDEV2 repository (not a new project):

```powershell
git fetch origin
git switch week15
git pull origin week15
git switch -c week16
```

Copy the contents of the supplied `WEBDEV2/` application folder into the repository root. Preserve `.git/`, Week 14 documentation, and Week 15 documentation. Do not nest a second WEBDEV2 folder inside the repository.

## Run regular tests (Windows PowerShell)

```powershell
cd "C:\Users\<your-user>\Desktop\webdev2"
.\mvnw.cmd test
```

The unit and MockMvc test classes should run without a personal MySQL database. Record the actual Maven summary and failures/skips in `test_report.md`.

## Run real MySQL transaction tests (opt-in)

1. Follow INFOMAN1 `week16/mysql_test_setup.sql` and `mysql_test_user_template.sql` to build `infoman1_vetclinic_test` and a dedicated test account.
2. Set these variables in the same PowerShell session that runs Maven:

```powershell
$env:RUN_MYSQL_IT = "true"
$env:MYSQL_IT_URL = "jdbc:mysql://127.0.0.1:3307/infoman1_vetclinic_test?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"
$env:MYSQL_IT_USERNAME = "capstone_test_app"
$secure = Read-Host "Test database password" -AsSecureString
$ptr = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($secure)
try { $env:MYSQL_IT_PASSWORD = [Runtime.InteropServices.Marshal]::PtrToStringBSTR($ptr) }
finally { [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($ptr) }
```

3. Run only the real-MySQL class:

```powershell
.\mvnw.cmd -Dtest=AppointmentTransactionMySqlTest test
```

The Java test asserts that `DATABASE()` is exactly `infoman1_vetclinic_test` before modifying anything. The test methods are not annotated `@Transactional`: the production service transaction must finish before the subsequent JDBC assertions read the state.

## Application run

For ordinary local application runs, continue to use the Week 15 variables `DB_URL`, `DB_USERNAME=capstone_app`, and `DB_PASSWORD`. Set them in the same PowerShell session as `mvnw.cmd spring-boot:run`. Never use root for normal runtime and never commit local passwords.
