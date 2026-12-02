# Student Management application workflow and exam guide

## 1. End-to-end request workflow

For a protected REST request such as `GET /students/1`, the simplified flow is:

```text
Client (browser / curl)
        |
        v
HTTP request
        |
        v
Spring Security filter chain
        |  checks Basic credentials
        |  missing/invalid -> 401
        v
DispatcherServlet
        |
        v
REST Controller
        |  maps URL and HTTP method
        |  reads path variables / request body
        v
Service layer
        |  coordinates the application operation
        v
Spring Data JPA Repository
        |  calls findById(), save(), findAll(), etc.
        v
JPA / Hibernate
        |  maps entities to SQL and rows back to entities
        v
PostgreSQL
```

The response travels back through the web layer. Jackson converts Java objects into JSON, and Spring writes the HTTP response with an appropriate status code.

For a POST or PUT request that contains a DTO annotated for validation, the flow also includes:

```text
JSON request -> Jackson object binding -> @Valid -> Bean Validation
                                        | valid
                                        v
                                   Controller
                                        |
                                        v
                                   Service / DB

                         invalid -> validation exception
                                        |
                                        v
                              Global exception handler
                                        |
                                        v
                              HTTP 400 + field errors
```

## 2. Why each layer exists

| Component | Responsibility | Example concept |
|---|---|---|
| REST Controller | HTTP routing and request/response mapping | `@GetMapping`, `@PostMapping`, `@PathVariable`, `@RequestBody` |
| Request DTO | Defines accepted client input | `StudentRequest` |
| Validation | Rejects invalid input before business logic | `@Valid`, `@NotBlank`, `@Email` |
| Service | Implements the application use case | create/update/delete student |
| Repository | Persistence access | `JpaRepository`, `findById`, `save` |
| Entity | Represents persistent domain data | `@Entity`, `@Id`, relationships |
| Hibernate/JPA | Maps Java objects to relational records | ORM, entity state, SQL generation |
| PostgreSQL | Stores records durably | tables, primary keys, foreign keys |
| Exception advice | Converts exceptions into API responses | `@RestControllerAdvice` |
| Security filter | Authenticates/authorizes requests before controllers | HTTP Basic, `401` |
| JUnit/MockMvc | Checks behavior repeatedly | unit tests and HTTP-layer tests |

## 3. Theory-to-practical connections

- **OOP and encapsulation:** `Student` and `Course` hold state; getters/setters expose controlled access; service/controller classes divide responsibilities.
- **Collections:** the early in-memory experiment uses `List<Student>`; later JPA repositories return collections or pages of entities.
- **HTTP and REST:** URL paths identify resources; HTTP methods express operations; status codes communicate outcomes.
- **Serialization:** a JSON request becomes a Java DTO/object; a Java response object becomes JSON.
- **Relational databases:** primary keys identify rows; foreign keys connect tables; the Student–Course relationship is one-to-many.
- **ORM:** JPA annotations map Java classes and relationships to database tables and constraints.
- **Abstraction:** `JpaRepository` provides common data access behavior and derived queries avoid writing simple SQL manually.
- **Validation:** constraints are executable rules, not merely documentation.
- **Exception handling:** central advice keeps error-response behavior consistent across controllers.
- **Authentication:** the security filter checks identity before a protected request reaches application code.
- **Testing:** JUnit checks code behavior; MockMvc checks how Spring MVC handles HTTP requests; cURL checks the running service from outside the JVM.

## 4. Explain the Student–Course relationship

A student may have multiple courses, while each course belongs to one student in this model. `Student` uses `@OneToMany(mappedBy = "student")`; `Course` uses `@ManyToOne`. The foreign key is on the `course` table, in its `student_id` column. `mappedBy` tells JPA that the association is mapped by the `student` field on `Course`; it does not create a second foreign key on Student.

The JSON back/managed reference annotations solve a serialization problem, not a database relationship problem. Without them (or an alternative JSON design), serializing both sides can recurse forever.

## 5. Explain validation and exception handling

`@Valid` triggers validation of the request DTO. `@NotBlank` and `@Email` define constraints. A validation error should stop the request before the service saves anything. `@RestControllerAdvice` centralizes exception translation; `@ExceptionHandler` handles a specific exception type. For invalid input, the API should return HTTP 400 and useful field-level messages.

## 6. Explain authentication in Experiment 9

The security filter chain runs before the controller. HTTP Basic sends a username/password pair in the Authorization header. If the credentials are missing or incorrect, the filter chain rejects the request with 401. If they are valid, the request continues to the controller. The `/hello` endpoint remains public in the lab so students can compare an open route with protected routes.

Authentication answers **who is making the request?** Authorization answers **what is that authenticated user allowed to do?** The lab demonstrates basic authentication, not a full role/permission model.

## 7. Suggested examination explanation

A clear explanation can follow this order:

1. Start with the problem: expose student operations through a REST API.
2. Explain the model: Student and Course entities represent the domain.
3. Explain the controller: maps HTTP routes to Java methods.
4. Explain the service layer: keeps application operations outside the controller.
5. Explain the repository: abstracts database access through Spring Data JPA.
6. Explain persistence: Hibernate maps the entities to PostgreSQL tables.
7. Explain the relationship: Course owns the foreign key to Student.
8. Explain validation and errors: invalid requests stop before persistence and produce a 400 response.
9. Explain testing: cURL manually verifies requests; JUnit/MockMvc automates repeatable checks.
10. Explain security: the filter chain protects endpoints before controller execution.

## 8. Preparation scope and missing syllabus material

The exam announcement says Units 1–3 should be studied theoretically up to Exception Handling, Unit 4 should connect the Student Management implementation to theory, and Unit 5 should be prepared theoretically. The detailed topic list for Unit 5 and the complete Units 1–3 syllabus were not included in the uploaded lab sheets. Use the prescribed syllabus/study notes as the authority for those exact topic lists; do not treat this guide as a replacement for them.

Experiments 1–2 were also not attached here. Their setup material should be checked against the original course sheets. Experiments 10–11 are excluded from this build-out as instructed.
