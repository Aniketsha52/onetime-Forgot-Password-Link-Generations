# 🔐 Spring Boot — One-Time Password Reset with JWT

A production-ready Spring Boot REST API implementing secure one-time password reset token generation, email delivery, and JWT-based authentication with access/refresh token support.

---

## 📋 Table of Contents

- [Features](#features)
- [Tech Stack](#tech-stack)
- [Getting Started](#getting-started)
- [Configuration](#configuration)
- [API Reference](#api-reference)
- [Password Reset Flow](#password-reset-flow)
- [JWT Authentication Flow](#jwt-authentication-flow)
- [Security Design](#security-design)
- [Running Tests](#running-tests)
- [Contributing](#contributing)

---

## ✨ Features

- 🔑 JWT authentication with short-lived **access tokens** (15 min) and long-lived **refresh tokens** (7 days)
- 📧 One-time password reset link delivered via email
- ⏱️ Reset tokens expire after **15 minutes**
- 🚫 Tokens are marked `used = true` after a single use — replaying the link does nothing
- 🔄 All active sessions invalidated after a password reset (forces re-login)
- 🛡️ BCrypt password hashing
- 🧱 Stateless session management (no server-side sessions)
- 🌐 Thymeleaf-rendered reset password page served directly from Spring Boot

---

## 🛠️ Tech Stack

| Layer | Technology |
|---|---|
| Framework | Spring Boot 3.x |
| Security | Spring Security 6 + JJWT 0.12.5 |
| Persistence | Spring Data JPA + Hibernate |
| Database | MariaDB (MySQL compatible) |
| Email | Spring Boot Mail (SMTP) |
| Templating | Thymeleaf |
| Build | Gradle |

---

## 🚀 Getting Started

### Prerequisites

- Java 17+
- Maven 3.8+
- MariaDB or MySQL running locally
- An SMTP account (Gmail, Mailtrap, etc.) (Future Update)

### 1. Clone the repository

```bash
git clone [https://github.com/Aniketsha52/onetime-Forgot-Password-Link-Generations.git]
cd onetime-Forgot-Password-Link-Generations
```

### 2. Create the database

```sql
CREATE DATABASE resetdb;
```

See the [Configuration](#configuration) section below.

### 4. Run the application

```bash
gradle bootrun
```

The API will be available at `http://localhost:8080`.

---

## 📡 API Reference

### Auth endpoints (public — no token required)

| Method | Endpoint | Description |
|---|---|---|
| `POST` | `/api/auth/register` | Register a new user |
| `POST` | `/api/auth/login` | Login and receive tokens |
| `POST` | `/api/auth/refresh` | Get a new access token |
| `POST` | `/api/auth/forgot-password` | Send reset link to email |
| `POST` | `/api/auth/reset-password` | Submit new password with token |
| `GET` | `/reset-password?token=` | Renders the reset password page |

### Protected endpoints (Bearer token required)

| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/api/auth/hello` | Example protected route |

---

### Request / Response examples

#### Register
```http
POST /api/auth/register
Content-Type: application/json

{
  "email": "user@example.com",
  "password": "securepassword"
}
```
```
200 OK
User registered successfully
```

#### Login
```http
POST /api/auth/login
Content-Type: application/json

{
  "email": "user@example.com",
  "password": "securepassword"
}
```
```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiJ9...",
  "refreshToken": "a3f1b2c4-d5e6-...",
  "tokenType": "Bearer"
}
```

#### Forgot password
```http
POST /api/auth/forgot-password
Content-Type: application/json

{
  "email": "user@example.com"
}
```
```
200 OK
If that email exists, a reset link has been sent.
```
> Always returns `200` regardless of whether the email exists — prevents user enumeration.

#### Reset password
```http
POST /api/auth/reset-password
Content-Type: application/json

{
  "token": "4d1f75ec-e09b-45c4-8c00-921af75744b9",
  "newPassword": "mynewpassword123"
}
```
```
200 OK
Password updated successfully.
```

#### Refresh access token
```http
POST /api/auth/refresh
Content-Type: application/json

{
  "refreshToken": "a3f1b2c4-d5e6-..."
}
```
```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiJ9...",
  "tokenType": "Bearer"
}
```

---

## 🔄 Password Reset Flow

```
1. User submits email → POST /api/auth/forgot-password
2. Server deletes any existing reset token for that user
3. Server generates a UUID token, saves it with 15-min expiry and used=false
4. Server sends email: https://yourapp.com/reset-password?token=<uuid>
5. User clicks link → GET /reset-password?token=<uuid>
6. Spring Boot renders reset-password.html with token injected server-side
7. User enters new password → page calls POST /api/auth/reset-password
8. Server validates: token exists + not expired + not used
9. Server BCrypt-hashes and saves the new password
10. Server marks token used=true (one-time enforcement)
11. Server deletes all refresh tokens for the user (forces re-login)
```

---

## 🔐 JWT Authentication Flow

```
Login
  → validates credentials
  → issues access token (15 min) + refresh token (7 days)

Protected request
  → client sends: Authorization: Bearer <accessToken>
  → JwtAuthenticationFilter validates token
  → sets SecurityContext principal
  → request reaches controller

Token refresh
  → client sends refresh token when access token expires
  → POST /api/auth/refresh
  → server issues new access token
```

---

## 🛡️ Security Design

| Concern | Approach |
|---|---|
| Password storage | BCrypt via `BCryptPasswordEncoder` |
| Token secrecy | UUID (122 bits of entropy), single-use |
| Token expiry | 15-minute hard expiry on reset tokens |
| Session invalidation | All refresh tokens deleted on password reset |
| User enumeration | Forgot-password always returns 200 |
| JWT signing | HMAC-SHA256 with a 256-bit secret |
| Stateless sessions | `SessionCreationPolicy.STATELESS` |
| CSRF | Disabled (stateless JWT API — no cookies) |
| Duplicate tokens | `deleteByUser` + `flush()` before new token insert |

---
