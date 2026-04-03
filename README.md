# Finance Dashboard — Backend API

A role-based finance data processing backend built with Java 21 and Spring Boot 3. Built as part of the Zorvyn FinTech Backend Developer Intern screening assessment.

---

## Tech Stack

| Layer | Technology |
|---|---|
| Language | Java 21 |
| Framework | Spring Boot 3.2.3 |
| Security | Spring Security + JWT (jjwt 0.12.3) |
| ORM | Spring Data JPA + Hibernate |
| Database | MySQL 8 |
| Validation | Jakarta Bean Validation |
| Docs | SpringDoc OpenAPI (Swagger UI) |
| Build | Maven |

---

## Project Structure

```
src/main/java/com/zorvyn/finance/
├── config/           → SecurityConfig, SwaggerConfig
├── controller/       → AuthController, UserController, RecordController, DashboardController
├── dto/
│   ├── request/      → LoginRequest, RegisterRequest, CreateRecordRequest, UpdateRecordRequest, UpdateUserStatusRequest
│   └── response/     → ApiResponse, AuthResponse, UserResponse, RecordResponse, PageResponse, DashboardSummaryResponse, MonthlyTrendResponse
├── entity/
│   └── enums/        → Role, RecordType, Category
├── exception/        → GlobalExceptionHandler + custom exceptions
├── repository/       → UserRepository, FinancialRecordRepository
├── security/         → JwtUtil, JwtAuthenticationFilter, CustomUserDetailsService
├── service/          → AuthService, UserService, RecordService, DashboardService
└── specification/    → RecordSpecification (dynamic filtering)
```

---

## Setup and Running Locally

### Prerequisites

- Java 21
- Maven 3.9+
- MySQL 8 running locally

### Steps

**1. Clone the repository**

```bash
git clone https://github.com/Abhxay/finance-dashboard.git
cd finance-dashboard
```

**2. Create the database**

```sql
CREATE DATABASE finance_dashboard;
```

**3. Configure credentials**

Open `src/main/resources/application.properties` and update:

```properties
spring.datasource.username=your_mysql_username
spring.datasource.password=your_mysql_password
```

**4. Run the application**

```bash
mvn spring-boot:run
```

The server starts at `http://localhost:8080`.

**5. Open Swagger UI**

```
http://localhost:8080/swagger-ui.html
```

---

## Role System

| Role | View Records | View Dashboard | Create / Update Records | Delete Records | Manage Users |
|---|---|---|---|---|---|
| VIEWER | ✅ | Summary only | ❌ | ❌ | ❌ |
| ANALYST | ✅ | Full access | ✅ | ❌ | ❌ |
| ADMIN | ✅ | Full access | ✅ | ✅ | ✅ |

Access control is enforced at the method level using `@PreAuthorize` with Spring Security's method security.

---

## API Reference

### Authentication

| Method | Endpoint | Auth | Description |
|---|---|---|---|
| POST | `/api/auth/register` | Public | Register a new user |
| POST | `/api/auth/login` | Public | Login and receive JWT |

### Users

| Method | Endpoint | Role | Description |
|---|---|---|---|
| GET | `/api/users` | ADMIN | List all users |
| GET | `/api/users/{id}` | ADMIN | Get user by ID |
| PATCH | `/api/users/{id}/status` | ADMIN | Activate or deactivate a user |

### Financial Records

| Method | Endpoint | Role | Description |
|---|---|---|---|
| POST | `/api/records` | ANALYST, ADMIN | Create a record |
| GET | `/api/records` | ALL | List records with filters and pagination |
| GET | `/api/records/{id}` | ALL | Get single record |
| PUT | `/api/records/{id}` | ANALYST, ADMIN | Update a record |
| DELETE | `/api/records/{id}` | ADMIN | Soft-delete a record |

**Filter parameters for GET /api/records:**

| Param | Type | Example |
|---|---|---|
| type | INCOME or EXPENSE | `?type=EXPENSE` |
| category | See categories below | `?category=FOOD` |
| startDate | yyyy-MM-dd | `?startDate=2025-01-01` |
| endDate | yyyy-MM-dd | `?endDate=2025-12-31` |
| page | integer (default 0) | `?page=0` |
| size | integer (default 10) | `?size=20` |

### Dashboard

| Method | Endpoint | Role | Description |
|---|---|---|---|
| GET | `/api/dashboard/summary` | ALL | Total income, expenses, net balance, category breakdown, recent 5 records |
| GET | `/api/dashboard/trends` | ANALYST, ADMIN | Monthly income vs expense for last N months |
| GET | `/api/dashboard/category-breakdown` | ANALYST, ADMIN | Totals grouped by category, optionally filtered by type |

---

## Sample curl Commands

**Register an admin:**

```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","email":"admin@zorvyn.com","password":"admin123","role":"ADMIN"}'
```

**Login:**

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}'
```

**Create a record (use token from login):**

```bash
curl -X POST http://localhost:8080/api/records \
  -H "Authorization: Bearer <your_token>" \
  -H "Content-Type: application/json" \
  -d '{"amount":50000,"type":"INCOME","category":"SALARY","date":"2025-04-01","notes":"April salary"}'
```

**Get dashboard summary:**

```bash
curl http://localhost:8080/api/dashboard/summary \
  -H "Authorization: Bearer <your_token>"
```

**Get monthly trend for last 6 months:**

```bash
curl "http://localhost:8080/api/dashboard/trends?months=6" \
  -H "Authorization: Bearer <your_token>"
```

**Filter records by category and date range:**

```bash
curl "http://localhost:8080/api/records?category=FOOD&startDate=2025-01-01&endDate=2025-03-31&page=0&size=10" \
  -H "Authorization: Bearer <your_token>"
```

---

## Available Categories

`SALARY`, `FREELANCE`, `BUSINESS`, `FOOD`, `TRANSPORT`, `UTILITIES`, `HEALTHCARE`, `ENTERTAINMENT`, `EDUCATION`, `RENT`, `INVESTMENT`, `SHOPPING`, `OTHER`

---

## Design Decisions and Assumptions

**Soft deletes:** Records are never permanently removed from the database. A `is_deleted` flag is set to `true` on delete. All queries filter deleted records out automatically.

**ANALYST can create and update records:** The assignment left this open — I assumed analysts should have write access to records since they work with financial data, but cannot delete or manage users.

**JWT expiration:** Tokens expire after 24 hours (configurable via `jwt.expiration` in properties).

**Pagination defaults:** Record listing defaults to page 0, size 10, sorted by date descending.

**Password storage:** BCrypt with default strength (10 rounds).

**User status check on login:** If an admin deactivates a user, that user cannot log in even with a valid password — enforced in `CustomUserDetailsService`.

**Monthly trend query:** Pulls data from MySQL using JPQL with `YEAR()` and `MONTH()` functions grouped by year and month.

---

## Optional Enhancements Included

- JWT authentication with Bearer token
- Pagination and sorting on record listing
- Dynamic multi-field filtering via JPA Specifications
- Soft delete with automatic query filtering
- Swagger UI with JWT authorization support
- Global exception handler with field-level validation errors
- Clean `ApiResponse<T>` wrapper on all endpoints

---

## Contact

**Abhay Thakur**  
GitHub: [github.com/Abhxay](https://github.com/Abhxay)  
Email: abhaysinghthakur112212@gmail.com
