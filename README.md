# Property Management API

Spring Boot REST API for a small property management system. Java 21, Maven, Spring Data JPA, Spring Security/JWT, PostgreSQL, Flyway. Intended for Render (Docker) + Neon PostgreSQL.

## Included
- Admin login with JWT bearer tokens; BCrypt password hashing.
- Optional restricted demo test user for units, unit types, and residents only.
- Super admin seeded from environment variables and protected from update/delete through the user API.
- CRUD for users, units, unit types, residents.
- Search + pagination (default 10; max 100).
- Unit type and unit defaults; sample resident.
- Flyway schema migration; Dockerfile; Render blueprint.

**Owner assumption:** Unit dashboard owner is derived from the first resident assigned to that unit. Resident-to-unit is optional and many residents may share a unit. If you need a separate legal owner/person entity, add it as a distinct domain model.

## Run locally
Requirements: JDK 21, Maven 3.9+, PostgreSQL 15+.
1. Create a database named `property_management`.
2. Copy `.env.example` to `.env` and set values. Spring Boot does not automatically load `.env`; export the variables in your shell or configure them in your IDE.
3. Ensure `JWT_SECRET` is at least 32 characters (use a random secret) and `APP_BOOTSTRAP_PASSWORD` is at least 12 characters.
   To enable the login page's Quick Demo Test User button, set `APP_DEMO_ENABLED=true` and provide `APP_DEMO_PASSWORD` with at least 12 characters. The demo user is seeded with the `DEMO` role, can view the Users table, and cannot create, update, or delete users. Enable this only with disposable demo data; the demo-login endpoint does not require a password.
4. Run:
   ```bash
   mvn clean spring-boot:run
   ```
5. API base: `http://localhost:8080/api/v1`; health: `http://localhost:8080/actuator/health`; Swagger UI: `http://localhost:8080/swagger-ui/index.html`.

On Windows PowerShell, set variables for the current terminal with `$env:SPRING_DATASOURCE_URL="jdbc:postgresql://localhost:5432/property_management"` etc. Do not commit real credentials.

## Neon connection
In Neon Console choose **Connect**, select branch/database/role, and copy the JDBC-compatible connection details. Set:
- `SPRING_DATASOURCE_URL=jdbc:postgresql://HOST/DB?sslmode=require`
- `SPRING_DATASOURCE_USERNAME=...`
- `SPRING_DATASOURCE_PASSWORD=...`

Neon often displays a `postgresql://user:password@host/db?...` URL. For Spring JDBC, use `jdbc:postgresql://host/db?...` as the URL and set username/password separately. Keep `sslmode=require`. A pooled hostname (`-pooler`) is suitable for application runtime. Do not paste credentials into source control.

## Deploy to Render
1. Push this project to a GitHub repository.
2. In Render, create **New > Blueprint** and select the repository (or create a Docker web service using the Dockerfile).
3. Create a Neon database and copy its connection information.
4. Set the secrets in Render service environment:
   - `SPRING_DATASOURCE_URL`
   - `SPRING_DATASOURCE_USERNAME`
   - `SPRING_DATASOURCE_PASSWORD`
   - `JWT_SECRET` (32+ random bytes; use a secret manager/password generator)
   - `APP_BOOTSTRAP_USERNAME`
   - `APP_BOOTSTRAP_PASSWORD` (unique, 12+ characters)
   - `APP_CORS_ALLOWED_ORIGINS` (your deployed frontend origin; comma-separated origins)
5. Deploy. Render injects `PORT`; the Docker entrypoint uses it. Flyway runs migrations at startup.
6. Test `https://YOUR-SERVICE.onrender.com/actuator/health`, then authenticate at `/api/v1/auth/login`.

The default super admin is created only if the configured username does not already exist. Set a strong bootstrap password before first production deployment. If you later rotate the bootstrap password, this initializer will not reset an existing user's password.

Demo access is disabled by default. When enabled, `APP_DEMO_USERNAME` defaults to `demo`; `APP_DEMO_PASSWORD` is required to create the account. The login page's quick-demo endpoint issues a demo token without a password, so do not enable it against production or personal data. A demo account can view users and create, edit, and delete units, unit types, and residents.

## API endpoints
All business API endpoints except login require `Authorization: Bearer <accessToken>`. Actuator health and the Swagger/OpenAPI documentation routes are public.

Open Swagger UI at `http://localhost:8080/swagger-ui/index.html`. Use `POST /api/v1/auth/login` to get an access token, then select **Authorize** and enter the token (without the `Bearer ` prefix) to try protected endpoints. The OpenAPI document is available at `http://localhost:8080/v3/api-docs`.

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/v1/auth/login` | Login |
| POST | `/api/v1/auth/demo` | Optional passwordless demo login (disabled unless configured) |
| GET/POST | `/api/v1/users` | List users (ADMIN and DEMO); create users (ADMIN only) |
| PUT/DELETE | `/api/v1/users/{id}` | Update/delete admin (super admin protected) |
| GET/POST | `/api/v1/units` | List/create units |
| PUT/DELETE | `/api/v1/units/{id}` | Update/delete unit |
| GET | `/api/v1/units/options?search=10` | Lightweight unit autocomplete |
| GET/POST | `/api/v1/unit-types` | List/create unit types |
| GET | `/api/v1/unit-types/options` | Dropdown options |
| PUT/DELETE | `/api/v1/unit-types/{id}` | Update/delete unit type |
| GET/POST | `/api/v1/residents` | List/create residents |
| PUT/DELETE | `/api/v1/residents/{id}` | Update/delete resident |

### Search and pagination
Example: `GET /api/v1/residents?search=john&page=0&size=10`.
Page is zero-based. Response contains `content`, `page`, `size`, `totalElements`, `totalPages`, `first`, `last`.

### Example request bodies
Login:
```json
{"username":"superadmin","password":"your-bootstrap-password"}
```
Create user:
```json
{"firstName":"Jane","lastName":"Admin","username":"jane.admin","password":"a-unique-password-123"}
```
Create unit:
```json
{"name":"1003","unitTypeId":1}
```
Create resident:
```json
{"firstName":"Alex","lastName":"Smith","contactNo":"09171234567","email":"alex@example.com","unitId":1}
```

## Engineering notes / before production
- Add integration tests against PostgreSQL/Testcontainers and CI pipeline.
- Add rate limiting / login throttling, audit logs, password reset, account disablement, and refresh-token strategy if required.
- The `ADMIN` and `DEMO` roles are enforced by the API; demo users are limited to units, unit types, and residents.
- Current owner derivation is a display convenience, not a legal ownership model.
- Review CORS origins and secrets before production. Use a separate Neon branch/database for staging.
