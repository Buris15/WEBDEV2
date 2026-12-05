# WEBDEV2 Week 17 — F5 Lecture Reflection

## 1. Deployment topology

The Pet Veterinary Clinic uses a three-layer request path. The browser loads the HTML, CSS, and JavaScript from Spring Boot. The frontend sends HTTP requests to the Spring REST controllers, the service layer handles validation and business rules, and the repositories communicate with MySQL using JPA.

The browser does not connect directly to MySQL and does not receive the database password.

Using the same origin for the frontend and backend makes authentication easier to manage. Spring Security handles the user session on the server, while the browser sends the session cookie with requests. The cookie is HttpOnly and SameSite=Lax. For local HTTP testing, the secure-cookie setting is disabled. For an HTTPS deployment, it must be enabled. If the frontend is hosted separately, CORS and CSRF settings must also be configured and tested.

## 2. Configuration and secret handling

The application uses environment variables such as `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD` for database configuration. The `.env.example` file contains placeholder values instead of real passwords.

For the Week 17 release, I used the restricted MySQL account `capstone_release_app` instead of the MySQL root account. The MySQL accounts are different from the application accounts, which are `MANAGER` and `READER`.

The application stores BCrypt password hashes in the `app_user` table. Users enter their normal login credentials through the website, and Spring Security handles authentication through the application.

## 3. Database schema release strategy

INFOMAN1 is responsible for creating and managing the database schema. The Spring Boot application uses `spring.jpa.hibernate.ddl-auto=validate`, which checks whether the entity mappings match the database without automatically creating or changing tables.

This helps protect the database because the application's runtime account does not need permission to create, alter, or drop tables.

Both WEBDEV2 and INFOMAN1 must use the same database schema, table names, columns, and report views to make sure the application works correctly.

## 4. UAT finding and correction

During Week 17 testing, I encountered an HTTP 500 error when booking an appointment. After checking the Spring Boot error logs, I found that the restricted database account did not have permission to execute a locking query involving the `veterinarian` table.

I inspected `VetAvailabilityRepository.java` and found that the query used `JOIN FETCH` together with `PESSIMISTIC_WRITE`. This caused the locking query to involve both the availability and veterinarian tables.

I fixed the problem by removing `JOIN FETCH` from the locking query so that it locks only the `vet_availability` record. This preserved the atomic booking process while following the least-privilege database permissions.

I then tested the application again. Appointment booking and cancellation both worked successfully. I also tested the Manager and Reader accounts, and both logins worked correctly with their assigned permissions.

## 5. Recovery and release limitations

A successful application launch alone is not enough to prove that a complete release is ready. The packaged JAR should also be tested using the submitted run instructions.

For my Week 17 work, I successfully ran `mvnw clean verify`, which completed with BUILD SUCCESS. I also tested the application using Spring Boot and confirmed that booking, cancellation, and authentication were working.

However, the separate packaged JAR launch and the complete database restore rehearsal still need to be confirmed before declaring the entire release finished. The backup should be restored into a different empty database, and its records, views, constraints, and application connection should be checked.

These additional checks are important because they help ensure that the application can be recovered and run correctly outside the original development environment.

## 6. Personal reflection

One issue I encountered during the Week 17 setup was an HTTP 500 error when booking an appointment. At first, I thought the problem was with the application, but after checking the Spring Boot error logs, I discovered that the restricted MySQL account did not have permission to lock the joined veterinarian table. I inspected the repository code and fixed the query by removing the unnecessary JOIN FETCH. After making the correction, I tested appointment booking and cancellation again, and both worked successfully. I also verified the Manager and Reader accounts and ran the complete Maven verification, which ended with BUILD SUCCESS. This experience helped me understand the importance of checking error logs, database permissions, and application code when troubleshooting a problem.