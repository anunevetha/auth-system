AUTH SYSTEM
Backend Architecture and Technical Overview

1. PROJECT OVERVIEW

Auth System is a Spring Boot REST API application that provides secure user authentication, role-based authorization, country-based login restrictions, and product management.

The application follows a layered architecture with clear separation of responsibilities. It uses JWT for stateless authentication, PostgreSQL for product persistence, and in-memory storage for authentication-related data in the current implementation.

2. KEY FEATURES

- User registration with input validation.
- Email-based OTP verification and OTP resend functionality.
- Secure password storage using BCrypt hashing.
- JWT-based login and authentication.
- Token revocation during logout.
- Role-based access control for Standard Users and Administrators.
- Administrator account creation through bootstrap configuration.
- Country-based login restrictions using GeoLite2.
- Product CRUD operations using PostgreSQL.
- Pagination and sorting for product listing.
- Centralized exception handling.
- API documentation using Swagger/OpenAPI.

3. TECHNOLOGY STACK AND WHY IT IS USED

Java 23 and Spring Boot 4.2.0:
Used to build the backend REST application with a modular structure and dependency injection.

Spring Security:
Handles authentication, authorization, endpoint protection, and security filter configuration.

JWT (JJWT):
Provides stateless authentication. Tokens contain user identity, role, expiration, and a unique token ID. This avoids maintaining a server-side session for every authenticated request.

BCrypt:
Hashes passwords and OTP values before storage, preventing sensitive credentials from being stored as plain text.

PostgreSQL and Spring Data JPA:
Provide relational data persistence for product management. JPA simplifies database operations through repository abstractions.

Hibernate:
Handles entity-to-table mapping and database interaction.

Spring Validation:
Validates incoming request data and rejects invalid input before business logic is executed.

GeoLite2:
Provides country information based on client IP addresses, enabling country-based login restrictions.

Springdoc OpenAPI:
Generates interactive API documentation through Swagger UI.

JUnit 5 and Mockito:
Support unit testing of business logic and isolated component behavior.

4. ARCHITECTURE AND DESIGN HIGHLIGHTS

The application follows a layered architecture:

- Controller Layer: Exposes REST endpoints and handles HTTP requests and responses.
- Service Layer: Contains business logic and coordinates application operations.
- Repository Layer: Handles database access through Spring Data JPA.
- Entity Layer: Represents persistent database objects.
- DTO Layer: Separates API request and response structures from internal entities.
- Security Layer: Handles JWT validation, authentication, authorization, and token revocation.

Important design decisions:

- Constructor-based dependency injection improves testability and makes dependencies explicit.
- Stateless JWT authentication supports horizontal scalability without HTTP session management.
- Role-based authorization ensures that administrator-only operations are protected.
- OTP expiration and attempt limits reduce the risk of OTP misuse.
- BCrypt protects stored passwords and OTP hashes.
- UUID identifiers avoid predictable sequential resource IDs.
- BigDecimal is used for product prices to avoid floating-point precision issues.
- DTOs prevent direct exposure of internal entity structures.
- Pagination and sorting improve product listing efficiency.
- Centralized exception handling provides consistent API error responses.
- Configuration-driven settings avoid hardcoding environment-specific values.

5. CURRENT IMPLEMENTATION CONSIDERATIONS

- Product information is persisted in PostgreSQL.
- User accounts, OTP challenges, and revoked JWT identifiers currently use in-memory storage. This data is lost when the application restarts.
- The current in-memory authentication stores are suitable for the assignment but should be replaced with persistent or shared storage for production and multi-instance deployments.
- Country-based restrictions depend on the GeoLite2 database and correct trusted-proxy configuration.
- Integration testing and production security hardening remain areas for further improvement.

6. FUTURE ENHANCEMENTS

- Persist user accounts, OTP challenges, and revoked tokens in PostgreSQL or another suitable data store.
- Introduce Redis for shared token revocation, OTP state, and distributed rate limiting.
- Implement refresh tokens and token rotation.
- Integrate an email service such as AWS SES for OTP delivery.
- Add login rate limiting, account lockout policies, and audit logging.
- Expand automated testing with integration tests, Testcontainers, and WireMock.
- Add Docker-based deployment and CI/CD pipelines using GitHub Actions.
- Integrate monitoring, structured logging, and application health checks.
- Use AWS Secrets Manager or an equivalent service for secure secret management.

7. CONCLUSION

Auth System demonstrates a modular Spring Boot backend with secure authentication, role-based authorization, country-based access control, and database-backed product management.

The design emphasizes separation of concerns, security, maintainability, and testability. Its modular structure provides a foundation for extending the application into a production-ready backend system.