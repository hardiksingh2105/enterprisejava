# Maven dependencies

The main `student-management/pom.xml` already contains the dependencies used by the later experiments:

- `spring-boot-starter-webmvc` for REST endpoints
- `spring-boot-starter-data-jpa` for database access
- `spring-boot-starter-validation` for request validation
- `spring-boot-starter-security` for HTTP Basic authentication
- PostgreSQL JDBC driver
- `spring-boot-starter-test` for JUnit, Mockito and general Spring test support
- `spring-boot-starter-webmvc-test` for `@WebMvcTest` and MockMvc auto-configuration (Spring Boot 4 separates MVC test support into this starter)
- `spring-security-test` for authenticated MockMvc requests

Spring Boot manages the compatible dependency versions through the parent POM. No separate Spring Security version is set in this project.

After changing the POM, reload Maven in IntelliJ IDEA or run:

```powershell
mvn clean test
```
