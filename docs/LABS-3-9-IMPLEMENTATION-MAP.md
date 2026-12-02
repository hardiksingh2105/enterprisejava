# Experiments 3–9: implementation map

This document explains how the experiments build on the same Student Management application. It follows the supplied lab documents but preserves the current repository's PostgreSQL and layered application design.

## Experiment 3 — In-memory CRUD and JSON binding

**Starting point:** a `Student` Java class with fields such as `id`, `name`, and `email`.

The no-argument constructor and setters allow Spring/Jackson to turn an incoming JSON request body into a Java object. A parameterized constructor is useful when code creates objects directly. An `ArrayList<Student>` temporarily stores records while the process is running.

The controller exposes the CRUD pattern:

- `GET /students` — return all objects.
- `POST /students` — accept JSON with `@RequestBody` and add a student.
- `GET /students/{id}` — read the ID with `@PathVariable` and return 404 if absent.
- `PUT /students/{id}` — modify an existing object.
- `DELETE /students/{id}` — remove an existing object.

**Limitation:** in-memory records disappear when the application stops. Experiment 4 replaces the list with database persistence.

## Experiment 4 — JPA and persistent CRUD

`@Entity` marks a Java class as a persistence entity, `@Table` can choose its table name, and `@Id` marks its primary key. `StudentRepository extends JpaRepository<Student, Integer>` gives the application common persistence operations without handwritten SQL for basic CRUD.

The data path changes from:

```text
Controller -> ArrayList
```

to:

```text
Controller -> Repository -> JPA/Hibernate -> Relational database
```

The course handout configures MySQL. The current repository uses PostgreSQL, so keep PostgreSQL-specific connection settings and the PostgreSQL JDBC driver already present in the project. The underlying JPA concepts are the same.

## Experiment 5 — Derived queries, pagination and sorting

Spring Data JPA derives queries from repository method names. Examples from the lab are:

- `findByName(name)` — exact name match.
- `findByNameContaining(keyword)` — name contains a keyword.
- `findByEmail(email)` — email match.

`Pageable` describes the requested page and size. Page numbering starts at zero. `Sort.by("name")` requests sorting by the entity's `name` property.

This is useful when a table contains many records: the API returns a selected slice instead of transferring every row at once.

## Experiment 6 — Student–Course relationship

The model represents one Student having many Course records:

```text
Student (1) -------- (*) Course
```

- `Student` contains `List<Course>` with `@OneToMany(mappedBy = "student", ...)`.
- `Course` contains a `Student` reference with `@ManyToOne`.
- The `Course` side owns the relationship and stores the `student_id` foreign key.
- `cascade = CascadeType.ALL` propagates configured persistence operations from student to courses.
- `orphanRemoval = true` allows removed child records to be deleted when the relationship is synchronized.
- `@JsonManagedReference` and `@JsonBackReference` prevent recursive serialization from traversing Student → Course → Student indefinitely.

The important practical assignment is to load the parent student, set it on a new course (`course.setStudent(student)`), then save the course.

## Experiment 7 — Validation and centralized exceptions

Validation annotations express input rules. Examples:

- `@NotBlank` rejects null, empty, or whitespace-only strings.
- `@Email` checks email address format.
- `@Valid` tells Spring to validate an incoming request object before invoking the controller method.

`@RestControllerAdvice` provides application-wide exception handling. `@ExceptionHandler` selects the exception to handle. A validation failure can be translated into HTTP `400 Bad Request` with a compact map of field names and messages.

**Model detail:** if the database generates IDs, do not validate the client-supplied ID as a required positive value. Validate the request DTO fields the client is actually expected to provide. Keep generated persistence IDs on the entity side.

## Experiment 8 — cURL and automated tests

cURL sends real HTTP requests to the running application. The most important methods are GET, POST, PUT, and DELETE. For JSON requests, send `Content-Type: application/json` and a JSON request body.

Common status codes in this lab:

- `200 OK` — successful request with a response body.
- `201 Created` — a resource was created.
- `204 No Content` — successful request with no response body.
- `400 Bad Request` — invalid input.
- `401 Unauthorized` — missing or invalid authentication credentials.
- `404 Not Found` — the requested resource does not exist.
- `500 Internal Server Error` — unexpected server-side failure.

JUnit tests verify behavior automatically. MockMvc exercises Spring MVC request handling without requiring a real browser. After adding Spring Security in Experiment 9, tests for protected routes must authenticate or deliberately test that anonymous requests are rejected.

## Experiment 9 — Spring Security

Spring Security inserts a filter chain before controller execution. With HTTP Basic configured, the client sends an `Authorization` header containing its credentials. The security filter validates those credentials before the request reaches a protected controller.

In the supplied lab configuration:

- `GET /hello` is public.
- All other endpoints require authentication.
- Correct credentials grant access.
- Missing or incorrect credentials result in `401 Unauthorized`.

The credentials used in the lab are only for local learning. Do not deploy the example password. CSRF is disabled only to keep this HTTP Basic REST exercise simple; browser applications using cookie-based sessions need a different CSRF decision.
