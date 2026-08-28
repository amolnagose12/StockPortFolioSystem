# Stock Portfolio Alert System - Architectural Changes & Auth Implementation

## Overview
This document records all structural, architectural, and design updates implemented for **US1 (User Registration)** and **US2 (User Login & Authentication)** in accordance with `Real Time Portfolio Alerts.pdf`.

---

## 1. Summary of Major Changes

### 1.1 Separation of Packages
- **`com.stockportfolio.validation`**:
  - Contains [`UserValidator.java`](src/main/java/com/stockportfolio/validation/UserValidator.java) for business-level validation (DB uniqueness of username and email).
  - Contains [`UserRegistrationValidator.java`](src/main/java/com/stockportfolio/validation/UserRegistrationValidator.java) using functional Java 8 `Predicate` compositions for strict email (RFC 5322) and password complexity rules (length >= 8, uppercase, lowercase, numbers, special characters `[@, #, $, %, ^, *, -, _]`).
- **`com.stockportfolio.mapper`**:
  - Contains [`UserMapper.java`](src/main/java/com/stockportfolio/mapper/UserMapper.java) dedicated to converting entities (`User`) to DTOs (`UserResponseDTO`, `AuthResponseDTO`).
- **`com.stockportfolio.dto`**:
  - Strict naming convention where all DTO classes have the `DTO` suffix:
    - Requests: `RegisterRequestDTO`, `LoginRequestDTO`, `RefreshTokenRequestDTO`.
    - Responses: `ResponseDTO`, `UserResponseDTO`, `AuthResponseDTO`.

---

### 1.2 Response Structure (`ResponseDTO`)
- Renamed legacy `ApiResponseDTO` to `ResponseDTO<T>`.
- Simplified format containing exactly two core fields:
  ```java
  public class ResponseDTO<T> {
      private String message;
      private T data;
  }
  ```
- Controller methods consistently return:
  `new ResponseEntity<>(new ResponseDTO<>(message, data), HttpStatus.<STATUS>);`

---

### 1.3 Best-Practice Token Lifecycle
- **User Registration (`POST /api/v1/auth/register`)**:
  - Registration is kept clean and lightweight.
  - Validates input credentials, hashes passwords via `BCryptPasswordEncoder`, creates `ROLE_USER`, and saves to the database.
  - Returns `HttpStatus.CREATED (201)` with `UserResponseDTO` (no JWT generated here).
- **User Login (`POST /api/v1/auth/login`)**:
  - Accepts username or email (`@JsonAlias` allows `"username"`, `"email"`, or `"usernameOrEmail"`).
  - Verifies credentials against BCrypt hashes.
  - Generates both:
    1. **Access Token** (JWT, short-lived, used in `Authorization: Bearer <token>` header).
    2. **Refresh Token** (JWT, long-lived, used to renew expired access tokens).
  - Returns `HttpStatus.ACCEPTED (202)` with `AuthResponseDTO`.
- **Token Refresh (`POST /api/v1/auth/refresh-token`)**:
  - Accepts a valid refresh token.
  - Returns `HttpStatus.OK (200)` with new Access Token and Refresh Token pairs.

---

### 1.4 Database & Pre-Seeding
- **MySQL Configuration**:
  - Default database: `jdbc:mysql://localhost:3306/stockportfoliodb?createDatabaseIfNotExist=true`.
  - Dialect set cleanly to `org.hibernate.dialect.MySQLDialect`.
  - `open-in-view: false` enabled to optimize database connections.
- **Data Initializer ([`DataInitializer.java`](src/main/java/com/stockportfolio/config/DataInitializer.java))**:
  - Automatically provisions sample users if the database is empty:
    - **Demo User**: Username: `demo_user` | Email: `demo.user@stockportfolio.com` | Password: `Password@123`
    - **Admin User**: Username: `admin` | Email: `admin@stockportfolio.com` | Password: `Password@123`
  - Automatically seeds top 10 NSE stocks (`RELIANCE`, `TCS`, `HDFCBANK`, `INFY`, `ICICIBANK`, `ITC`, `SBIN`, `BHARTIARTL`, `LT`, `TATAMOTORS`).

---

### 1.5 Sensitive Credentials Isolation (`.env`)
- Added `dotenv-java` dependency to [`pom.xml`](pom.xml) and hooked into [`StockPortfolioApplication.java`](src/main/java/com/stockportfolio/StockPortfolioApplication.java).
- Created [`.env`](.env) in project root for local development secrets (DB credentials, JWT secret, RabbitMQ, Mail SMTP).
- Created [`.env.example`](.env.example) template.
- Added `.env` to [`.gitignore`](.gitignore) to prevent accidental leaks.

---

## 2. REST Endpoints Specification

### 2.1 Register User (US1)
- **URL**: `POST /api/v1/auth/register`
- **Request Body**:
  ```json
  {
    "username": "gunjan_sharma",
    "email": "gunjan.sharma@bridgeit.com",
    "password": "Password@123",
    "fullName": "Gunjan Sharma"
  }
  ```
- **Response (201 Created)**:
  ```json
  {
    "message": "User registered successfully",
    "data": {
      "id": 1,
      "username": "gunjan_sharma",
      "email": "gunjan.sharma@bridgeit.com",
      "fullName": "Gunjan Sharma",
      "roles": ["ROLE_USER"],
      "enabled": true,
      "createdAt": "2026-08-28T00:50:00"
    }
  }
  ```

---

### 2.2 Login User (US2)
- **URL**: `POST /api/v1/auth/login`
- **Request Body**:
  ```json
  {
    "username": "gunjan_sharma",
    "password": "Password@123"
  }
  ```
- **Response (202 Accepted)**:
  ```json
  {
    "message": "User logged in successfully",
    "data": {
      "accessToken": "eyJhbGciOiJIUzI1NiJ9...",
      "refreshToken": "eyJhbGciOiJIUzI1NiJ9...",
      "tokenType": "Bearer",
      "expiresIn": 86400,
      "userId": 1,
      "username": "gunjan_sharma",
      "email": "gunjan.sharma@bridgeit.com",
      "fullName": "Gunjan Sharma",
      "roles": ["ROLE_USER"]
    }
  }
  ```

---

### 2.3 Refresh Token
- **URL**: `POST /api/v1/auth/refresh-token`
- **Request Body**:
  ```json
  {
    "refreshToken": "eyJhbGciOiJIUzI1NiJ9..."
  }
  ```
- **Response (200 OK)**:
  ```json
  {
    "message": "Token refreshed successfully",
    "data": {
      "accessToken": "eyJhbGciOiJIUzI1NiJ9...",
      "refreshToken": "eyJhbGciOiJIUzI1NiJ9...",
      "tokenType": "Bearer",
      "expiresIn": 86400,
      "userId": 1,
      "username": "gunjan_sharma",
      "email": "gunjan.sharma@bridgeit.com",
      "fullName": "Gunjan Sharma",
      "roles": ["ROLE_USER"]
    }
  }
  ```

---

### 2.4 Authenticated User Profile
- **URL**: `GET /api/v1/auth/me`
- **Header**: `Authorization: Bearer <accessToken>`
- **Response (200 OK)**:
  ```json
  {
    "message": "User profile retrieved successfully",
    "data": {
      "id": 1,
      "username": "gunjan_sharma",
      "email": "gunjan.sharma@bridgeit.com",
      "fullName": "Gunjan Sharma",
      "roles": ["ROLE_USER"],
      "enabled": true,
      "createdAt": "2026-08-28T00:50:00"
    }
  }
  ```
