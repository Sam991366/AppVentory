# Fitness Tracker API (AppVentory)

Spring Boot RESTful API for managing users, workout plans, and activity logs.

## Stack
- Spring Boot 3, Java 21
- Spring Web, Spring Data JPA, H2
- Bean Validation (Jakarta)
- Spring Security (Basic Auth)
- springdoc-openapi (Swagger UI)

## Run
```bash
./gradlew bootRun
```

H2 Console: `/h2-console`

Swagger UI: `/swagger-ui/index.html`

## Configuration
See `src/main/resources/application.properties` for H2 and JPA settings.

## Authentication
- JWT (JSON Web Token) based authentication
- Login endpoint: `POST /api/auth/login`
- Refresh token endpoint: `POST /api/auth/refresh`
- Default admin: `admin` / `admin1234`
- Or create a user via `POST /api/users` (password is encoded)

### JWT Usage
1. Login with credentials to get access and refresh tokens
2. Use access token in Authorization header: `Bearer <token>`
3. Refresh access token using refresh token when expired
4. Tokens expire after 24 hours (access) and 7 days (refresh)

## Endpoints (high level)
### Authentication
- `POST /api/auth/login` - Login and get JWT tokens

### User Management
- `POST /api/users`, `GET /api/users`, `GET /api/users/{id}`, `PUT /api/users/{id}`, `DELETE /api/users/{id}`

### Workout Plans
- `POST /api/users/{userId}/plans`, `GET /api/users/{userId}/plans`, `GET /api/users/{userId}/plans/{id}`, `PUT /api/users/{userId}/plans/{id}`, `DELETE /api/users/{userId}/plans/{id}`

### Activity Logs
- `POST /api/plans/{planId}/logs`, `GET /api/plans/{planId}/logs`, `GET /api/plans/{planId}/logs/{id}`, `PUT /api/plans/{planId}/logs/{id}`, `DELETE /api/plans/{planId}/logs/{id}`


- Unit tests with Mockito
- Basic integration test using random port and H2

## Notes
- Error handling via global exception handler
- Role-based access via Spring Security
