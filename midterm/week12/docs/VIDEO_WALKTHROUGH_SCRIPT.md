# Midterm Video Walkthrough Checklist and Script

Record your own screen while the application is running. Do not claim a test passed until you have actually run it.

## Part 1 — Start the application

1. Show the project in VS Code and the package layers: `model`, `repository`, `service`, `dto`, `controller`, and `exception`.
2. Run the command below in the VS Code terminal:

```powershell
.\mvnw.cmd spring-boot:run
```

3. Show the successful Spring Boot startup log.

## Part 2 — Demonstrate the API

Use Postman with the collection in `docs/api_tests.json` or run the requests manually. Show these required results:

1. Create a Category — expect `201 Created`.
2. Create a Product linked to the Category — expect `201 Created`.
3. Send an invalid Product body — expect `400 Bad Request` and field-level `errors`.
4. Request a nonexistent product ID — expect `404 Not Found`.
5. Create a Category with a duplicate name — expect `409 Conflict`.
6. Try deleting the Category while it still has a Product — expect `409 Conflict`.
7. List products using `GET /api/products?page=0&size=2&sort=name,asc` — show the page metadata.
8. Delete the Product — expect `204 No Content`.
9. Delete the now-empty Category — expect `204 No Content`.

## Part 3 — Explain the architecture

- `Category` has a one-to-many relationship with `Product`. `Product` owns the relationship through `@ManyToOne` and the `category_id` foreign key.
- `CategoryRepository` and `ProductRepository` extend `JpaRepository`. ProductRepository includes derived methods and a custom JPQL `@Query` with `@Param`.
- Service methods use `@Transactional`; query methods use `@Transactional(readOnly = true)`.
- Controllers accept request DTOs and return response DTOs, so entities are not exposed directly.
- `@Valid` activates Bean Validation constraints on request DTOs.
- `GlobalExceptionHandler` standardizes validation, not-found, conflict, and unexpected errors.
- Product listing uses `Pageable`, `Page<ProductResponseDTO>`, an optional category filter, and a maximum page size of 50.

## Part 4 — Submission

Upload the completed recording to YouTube as **Unlisted**. Submit the `midterm` branch URL and the unlisted video link to Moodle.
