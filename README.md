# Secure Multi-Tenant SaaS Portal

Multi-tenant SaaS platform with Role-Based Access Control using **Spring Boot, OAuth2, JWT, Angular, MongoDB, Azure DevOps, Jenkins, GitHub Actions**.

## Features
- 🏢 Multi-tenant architecture with tenant isolation
- 🔐 JWT-based authentication with BCrypt password hashing
- 🛡️ Role-Based Access Control (RBAC) — 5 role levels
- 👥 Tenant-scoped user management
- 📊 Permission-aware dashboard
- 🔒 Zero-trust inter-service security

## Roles & Permissions
| Role | Users | Tenants | Reports | Settings |
|------|-------|---------|---------|----------|
| SUPER_ADMIN | ✅ | ✅ | ✅ | ✅ |
| TENANT_ADMIN | ✅ (own) | ❌ | ✅ | ❌ |
| MANAGER | ❌ | ❌ | ✅ | ❌ |
| USER | ❌ | ❌ | ❌ | ❌ |
| VIEWER | ❌ | ❌ | ❌ | ❌ |

## Tech Stack
| Layer | Tech |
|-------|------|
| Backend | Java 17, Spring Boot 3.2, Spring Security |
| Auth | JWT (jjwt 0.12), BCrypt |
| Frontend | Angular 17 |
| Database | MongoDB 7 |
| DevOps | Docker, Docker Compose |

## Quick Start

### Run with Docker
```bash
docker-compose up --build
```

### Run Locally

**Backend:**
```bash
cd backend
mvn spring-boot:run
```

**Frontend:**
```bash
cd frontend
npm install
npm start
```

## API Endpoints
| Method | Endpoint | Auth | Description |
|--------|----------|------|-------------|
| POST | `/api/auth/login` | Public | Login |
| POST | `/api/auth/register` | Public | Register |
| GET | `/api/me` | Any | Current user |
| GET | `/api/tenant/{id}/users` | Admin | List users |
| GET | `/api/admin/tenants` | Super Admin | List tenants |
| POST | `/api/admin/tenants` | Super Admin | Create tenant |
| PATCH | `/api/admin/users/{id}/role` | Admin | Update role |

## Seed Data
On startup, create a tenant via the API, then register users.
Demo setup:
```bash
# 1. Create a tenant (run with curl)
curl -X POST http://localhost:8081/api/admin/tenants \
  -H "Content-Type: application/json" \
  -d '{"name":"Demo Corp","slug":"demo","plan":"enterprise","maxUsers":100}'

# 2. Register admin user
curl -X POST http://localhost:8081/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"email":"admin@demo.com","password":"admin123","firstName":"Admin","lastName":"User","tenantId":"<tenant-id>"}'
```

## Access
- Frontend: http://localhost:3001
- Backend API: http://localhost:8081
