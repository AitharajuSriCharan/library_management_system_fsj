# Library Management System (Spring Boot + Thymeleaf + MySQL)

A role-based **Library Management System** built with **Spring Boot 3**, **Spring Security 6**, **Spring Data JPA**, **MySQL**, **Thymeleaf**, and **Bootstrap 5**, structured using strict MVC architecture for quick deployment locally or in **byteXL**.

---

## Default Login Credentials

On first startup, `DataInitializer` automatically seeds these accounts (BCrypt-hashed) and 4 sample books:

| Role | Username | Password | Landing Page |
|---|---|---|---|
| **ADMIN** | `admin` | `admin123` | `/admin/dashboard` |
| **STUDENT** | `student` | `student123` | `/student/dashboard` |

---

## Requirements Implemented

- Login page with username & password authentication (`/login`)
- Two roles: `ADMIN` and `STUDENT` stored in MySQL (`users` table)
- Automatic role-based redirect after login (`CustomLoginSuccessHandler`)
- Admin can **add, view, update, and delete** books (`/admin/dashboard`, `/admin/books/**`)
- Student can **only view and search** books (`/student/dashboard`)
- Direct URL protection: students visiting `/admin/**` receive HTTP 403 (`access-denied.html`)
- MySQL persistence using Spring Data JPA (`users` and `books` tables)
- Thymeleaf + HTML + CSS + Bootstrap 5 responsive frontend
- Bean Validation (`@NotBlank`, `@Size`, `@Min`, `@Max`), duplicate ISBN checks, quantity validation, and global error handling (`@ControllerAdvice` + custom `error.html`)
- Secure POST `/logout` with CSRF protection, session invalidation, and cookie cleanup
- Strict MVC architecture (`entity`, `repository`, `service`, `controller`, `config`, `exception`)

---

## Project Structure

```text
library-management-system/
├── pom.xml
├── sql/
│   └── setup.sql
└── src/main/
    ├── java/com/bytexl/library/
    │   ├── LibraryManagementApplication.java
    │   ├── config/
    │   │   ├── CustomLoginSuccessHandler.java
    │   │   ├── DataInitializer.java
    │   │   └── SecurityConfig.java
    │   ├── controller/
    │   │   ├── AdminController.java
    │   │   ├── AuthController.java
    │   │   └── StudentController.java
    │   ├── entity/
    │   │   ├── Book.java
    │   │   ├── Role.java
    │   │   └── User.java
    │   ├── exception/
    │   │   ├── DuplicateResourceException.java
    │   │   ├── GlobalExceptionHandler.java
    │   │   └── ResourceNotFoundException.java
    │   ├── repository/
    │   │   ├── BookRepository.java
    │   │   └── UserRepository.java
    │   └── service/
    │       ├── BookService.java
    │       ├── BookServiceImpl.java
    │       └── CustomUserDetailsService.java
    └── resources/
        ├── application.properties
        ├── static/css/style.css
        └── templates/
            ├── access-denied.html
            ├── admin-dashboard.html
            ├── book-form.html
            ├── error.html
            ├── login.html
            ├── student-dashboard.html
            └── fragments/navbar.html
```

---

## How to Run (Local or byteXL)

### 1. Ensure MySQL is running
Optionally run `sql/setup.sql`. The app also creates `library_db` automatically if your MySQL user has permission.

### 2. Configure database credentials
Update `src/main/resources/application.properties` or set environment variables:

```properties
DB_URL=jdbc:mysql://localhost:3306/library_db?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
DB_USERNAME=root
DB_PASSWORD=root
PORT=8080
```

> **In byteXL:** If byteXL assigns a different MySQL password, port, or database name, update `spring.datasource.url`, `spring.datasource.username`, and `spring.datasource.password` accordingly.

### 3. Build and run
```bash
mvn spring-boot:run
```

Open `http://localhost:8080` (or the preview URL provided by byteXL).

---

## Verification Tests

Run the MVC + Spring Security slice tests (no MySQL required):

```bash
mvn test
```
