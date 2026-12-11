# WEBDEV2 Week 18 — Final Submission

## Release identity

- Project: Pet Veterinary Clinic Management System
- Course: WEBDEV2 Week 18 Final Examination
- Submitted branch: `finals`
- Branch source: `week17`
- Application path: repository root (`pom.xml`, `mvnw.cmd`, `src/`)
- Build coordinates: `com.example:pet-veterinary-clinic:0.0.1-SNAPSHOT`
- Runtime: Java 17, Spring Boot 3.5.5, MySQL 8
- Local application URL: `http://localhost:8080/`
- Database schema: `infoman1_vetclinic_finals`
- Runtime database account: `capstone_app` (password supplied locally through `DB_PASSWORD`)
- WEBDEV2 repository: **[ADD YOUR WEBDEV2 GITHUB REPOSITORY URL]**
- Submitted branch URL: **[ADD THE URL TO THE FINALS BRANCH]**
- Unlisted walkthrough video: **[ADD YOUTUBE UNLISTED VIDEO URL]**

## Related INFOMAN1 release

- INFOMAN1 repository: **[ADD YOUR INFOMAN1 GITHUB REPOSITORY URL]**
- INFOMAN1 Week 18 folder: `week18/`
- Matching database release folder: `week18/release/`
- Matching release commit or tag: **[ADD THE COMMIT HASH OR TAG]**
- Schema used by the application: `infoman1_vetclinic_finals`

The WEBDEV2 application source is maintained at this repository root. The MySQL schema, fictional seed data, views, privilege templates, migrations (if used), and backup/restore artifacts are maintained in the paired INFOMAN1 release. Link the exact INFOMAN1 files used for this WEBDEV2 release; do not claim compatibility until the application has been tested against that release.

## Contributors and ownership

- Submission type: **[INDIVIDUAL / APPROVED GROUP]**
- Student / contributor: **[ENTER NAME AS REGISTERED IN MOODLE]**
- Individual contribution: application frontend, Spring Boot API, application integration, testing, documentation, and final walkthrough — **[EDIT THIS TO MATCH YOUR ACTUAL CONTRIBUTION]**
- Other approved contributors, if applicable: **[LIST NAMES AND OWNERSHIP OR WRITE “NOT APPLICABLE”]**

## Documentation index

| File | Purpose |
|---|---|
| `docs/week18/setup.md` | Prerequisites, database connection, build, startup, smoke tests, and troubleshooting |
| `docs/week18/api.md` | Authentication, CSRF, routes, request data, and response codes |
| `docs/week18/user_guide.md` | Manager and Reader workflows |
| `docs/week18/lecture.md` | Architecture, security, transactions, design tradeoffs, testing limits, and diagnosis |
| `docs/week18/test_report.md` | Actual test and acceptance results for the submitted release |
| `docs/week18/readiness.md` | Separate administrative release-readiness audit |
| `docs/week18/evidence/README.md` | Evidence filenames and capture requirements |

## Walkthrough timestamp index

Replace every placeholder with the actual start time in the uploaded video.

| Timestamp | Chapter |
|---|---|
| `00:00` | Introduction and release identity |
| `MM:SS` | Application architecture |
| `MM:SS` | Login and dashboard |
| `MM:SS` | Pet CRUD |
| `MM:SS` | Appointment CRUD |
| `MM:SS` | Validation, search, and reports |
| `MM:SS` | Authentication, authorization, and CSRF |
| `MM:SS` | Appointment transaction and rollback |
| `MM:SS` | Automated tests and release |
| `MM:SS` | INFOMAN1 ERD and relational design |
| `MM:SS` | SQL CRUD, joins, and views |
| `MM:SS` | Constraints, transactions, and savepoints |
| `MM:SS` | Database privileges |
| `MM:SS` | Backup and restore |
| `MM:SS` | Individual technical defense |

## Final release contents

Confirm that the `finals` branch contains:

- Complete Spring Boot application source and static vanilla HTML/CSS/JavaScript frontend at repository root.
- `pom.xml`, Maven Wrapper files, and wrapper configuration.
- `.env.example` with placeholders only; no real secrets.
- Application and security tests under `src/test/`.
- Compatible database schema, seed, view, and migration artifacts through the paired INFOMAN1 `week18/release/` folder.
- Setup, API, and user guides referenced above.
- Final test report and actual evidence.
- No passwords, tokens, session cookies, private data, or local `.env` files.

## Submission checks

- [ ] `finals` was created from `week17`; historical branches were not rewritten.
- [ ] The exact source commit used for the video is the commit pushed to `finals`.
- [ ] `.\mvnw.cmd clean verify` was run on the submitted branch and its actual result is in `test_report.md`.
- [ ] MySQL integration tests were either executed against the documented test database or explicitly reported as skipped/not run.
- [ ] Packaged startup and browser smoke tests were performed.
- [ ] The paired INFOMAN1 release and schema revision are identified.
- [ ] The unlisted video link works in a signed-out/private browser.
- [ ] The timestamp index contains real timestamps.
- [ ] The repository is accessible to the assessor.
