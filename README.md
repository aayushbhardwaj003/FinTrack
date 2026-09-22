# FinTrack – Personal Finance & Expense Management System

FinTrack is an intermediate-level full-stack personal finance and expense management web application engineered with a focus on real-world software development practices, clean layered architecture, relational database integrity, secure stateless authentication, and server-side analytical aggregations.

Designed specifically for enterprise campus recruitment, SWE internships, and portfolio demonstrations, FinTrack avoids superficial CRUD patterns by implementing strict user data isolation, JPA database relationships, JWT authentication, and interactive financial data visualizations.

---

## Table of Contents
- [Overview](#overview)
- [Features](#features)
- [Tech Stack](#tech-stack)
- [Architecture](#architecture)
- [Database Schema](#database-schema)
- [API Endpoints](#api-endpoints)
- [Authentication](#authentication)
- [Screenshots](#screenshots)
- [Installation](#installation)
- [MySQL Configuration](#mysql-configuration)
- [Running the Backend](#running-the-backend)
- [Running the Frontend](#running-the-frontend)
- [Future Improvements](#future-improvements)
- [Author](#author)

---

## Overview

Managing personal finances effectively requires clear visibility into incoming and outgoing funds, categorized budget tracking, and real-time alerts when spending targets are at risk. FinTrack solves this by providing:
1. Secure, multi-tenant user authentication using JWT and BCrypt hashing.
2. Direct relational data modeling with MySQL, enforcing foreign keys and cascading rules.
3. Server-side database aggregations for fast, reliable reporting.
4. Dynamic budget utilization tracking with four-tier threshold indicators (`NORMAL`, `WARNING`, `CRITICAL`, `EXCEEDED`).
5. A responsive, user interface powered by Bootstrap 5 and Chart.js.

---

## Features

### 1. Authentication & Security
- **User Registration**: Form validation with email format verification, minimum 6-character password rules, and real-time password confirmation check.
- **BCrypt Hashing**: Passwords are never stored in plaintext; all credentials are encrypted using Spring Security's `BCryptPasswordEncoder`.
- **JWT Authentication**: Stateless token generation (HMAC SHA-256) with 24-hour expiration. Protected REST endpoints validate tokens on every request.
- **Strict User-Scoped Authorization**: All queries, updates, and deletions explicitly verify that the authenticated user ID matches the resource owner. Users cannot access, view, or modify records belonging to other users.

### 2. Dashboard & Server-Side Analytics
- **Financial Metric Cards**: Real-time totals for Total Income, Total Expenses, Net Balance, Current Month Expenses, and the Highest Spending Category.
- **Monthly Trend Chart**: Visual grouped bar chart comparing cash flow (Income vs Expenses) across recent months using Chart.js.
- **Category Doughnut Chart**: Interactive breakdown of current month expenses with percentages.
- **Recent Activity Table**: Instant overview of the 5 most recent transactions with colored indicators.
- **Budget Utilization Widget**: Real-time visual progress bars showing budget consumption and threshold alerts.

### 3. Transaction Management
- **Full CRUD**: Create, view details, edit, and delete transactions.
- **Flexible Filtering**: Filter by transaction type (`INCOME`, `EXPENSE`), category, and custom date range (From / To).
- **Search & Sort**: Full-text search on description and category; sort by date or amount in ascending or descending order.
- **Export to CSV**: Download filtered transaction histories directly into CSV files for accounting.
- **Category Validation**: Enforces type matching (e.g. users cannot assign an expense transaction to an income category).

### 4. Category Management
- **Default System Categories**: Pre-seeded global categories (Salary, Freelance, Investment, Food, Travel, Shopping, Bills, Education, Entertainment, Healthcare, etc.).
- **User-Defined Custom Categories**: Allows users to create custom categories scoped to their account.
- **Referential Integrity Protection**: Built-in prevention against deleting default categories or deleting custom categories linked to active transactions or budgets.

### 5. Monthly Budget Tracking & Thresholds
- **Monthly Budget Targets**: Define category limits per month and year.
- **Calculated Spending & Utilization**: Computes real-time spending and remaining balance against budget.
- **Algorithmic Threshold Indicators**:
  - **Normal** (`< 75%`): Green progress indicator.
  - **Warning** (`75% – 90%`): Amber indicator notifying elevated spending.
  - **Critical** (`90% – 100%`): Orange indicator showing near-capacity utilization.
  - **Exceeded** (`> 100%`): Red indicator alerting when spending exceeds the allocation.
- **Duplicate Prevention**: Rejects duplicate budget creation for the same category and month/year.

---

## Tech Stack

### Frontend
- **HTML5 & CSS3**: Modern responsive layout with custom financial design system and CSS tokens.
- **JavaScript (ES6+)**: Clean async/await fetch client with centralized error handling and JWT header injection.
- **Bootstrap 5.3**: Grid layout, responsive utility classes, and accessible modals.
- **Bootstrap Icons**: Intuitive iconography.
- **Chart.js**: Client-side rendering for monthly cash flow and category breakdown charts.

### Backend
- **Java 21 / 24**: Modern LTS Java foundation.
- **Spring Boot 3.3.5**: Core framework and autoconfiguration.
- **Spring Web**: Layered RESTful API endpoints.
- **Spring Data JPA & Hibernate 6**: Object-relational mapping, Criteria APIs, and custom JPQL aggregation queries.
- **Spring Security 6 & JJWT 0.12.6**: Stateless token authentication and role authorization.
- **Jakarta Bean Validation**: Authoritative request validation.
- **Maven**: Build management and dependency resolution.

### Database
- **MySQL 8.0**: Relational database with foreign key constraints, indexes, and unique constraints.
- **H2 In-Memory Database**: Isolated test database for zero-side-effect automated testing.

---

## Architecture

FinTrack adheres to a standard 4-tier layered architecture:

```
[ Web Browser / Client UI ]
           │
           │ HTTP / JSON (Bearer JWT)
           ▼
[ Controllers (@RestController) ] ── (DTO Validation & HTTP Status Codes)
           │
           ▼
[ Service Layer (@Service) ] ─────── (Business Logic, Authorization Checks, Threshold Logic)
           │
           ▼
[ Repositories (@Repository) ] ───── (Spring Data JPA, JPQL Aggregations, Criteria API)
           │
           ▼
[ Database (MySQL 8.0) ] ─────────── (Tables, Foreign Keys, Indexes, Constraints)
```

### Package Organization

```
com.fintrack
├── config/              # Security filter chain, CORS configuration, DataInitializer
├── controller/          # REST API endpoints (Auth, Transactions, Budgets, Categories, Dashboard)
├── dto/
│   ├── request/         # Request payloads with Jakarta Validation annotations
│   └── response/        # Response DTOs ensuring zero entity/password leakage
├── entity/              # JPA entity definitions (User, Category, Transaction, Budget)
├── exception/           # Custom runtime exceptions & @RestControllerAdvice handler
├── repository/         # Spring Data JPA repositories with custom aggregation queries
├── security/           # JWT token provider, authentication filter, and UserDetailsService
└── service/            # Core business logic, ownership checks, and calculations
```

---

## Database Schema

The database schema is defined in [`database/schema.sql`](file:///c:/Users/User/Documents/FinTrack/database/schema.sql).

```
 ┌───────────────────────┐             ┌─────────────────────────┐
 │         users         │             │       categories        │
 ├───────────────────────┤             ├─────────────────────────┤
 │ id (PK)               │◄──────┐     │ id (PK)                 │
 │ name                  │       │     │ name                    │
 │ email (UQ)            │       │     │ type (INCOME/EXPENSE)   │
 │ password (BCrypt)     │       │     │ user_id (FK -> users)   │
 │ created_at            │       │     │ created_at              │
 └───────────────────────┘       │     └─────────────────────────┘
             ▲                   │                  ▲
             │                   │                  │
 ┌───────────┴───────────┐       │     ┌────────────┴────────────┐
 │     transactions      │       │     │         budgets         │
 ├───────────────────────┤       │     ├─────────────────────────┤
 │ id (PK)               │       │     │ id (PK)                 │
 │ user_id (FK -> users) │       └─────┼─user_id (FK -> users)   │
 │ category_id (FK)──────┼─────────────┼─category_id (FK)        │
 │ amount                │             │ amount                  │
 │ type (INCOME/EXPENSE) │             │ month (1-12)            │
 │ description           │             │ year                    │
 │ transaction_date      │             │ created_at              │
 │ created_at            │             │ UNIQUE(user,cat,mo,yr)  │
 └───────────────────────┘             └─────────────────────────┘
```

### Tables
1. `users`: Stores user credentials with unique email index and BCrypt password hash.
2. `categories`: Stores income/expense categories. `user_id IS NULL` denotes global defaults; `user_id = {id}` denotes custom categories.
3. `transactions`: Relational income and expense records with foreign keys to `users` and `categories`.
4. `budgets`: Monthly budget targets with unique composite index `(user_id, category_id, month, year)`.

---

## API Endpoints

### Authentication (`/api/auth`)
| Method | Endpoint | Description | Auth Required |
|---|---|---|---|
| `POST` | `/api/auth/register` | Register a new user account | No |
| `POST` | `/api/auth/login` | Authenticate and obtain JWT | No |
| `GET` | `/api/auth/me` | Fetch authenticated user profile | Yes |

### Transactions (`/api/transactions`)
| Method | Endpoint | Description | Auth Required |
|---|---|---|---|
| `GET` | `/api/transactions` | Search & filter user transactions | Yes |
| `GET` | `/api/transactions/{id}` | Get single transaction details | Yes |
| `POST` | `/api/transactions` | Create a new transaction | Yes |
| `PUT` | `/api/transactions/{id}` | Update existing transaction | Yes |
| `DELETE` | `/api/transactions/{id}` | Delete transaction | Yes |

### Categories (`/api/categories`)
| Method | Endpoint | Description | Auth Required |
|---|---|---|---|
| `GET` | `/api/categories` | List available categories (filter by `type`) | Yes |
| `POST` | `/api/categories` | Create custom user category | Yes |
| `DELETE` | `/api/categories/{id}` | Delete custom category (with safety checks)| Yes |

### Budgets (`/api/budgets`)
| Method | Endpoint | Description | Auth Required |
|---|---|---|---|
| `GET` | `/api/budgets` | Get budgets with calculated spending & status | Yes |
| `POST` | `/api/budgets` | Create monthly budget target | Yes |
| `PUT` | `/api/budgets/{id}` | Update budget target limit | Yes |
| `DELETE` | `/api/budgets/{id}` | Delete budget | Yes |

### Dashboard Analytics (`/api/dashboard`)
| Method | Endpoint | Description | Auth Required |
|---|---|---|---|
| `GET` | `/api/dashboard/summary` | Aggregated totals, balance, top category | Yes |
| `GET` | `/api/dashboard/monthly` | Past 6–24 months cash flow analytics | Yes |
| `GET` | `/api/dashboard/categories` | Current month category expense breakdown | Yes |

---

## Authentication

FinTrack uses stateless JWT (JSON Web Token) authentication:
1. Client sends email & password to `POST /api/auth/login`.
2. Spring Security's `AuthenticationManager` verifies credentials against the database.
3. On success, a signed JWT token is issued containing subject (`email`) and claims (`userId`, `name`).
4. Client stores token in browser `localStorage` and includes header `Authorization: Bearer <token>` on all requests.
5. `JwtAuthenticationFilter` intercepts each request, validates the cryptographic signature, and loads the `UserPrincipal` into Spring's `SecurityContextHolder`.

---

## Screenshots

The UI is served directly from the Spring Boot web application:
- **Landing Page**: `http://localhost:8080/index.html`
- **Sign In**: `http://localhost:8080/login.html` (includes one-click "Try Demo Account" button)
- **Registration**: `http://localhost:8080/register.html`
- **Analytics Dashboard**: `http://localhost:8080/dashboard.html`
- **Transaction Manager**: `http://localhost:8080/transactions.html`
- **Budget Tracking**: `http://localhost:8080/budgets.html`
- **Category Manager**: `http://localhost:8080/categories.html`

---

## Installation

### Prerequisites
- **JDK 17, 21, or 24** installed and configured.
- **Apache Maven 3.8+** (or use the provided `mvnw` wrapper).
- **MySQL 8.0+** running on `localhost:3306`.

### Clone & Setup
```bash
git clone https://github.com/your-username/FinTrack.git
cd FinTrack
```

---

## MySQL Configuration

1. Log into your MySQL console:
```bash
mysql -u root -p
```

2. Create database and load the schema:
```sql
CREATE DATABASE IF NOT EXISTS fintrack_db;
USE fintrack_db;
SOURCE database/schema.sql;
SOURCE database/seed.sql;
```

3. Configure your database credentials via environment variables (or in `src/main/resources/application.properties`):
```bash
# Windows PowerShell
$env:DB_URL="jdbc:mysql://localhost:3306/fintrack_db?useSSL=false&serverTimezone=UTC"
$env:DB_USERNAME="root"
$env:DB_PASSWORD="your_mysql_password"

# Linux / macOS Bash
export DB_URL="jdbc:mysql://localhost:3306/fintrack_db?useSSL=false&serverTimezone=UTC"
export DB_USERNAME="root"
export DB_PASSWORD="your_mysql_password"
```

---

## Running the Backend

Start the Spring Boot backend using Maven:

```bash
# Using Maven Wrapper (Windows)
.\mvnw.cmd spring-boot:run

# Using Maven Wrapper (Linux / macOS)
./mvnw spring-boot:run

# Or with system Maven
mvn spring-boot:run
```

The server will start on port `8080`.
Upon startup, the `DataInitializer` automatically ensures default categories are seeded and creates the demo user account:
- **Demo Email**: `demo@fintrack.com`
- **Demo Password**: `Demo@1234`

To run the automated test suite:
```bash
mvn test
```

---

## Running the Frontend

The frontend files are integrated directly into the Spring Boot application under `src/main/resources/static/`. Once the backend is running, open any browser and navigate to:

```
http://localhost:8080
```

- Click **"Try Demo Account"** or sign in with `demo@fintrack.com` / `Demo@1234` to explore live charts, transaction records, and budget indicators immediately.
- Or click **"Create Account"** to test a fresh user flow from scratch.

---

## Future Improvements
- Multi-currency support with dynamic FX conversion rates.
- Scheduled recurring transactions (subscriptions, rent, salary).
- Email alert notifications when a budget reaches `CRITICAL` or `EXCEEDED` status.
- Receipt attachment uploads with OCR parsing.
- Two-Factor Authentication (2FA) via TOTP.

---

## Author

**FinTrack Engineering Team**
Developed as a showcase of full-stack engineering practices, clean architecture, and secure enterprise software design.
