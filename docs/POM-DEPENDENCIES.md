# Maven dependencies

The main `student-management/pom.xml` already contains the dependencies used by the later experiments:

- `spring-boot-starter-webmvc` for REST endpoints
- `spring-boot-starter-data-jpa` for database access
- `spring-boot-starter-validation` for request validation
- `spring-boot-starter-security` for HTTP Basic authentication
- PostgreSQL JDBC driver
- `spring-boot-starter-test` for JUnit and Spring test support
- `spring-security-test` for authenticated MockMvc requests

Spring Boot manages the compatible dependency versions through the parent POM. No separate Spring Security version is set in this project.

After changing the POM, reload Maven in IntelliJ IDEA or run:

```powershell
mvn clean test
```
