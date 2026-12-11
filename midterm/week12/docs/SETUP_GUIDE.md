# Setup Guide — WEBDEV2 Midterm

## 1. Extract and open

Extract the ZIP. Open the `webdev2-midterm-project` folder in VS Code. This is a standalone fresh Spring Boot project as required by the assessment.

## 2. Check Java

In the VS Code terminal:

```powershell
java -version
```

Use JDK 17 or newer.

## 3. Start the application

On Windows PowerShell:

```powershell
.\mvnw.cmd spring-boot:run
```

On macOS/Linux:

```bash
./mvnw spring-boot:run
```

The first run requires internet access so the Maven Wrapper can download Maven and Maven can download project dependencies.

## 4. H2 database console

Open `http://localhost:8080/h2-console` while the application is running.

Enter:

- JDBC URL: `jdbc:h2:mem:product_catalog`
- User Name: `sa`
- Password: leave blank

Click Connect. Hibernate creates the `CATEGORIES` and `PRODUCTS` tables.

## 5. Import the Postman collection

1. Open Postman.
2. Choose Import.
3. Select `docs/api_tests.json`.
4. Open `Week 11 - Midterm Product Catalog API`.
5. Run the collection in order.

The collection uses dynamic collection variables for the category name, SKU suffix, category ID, and product ID. Each run creates a fresh category and product before exercising the error and delete cases.

## 6. Important details

- The database is in-memory. Data is lost when you stop the application.
- The page size is capped at 50.
- Product list filters: `categoryId` and optional `status`.
- A category cannot be deleted while it has products; the API returns 409 Conflict.
- Do not submit fabricated screenshots or test results. Capture your actual local results.

## 7. GitHub branch

Use your existing `webdev2` repository. The assessment requires a `midterm` branch. Check out your current main/default branch or instructor-designated baseline, create `midterm`, and copy this fresh project into the repository root. Do not base the midterm work on the old Pig API project.
