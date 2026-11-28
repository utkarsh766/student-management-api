# Student Academic Management & Authentication System

A REST API for managing students, courses, attendance and marks, secured with **JWT authentication** and **role-based authorization**. Built with **Spring Boot, Spring Security, Spring Data JPA (Hibernate) and MySQL**.

> This project started as a Servlet/JSP/JDBC web app and was rebuilt as a stateless REST API.

## Tech stack

| Area | Technology |
|------|------------|
| Language | Java 21 |
| Framework | Spring Boot 3.3 (Web, Validation) |
| Security | Spring Security 6, JWT (jjwt 0.12), BCrypt |
| Persistence | Spring Data JPA, Hibernate, MySQL |
| Build | Maven |
| API testing | Postman (collection included) |

## Features

- **JWT login**: the server returns a signed token, which is sent as `Authorization: Bearer <token>`. No server-side sessions.
- **Roles**: `ADMIN` and `TEACHER`, enforced with `@PreAuthorize` on each endpoint.
- **Students**: full CRUD, pagination and search by name, linked to a course.
- **Courses**: full CRUD. A course that still has students cannot be deleted.
- **Attendance**: mark, update and delete per student per day (one record per student per date), plus an attendance percentage summary.
- **Marks**: per student, subject and semester (score 0-100), plus an average-score summary.
- **Validation**: request bodies are validated (email format, 10-digit mobile, score range, no future dates).
- **Clean error responses**: one JSON error format for 400, 401, 403, 404, 409 and 500 through a global exception handler.
- **No secrets in code**: the database password, JWT secret and admin password come from configuration.

## Who can do what

| Endpoint group | ADMIN | TEACHER |
|----------------|:-----:|:-------:|
| Login | yes | yes |
| Register new users | yes | no |
| View students, courses, attendance, marks, dashboard | yes | yes |
| Create / update / delete students and courses | yes | no |
| Create / update attendance and marks | yes | yes |
| Delete attendance and marks | yes | no |

## API endpoints

| Method | URL | Description |
|--------|-----|-------------|
| POST | `/api/auth/login` | Login, returns JWT (public) |
| POST | `/api/auth/register` | Create a user (ADMIN) |
| GET / POST | `/api/courses` | List / create courses |
| GET / PUT / DELETE | `/api/courses/{id}` | One course |
| GET / POST | `/api/students` | List (`?search=&page=&size=`) / create students |
| GET / PUT / DELETE | `/api/students/{id}` | One student |
| GET / POST | `/api/attendance` | List (paged) / mark attendance |
| GET | `/api/attendance/student/{studentId}` | Attendance of one student |
| GET | `/api/attendance/student/{studentId}/summary` | Attendance percentage |
| PUT / DELETE | `/api/attendance/{id}` | Update / delete a record |
| GET / POST | `/api/marks` | List (paged) / add marks |
| GET | `/api/marks/student/{studentId}` | Marks of one student |
| GET | `/api/marks/student/{studentId}/summary` | Average score |
| PUT / DELETE | `/api/marks/{id}` | Update / delete a record |
| GET | `/api/dashboard/stats` | Totals for students, courses, attendance, marks |

## Project structure

```
src/main/java/com/sms
├── config        SecurityConfig, DataInitializer (first admin)
├── controller    REST endpoints + role rules
├── dto           request / response records with validation
├── entity        JPA entities (User, Course, Student, Attendance, Marks)
├── exception     custom exceptions + GlobalExceptionHandler
├── repository    Spring Data JPA repositories
├── security      JwtService, JwtAuthenticationFilter, UserDetailsServiceImpl
└── service       business logic
```

Request flow: `Controller -> Service -> Repository -> MySQL`. For secured URLs, `JwtAuthenticationFilter` reads the token before the controller runs.

## How to run

**Requirements:** Java 21, Maven, MySQL 8.

1. Make sure MySQL is running. The database `sms_boot` is created automatically on first start.
2. Copy `local.properties.example` to `local.properties` (same folder as `pom.xml`) and fill in your values:
   ```properties
   spring.datasource.password=your_mysql_password
   app.jwt.secret=a-long-random-text-of-at-least-32-characters
   app.admin.password=choose_a_strong_admin_password
   ```
   `local.properties` is in `.gitignore`, so it is never uploaded.
   If your MySQL user is not `root`, also add `spring.datasource.username=...`.
3. Start the app from the project folder:
   ```bash
   mvn spring-boot:run
   ```
4. The API runs at `http://localhost:8080`. On first start an `admin` user is created with the password from step 2.

You can use environment variables instead of the file (`DB_PASSWORD`, `JWT_SECRET`, `ADMIN_PASSWORD`, and optionally `DB_USERNAME`, `DB_URL`).

## Try it

```bash
# 1. Login
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"<your admin password>"}'

# 2. Use the token
curl http://localhost:8080/api/students -H "Authorization: Bearer <token>"
```

Or import `postman/Student-Management-API.postman_collection.json` into Postman, set the `adminPassword` collection variable, and run the collection in order. It saves the token and ids automatically and also checks the error cases (401, 403, 400, 409).

## Example error response

```json
{
  "timestamp": "2026-01-10T10:15:30Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "details": ["email: Email is not valid", "name: Name is required"]
}
```

## Design notes

- **Stateless authentication**: the JWT carries the username and role and is signed with HS256; expiry defaults to 1 hour (`JWT_EXPIRATION_MS`).
- **Passwords** are stored only as BCrypt hashes.
- **DTOs** keep database entities out of the API, so the password hash can never leak in a response.
- **Unique rules in the database too**: student email, course name, and one attendance record per student per day.
- **CSRF is disabled on purpose**: the API uses no cookies, and the token is sent in a header.
