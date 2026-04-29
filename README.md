# JWT Auth Service

Production-ready authentication service with JWT access tokens, refresh tokens, role-based access control.

> Java 17 · Spring Boot 3.2 · Spring Security · JJWT 0.12 · PostgreSQL · Docker

## Features
- Register / Login with JWT
- Refresh token rotation (revoke on use)
- Token validation endpoint (for other microservices)
- Logout (revoke all refresh tokens)
- Role-based: ROLE_USER, ROLE_ADMIN
- BCrypt password hashing
- Swagger UI at `/swagger-ui.html`

## Quick start
```bash
docker-compose up --build
```
API at http://localhost:8080 · Docs at http://localhost:8080/swagger-ui.html

## Endpoints
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | /api/auth/register | Register |
| POST | /api/auth/login | Login → JWT + refresh token |
| POST | /api/auth/refresh | Get new access token |
| POST | /api/auth/logout | Revoke refresh tokens |
| GET | /api/auth/validate?token= | Validate JWT |

## License
MIT — Kenza Nabaghi
