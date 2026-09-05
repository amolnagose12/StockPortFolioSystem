# Stock Portfolio Alert System - Architectural Changes & Implementation

## Overview
This document records all structural, architectural, and design updates implemented for:
- **US1: User Registration**
- **US2: User Login & Authentication**
- **US3: Homepage & Live NSE Top 50 Ticker**
- **US4: Master Stock Database & Ticker Lookup**
in accordance with `Real Time Portfolio Alerts.pdf`.

---

## 1. Summary of Major Changes

### 1.1 Separation of Packages
- **`com.stockportfolio.service` & `com.stockportfolio.service.impl`**:
  - Service contracts defined as clean interfaces (`IAuthService.java`, `IStockService.java`).
  - Implementation classes organized inside `com.stockportfolio.service.impl` (`AuthServiceImpl.java`, `IStockServiceImpl.java`, `StockPriceSimulationService.java`, `CustomUserDetailsService.java`).
- **`com.stockportfolio.enums`**:
  - Contains [`Role.java`](src/main/java/com/stockportfolio/enums/Role.java) representing user security roles (`ROLE_USER`, `ROLE_ADMIN`).
- **`com.stockportfolio.util`**:
  - Contains [`JwtTokenProvider.java`](src/main/java/com/stockportfolio/util/JwtTokenProvider.java) for JWT generation, parsing, validation, and claim extraction.
- **`com.stockportfolio.validation`**:
  - Contains [`UserValidator.java`](src/main/java/com/stockportfolio/validation/UserValidator.java) for business-level validation (DB uniqueness of username and email).
  - Contains [`UserRegistrationValidator.java`](src/main/java/com/stockportfolio/validation/UserRegistrationValidator.java) using functional Java 8 `Predicate` compositions for strict email (RFC 5322) and password complexity rules (length >= 8, uppercase, lowercase, numbers, special characters `[@, #, $, %, ^, *, -, _]`).
- **`com.stockportfolio.mapper`**:
  - Contains [`UserMapper.java`](src/main/java/com/stockportfolio/mapper/UserMapper.java) dedicated to converting entities (`User`) to DTOs (`UserResponseDTO`, `AuthResponseDTO`).
  - Contains [`StockMapper.java`](src/main/java/com/stockportfolio/mapper/StockMapper.java) converting `Stock` entities to `StockResponseDTO` and computing live price change (`currentPrice - previousClose`) and percentage change.
- **`com.stockportfolio.dto`**:
  - Strict naming convention where all DTO classes have the `DTO` suffix:
    - Requests: `RegisterRequestDTO`, `LoginRequestDTO`, `RefreshTokenRequestDTO`, `StockCreateRequestDTO`.
    - Responses: `ResponseDTO`, `UserResponseDTO`, `AuthResponseDTO`, `StockResponseDTO`, `HomeSummaryResponseDTO`.

---

### 1.2 Response Structure (`ResponseDTO`)
- Standard format containing exactly two core fields:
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
  - Automatically seeds complete **NSE Top 50 (NIFTY 50)** stocks (`RELIANCE`, `TCS`, `HDFCBANK`, `INFY`, `ICICIBANK`, `HINDUNILVR`, `ITC`, `SBIN`, `BHARTIARTL`, `KOTAKBANK`, `LT`, etc.).

---

### 1.5 Sensitive Credentials Isolation (`.env`)
- Added `dotenv-java` dependency to [`pom.xml`](pom.xml) and hooked into [`StockPortfolioApplication.java`](src/main/java/com/stockportfolio/StockPortfolioApplication.java).
- Created [`.env`](.env) in project root for local development secrets (DB credentials, JWT secret, RabbitMQ, Mail SMTP).
- Created [`.env.example`](.env.example) template.
- Added `.env` to [`.gitignore`](.gitignore) to prevent accidental leaks.

---

### 1.6 US3 & US4: Homepage, Live NSE Ticker & Stock Master DB
- **Live Scrolling Ticker (US3)**:
  - Accessible to both unauthenticated and authenticated users (`permitAll`).
  - Endpoint `GET /api/v1/stocks/top50` returns the full 50 NSE stocks with live prices, high, low, volume, and percentage change.
  - Endpoint `GET /api/v1/stocks/ticker` returns live stream items.
- **Real-Time Market Simulation & WebSocket Broadcasting**:
  - [`StockPriceSimulationService.java`](src/main/java/com/stockportfolio/service/impl/StockPriceSimulationService.java) runs at scheduled 5-second intervals, simulating NSE market ticks (-1.5% to +1.5%), recalculating daily high/lows and volumes.
  - Pushes live updates over STOMP WebSocket topic `/topic/ticker` and `/topic/stocks`.
