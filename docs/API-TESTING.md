# API testing

Start PostgreSQL and run the app on port 8081. The local demo login is `admin` / `admin123`.

## Check security

```powershell
# Public endpoint: 200 OK
curl.exe -i http://localhost:8081/hello

# No login: 401 Unauthorized
curl.exe -i http://localhost:8081/students

# Correct login: 200 OK
curl.exe -i -u admin:admin123 http://localhost:8081/students

# Wrong password: 401 Unauthorized
curl.exe -i -u admin:wrong123 http://localhost:8081/students
```

## Student CRUD

This project uses PostgreSQL and client-supplied positive student IDs.

```powershell
# Create
curl.exe -i -u admin:admin123 -X POST http://localhost:8081/students `
  -H "Content-Type: application/json" `
  -d '{"id":9101,"name":"Karan Verma","email":"karan@example.com"}'

# Read
curl.exe -i -u admin:admin123 http://localhost:8081/students/9101

# Update
curl.exe -i -u admin:admin123 -X PUT http://localhost:8081/students/9101 `
  -H "Content-Type: application/json" `
  -d '{"id":9101,"name":"Karan Sharma","email":"karan.sharma@example.com"}'

# Delete
curl.exe -i -u admin:admin123 -X DELETE http://localhost:8081/students/9101
```

Create returns `201 Created`; delete returns `204 No Content`.

## Validation

```powershell
curl.exe -i -u admin:admin123 -X POST http://localhost:8081/students `
  -H "Content-Type: application/json" `
  -d '{"id":9102,"name":"","email":"not-an-email"}'
```

Expected: `400 Bad Request` with field-level validation messages.

## Automated tests

Run from `student-management`:

```powershell
mvn clean test
```

The MockMvc test checks the public endpoint, protected endpoint, valid and invalid credentials, and student request validation. The service unit tests check basic service behavior. These automated tests do not connect to PostgreSQL; starting the application does require the database.

For more CRUD, search, pagination, sorting and course requests, use `requests/student-management.http` in IntelliJ IDEA.