- **Homepage Summary Endpoint (`GET /api/v1/home`)**:
  - Returns complete homepage context: NIFTY 50 index benchmark, market status (OPEN/CLOSED), top 5 gainers, top 5 losers, live ticker list, and dynamic navigation menu items.
- **Stock Lookup & Autocomplete (US4)**:
  - `GET /api/v1/stocks/{symbol}`: Returns stock details by ticker symbol.
  - `GET /api/v1/stocks/search?query=...`: Autocomplete search by symbol or company name.

---

### 1.7 Multiline Code Comments Added
- Added thorough multiline comments (`/* ... */` and Javadoc `/** ... */`) across all classes explaining:
  - Calculation formulas for stock price variance, percentage shifts, and index benchmark weights.
  - Step-by-step registration and login validation pipelines.
  - Spring Security filter chain execution and JWT parsing.
  - WebSocket destination broker configuration and topics.
  - Exception resolution flows in GlobalExceptionHandler.

---

### 1.8 Spring Security StrictHttpFirewall & Endpoint Permissions Update
- **HttpFirewall Customization**:
  - Configured `StrictHttpFirewall` bean in [`SecurityConfig.java`](src/main/java/com/stockportfolio/config/SecurityConfig.java) with `setAllowUrlEncodedDoubleSlash(true)`, `setAllowUrlEncodedSlash(true)`, `setAllowSemicolon(true)`, and registered via `WebSecurityCustomizer`.
  - Prevents `403 Forbidden` (`RequestRejectedException`) on requests with multiple consecutive slashes (e.g. `http://localhost:8080//api/v1/stocks/search`).
- **Whitelisted Stock Endpoints**:
  - Whitelisted `/api/v1/stocks/**` and `/api/v1/stocks` in `permitAll()` list in `SecurityConfig.java`.
  - Made search `query` parameter in [`StockController.java`](src/main/java/com/stockportfolio/controller/StockController.java) optional (`defaultValue = ""`).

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

---

### 2.5 Get Homepage Summary & Navigation (US3)
- **URL**: `GET /api/v1/home`
- **Response (200 OK)**:
  ```json
  {
    "message": "Homepage summary fetched successfully",
    "data": {
      "exchange": "NSE (National Stock Exchange of India)",
      "marketStatus": "OPEN",
      "nifty50Index": 24642.80,
      "indexChange": 142.30,
      "indexChangePercent": 0.58,
      "totalStocksTracked": 50,
      "liveTicker": [
        {
          "id": 1,
          "symbol": "RELIANCE",
          "companyName": "Reliance Industries Ltd.",
          "exchange": "NSE",
          "sector": "Energy",
          "currentPrice": 2975.50,
          "previousClose": 2950.00,
          "dayHigh": 2990.00,
          "dayLow": 2940.00,
          "volume": 5400000,
          "priceChange": 25.50,
          "priceChangePercent": 0.86
        }
      ],
      "topGainers": [...],
      "topLosers": [...],
      "navigationMenu": [
        {"label": "Home", "path": "/"},
        {"label": "Live Ticker", "path": "/ticker"},
        {"label": "Register", "path": "/register"},
        {"label": "Login", "path": "/login"}
      ]
    }
  }
  ```

---

### 2.6 Get NSE Top 50 Live Ticker (US3)
- **URL**: `GET /api/v1/stocks/top50` (or `GET /api/v1/stocks/ticker`)
- **Response (200 OK)**:
  ```json
  {
    "message": "NSE Top 50 stocks fetched successfully",
    "data": [
      {
        "id": 1,
        "symbol": "RELIANCE",
        "companyName": "Reliance Industries Ltd.",
        "exchange": "NSE",
        "sector": "Energy",
        "currentPrice": 2975.50,
        "previousClose": 2950.00,
        "priceChange": 25.50,
        "priceChangePercent": 0.86
      }
    ]
  }
  ```

---

### 2.7 Search Stocks by Symbol or Name (US4)
- **URL**: `GET /api/v1/stocks/search?query=tata`
- **Response (200 OK)**:
  ```json
  {
    "message": "Stock search results fetched successfully",
    "data": [
      {
        "id": 2,
        "symbol": "TCS",
        "companyName": "Tata Consultancy Services Ltd.",
        "currentPrice": 3865.00
      },
      {
        "id": 15,
        "symbol": "TATAMOTORS",
        "companyName": "Tata Motors Ltd.",
        "currentPrice": 980.50
      },
      {
        "id": 27,
        "symbol": "TATASTEEL",
        "companyName": "Tata Steel Ltd.",
        "currentPrice": 174.50
      },
      {
        "id": 45,
        "symbol": "TATACONSUM",
        "companyName": "Tata Consumer Products Ltd.",
        "currentPrice": 1125.00
      }
    ]
  }
  ```
