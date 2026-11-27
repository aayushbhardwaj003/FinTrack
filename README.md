# FinTrack – Personal Finance & Expense Management System

[![Build Status](https://img.shields.io/badge/Build-Passing-brightgreen.svg)]()
[![Java](https://img.shields.io/badge/Java-21%20%7C%2024-orange.svg)]()
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.3.5-brightgreen.svg)]()
[![MySQL](https://img.shields.io/badge/MySQL-8.0-blue.svg)]()
[![License](https://img.shields.io/badge/License-MIT-blue.svg)]()

FinTrack is an enterprise-grade, intermediate-level full-stack personal finance and expense management web application engineered with a clean 4-tier layered architecture, relational database integrity, secure stateless JWT authentication, and interactive financial analytics.

Designed to demonstrate real-world full-stack software development practices, FinTrack avoids superficial CRUD patterns by implementing strict user data isolation, JPA database relationships with cascading rules, multi-period temporal aggregations, proportional monthly budget distribution, and dynamic threshold alerting.

---

## Table of Contents
- [Project Overview](#project-overview)
- [Implemented Features](#implemented-features)
- [Technology Stack](#technology-stack)
- [Architecture & Project Structure](#architecture--project-structure)
- [Prerequisites](#prerequisites)
- [Database Configuration](#database-configuration)
- [Environment Variables & Security Configuration](#environment-variables--security-configuration)
- [Installation & Setup](#installation--setup)
- [Build & Run Commands](#build--run-commands)
- [REST API Documentation](#rest-api-documentation)
- [Pre-Seeded Historical Demo Dataset](#pre-seeded-historical-demo-dataset)
- [Security Implementation](#security-implementation)
- [Author](#author)

---

## Project Overview

Managing personal finances effectively requires clear visibility into incoming and outgoing cash flows, structured budget tracking, and real-time alerts when spending targets are at risk. FinTrack solves this by providing:

1. **Multi-Tenant User Isolation**: Strict ownership enforcement across all REST endpoints—users cannot query, modify, or delete records belonging to other accounts.
2. **Relational Data Integrity**: Backed by MySQL 8.0 with InnoDB foreign key constraints, composite unique indexes, and cascading policies.
3. **Server-Side Financial Aggregations**: Optimized database queries compute period-specific income, expenses, net balance, and category distributions directly inside the database rather than shipping unbounded records to clients.
4. **Dynamic Budget Threshold Intelligence**: Four-tier utilization alerting (`NORMAL`, `WARNING`, `CRITICAL`, `EXCEEDED`) with proportional scaling algorithms for total monthly budget adjustments.
5. **Responsive Financial UI**: A modern, mobile-friendly interface built with Bootstrap 5.3 and dynamic data visualizations powered by Chart.js.

---

## Implemented Features

### 1. Authentication & Security
- **User Registration**: Client- and server-side validation enforcing unique emails, password length rules (min 6 characters), and confirmation matching.
- **BCrypt Password Encryption**: Passwords are cryptographically salted and hashed using Spring Security's `BCryptPasswordEncoder`. Plaintext passwords are never stored.
- **Stateless JWT Authentication**: Issues signed HMAC-SHA256 tokens with 24-hour expiration upon successful login. Tokens are securely stored in browser storage and validated on every API request.
- **Session Continuity**: Includes a pre-configured demo account (`demo@fintrack.com` / `Demo@1234`) with one-click trial login for instant demonstration.

### 2. Financial Overview & Analytics Dashboard
- **Key Financial Metrics**: Live cards showing Total Income, Total Expenses, Net Balance, and Highest Spending Category.
- **Dynamic Period Filtering**: Period selector supporting `This Month`, `Last Month`, `Last 3 Months`, `Last 6 Months`, and `All Time`, dynamically recalculating all summary metrics and category distributions.
- **Monthly Cash Flow Trend Chart**: Interactive grouped bar chart comparing cash flow (Income vs Expenses) across recent months via Chart.js.
- **Category Expense Breakdown**: Dynamic doughnut chart illustrating the percentage distribution of expenses across categories for the active period.
- **Budget Utilization Widget**: Real-time progress bars highlighting budget status and active threshold badges.
- **Recent Activity Feed**: Displays the 5 most recent transactions with colored indicators and quick navigation.

### 3. Transaction Management
- **Full CRUD Operations**: Create, view, edit, and delete income and expense records.
- **Server-Side Pagination & Sorting**: Paginated data retrieval (`page`, `size`) with multi-column sorting (by date, amount) in ascending or descending order.
- **Advanced Filtering & Full-Text Search**: Filter by transaction type (`INCOME`, `EXPENSE`), category, and date range (`startDate`, `endDate`), along with real-time text search across descriptions.
- **CSV Data Export**: One-click download of all filtered transaction histories into standard CSV format for accounting and analysis.
- **Category Type Enforcement**: Server validation prevents categorizing expenses under income categories or vice versa.

### 4. Category Management
- **Pre-Seeded System Defaults**: Global default categories (Salary, Freelance, Investment, Food, Travel, Shopping, Bills, Education, Entertainment, Healthcare, etc.).
- **Custom User Categories**: Allows users to create personalized income and expense categories scoped exclusively to their account.
- **Referential Integrity Guards**: Prevents modification or deletion of global system categories, and prevents deletion of custom categories linked to active transactions or budgets.

### 5. Monthly Budget Tracking & Proportional Distribution
- **Monthly Category Budgets**: Configure budget targets per category for specific months and years.
- **Real-Time Spent & Remaining Tracking**: Dynamically correlates category expenses against budget thresholds with instant remaining balance updates.
- **Four-Tier Utilization Thresholds**:
  - `NORMAL` (`< 75%`): Green progress indicator.
  - `WARNING` (`75% – 90%`): Amber indicator notifying elevated spending.
  - `CRITICAL` (`90% – 100%`): Orange indicator warning near-capacity consumption.
  - `EXCEEDED` (`> 100%`): Red indicator alerting budget overruns.
- **Edit Total Monthly Budget**: Header card feature allowing users to update the total budget for a month with one click:
  - **Proportional Distribution Algorithm**: Automatically calculates scaling factors ($F = \frac{\text{Target}}{\text{Current}}$) to adjust all category budgets proportionally while absorbing sub-cent rounding differences.
  - **Granular Adjustments**: Editable interactive category table with real-time difference tracking against target totals.
  - **Atomic Batch Backend Updates**: Atomic `PUT /api/budgets/batch` execution ensuring transactional consistency without partial updates.
- **Direct Expense Logging**: Log expenses directly from category budget cards with pre-filled category and clamped date ranges.

---

## Technology Stack

### Frontend
- **HTML5 & CSS3**: Semantic markups, custom CSS design system, and responsive layout.
- **JavaScript (ES6+)**: Modular async/await Fetch API client with automatic JWT header injection and global error handling.
- **Bootstrap 5.3 & Bootstrap Icons**: Responsive grid, modals, dropdowns, and modern UI components.
- **Chart.js 4.4**: Client-side canvas rendering for grouped bar and doughnut financial charts.

### Backend
- **Java 21 / 24**: Modern Java LTS platform.
- **Spring Boot 3.3.5**: Enterprise application framework and configuration.
- **Spring Web (MVC)**: RESTful controllers, content negotiation, and DTO mapping.
- **Spring Data JPA & Hibernate 6**: Object-Relational Mapping (ORM), Criteria API, and JPQL aggregations.
- **Spring Security 6**: Stateless security filter chain and authorization rules.
- **JJWT (io.jsonwebtoken:jjwt:0.12.6)**: Cryptographic JSON Web Token signing and parsing.
- **Jakarta Bean Validation**: Strict request body validation (`@NotNull`, `@NotBlank`, `@Size`, `@DecimalMin`).
- **Apache Maven 3.8+**: Build lifecycle and dependency management.

### Database
- **MySQL 8.0**: Relational database engine (InnoDB) with foreign keys, composite unique constraints, and indices.
- **H2 Database Engine**: In-memory database utilized for automated unit and integration tests.

---

## Architecture & Project Structure

FinTrack follows a standard 4-tier enterprise layered architecture:

```
[ Web Browser / Client UI ]
           │
           │ HTTP / REST (Bearer JWT Authorization)
           ▼
[ Controllers (@RestController) ] ── (DTO Validation & HTTP Status Codes)
           │
           ▼
[ Service Layer (@Service) ] ─────── (Business Logic, Multi-Tenant Checks, Threshold Rules)
           │
           ▼
[ Repositories (@Repository) ] ───── (Spring Data JPA, JPQL Aggregations, Criteria API)
           │
           ▼
[ Database (MySQL 8.0) ] ─────────── (Tables, Constraints, Indexes, Foreign Keys)
```

### Directory Tree

```
FinTrack/
├── database/
│   ├── schema.sql                 # MySQL DDL (tables, constraints, indices)
│   └── seed.sql                   # Initial seed data (default categories, demo records)
├── src/
│   ├── main/
│   │   ├── java/com/fintrack/
│   │   │   ├── config/            # SecurityConfig, CorsConfig, DataInitializer
│   │   │   ├── controller/        # Auth, Transaction, Category, Budget, Dashboard REST APIs
│   │   │   ├── dto/
│   │   │   │   ├── request/       # Request DTOs with Jakarta Validation
│   │   │   │   └── response/      # Response envelopes ensuring zero password leakage
│   │   │   ├── entity/            # JPA Entities (User, Category, Transaction, Budget)
│   │   │   ├── exception/         # Custom exceptions & @RestControllerAdvice handler
│   │   │   ├── repository/        # Spring Data JPA repositories with JPQL aggregations
│   │   │   ├── security/          # JwtTokenProvider, JwtAuthFilter, UserPrincipal
│   │   │   └── service/           # Core business logic and ownership validation
│   │   └── resources/
│   │       ├── application.properties  # App configuration & environment fallbacks
│   │       └── static/            # Static HTML5, CSS, JS frontend assets
│   │           ├── index.html     # Landing page with architecture breakdown
│   │           ├── login.html     # Sign-in page with demo account button
│   │           ├── register.html  # User registration page
│   │           ├── dashboard.html # Financial overview and interactive charts
│   │           ├── transactions.html # Transaction management & CSV export
│   │           ├── budgets.html   # Monthly budget cards & proportional distribution
│   │           ├── categories.html# Category management (default & custom)
│   │           ├── css/styles.css # Custom theme styling
│   │           └── js/            # API client, auth guards, dashboard, transactions, budgets
│   └── test/
│       ├── java/com/fintrack/     # Automated JUnit 5 & Mockito test suites
│       └── resources/             # H2 in-memory test configuration
├── .env.example                   # Environment variable template
├── .gitignore                     # Git ignore rules for Java, Maven, IDEs, and secrets
├── pom.xml                        # Maven project descriptor
└── README.md                      # Project documentation
```

---

## Prerequisites

- **Java Development Kit (JDK)**: Version 17, 21, or 24 installed (`JAVA_HOME` configured).
- **Apache Maven**: Version 3.8+ (or use the included `mvnw` / `mvnw.cmd` wrapper).
- **MySQL Server**: Version 8.0+ running on `localhost:3306`.
- **Git**: Installed for version control.

---

## Database Configuration

1. Log into MySQL:
   ```bash
   mysql -u root -p
   ```

2. Create the database and execute the schema and seed scripts:
   ```sql
   CREATE DATABASE IF NOT EXISTS fintrack_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
   USE fintrack_db;

   -- Execute schema DDL
   SOURCE database/schema.sql;

   -- Load initial demo data & default categories
   SOURCE database/seed.sql;
   ```

---

## Environment Variables & Security Configuration

FinTrack supports clean environment-variable configuration for all database connections, ports, and secret keys.

A `.env.example` file is included in the project root:

```properties
# Server Port (Default: 8080)
PORT=8080

# Database Configuration (MySQL 8.0+)
DB_URL=jdbc:mysql://localhost:3306/fintrack_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true&createDatabaseIfNotExist=true
DB_USERNAME=root
DB_PASSWORD=your_mysql_password_here

# JWT Security Configuration (256-bit Base64-encoded secret key)
JWT_SECRET=404E635266556A586E3272357538782F413F4428472B4B6250645367566B5970
```

### Setting Environment Variables

#### Windows PowerShell:
```powershell
$env:DB_USERNAME="root"
$env:DB_PASSWORD="your_mysql_password_here"
$env:PORT="8080"
```

#### Linux / macOS Bash:
```bash
export DB_USERNAME="root"
export DB_PASSWORD="your_mysql_password_here"
export PORT="8080"
```

> **Local Developer Note:** Alternatively, you can create a local `application-local.properties` file in the project root containing your personal credentials (e.g., `spring.datasource.password=your_password`). This file is pre-configured in `.gitignore` and will never be tracked by Git.

---

## Installation & Setup

1. **Clone the repository:**
   ```bash
   git clone https://github.com/aayushbhardwaj003/FinTrack.git
   cd FinTrack
   ```

2. **Configure your database credentials** using environment variables or `application-local.properties` as described above.

3. **Verify the build and run tests:**
   ```bash
   mvn clean test
   ```

---

## Build & Run Commands

### Start the Application

#### Using Maven Wrapper (Windows):
```powershell
.\mvnw.cmd spring-boot:run
```

#### Using Maven Wrapper (Linux / macOS):
```bash
./mvnw spring-boot:run
```

#### Using System Maven:
```powershell
mvn spring-boot:run
```

### Accessing the Web Application

Once the server outputs `Started FinTrackApplication in ... seconds`:
- **Landing Page**: [http://localhost:8080](http://localhost:8080)
- **Login Page**: [http://localhost:8080/login.html](http://localhost:8080/login.html)
- **Dashboard**: [http://localhost:8080/dashboard.html](http://localhost:8080/dashboard.html)
- **Budgets**: [http://localhost:8080/budgets.html](http://localhost:8080/budgets.html)

**Pre-configured Demo Credentials:**
- **Email**: `demo@fintrack.com`
- **Password**: `Demo@1234`

### Running Tests
```powershell
mvn test
```

---

## REST API Documentation

All protected endpoints require an `Authorization: Bearer <token>` header obtained from `/api/auth/login`.

### 1. Authentication Endpoints (`/api/auth`)
| Method | Endpoint | Description | Auth Required |
|---|---|---|:---:|
| `POST` | `/api/auth/register` | Register new user account | No |
| `POST` | `/api/auth/login` | Authenticate user and receive JWT | No |
| `GET` | `/api/auth/me` | Retrieve profile of authenticated user | Yes |

### 2. Transaction Endpoints (`/api/transactions`)
| Method | Endpoint | Description | Auth Required |
|---|---|---|:---:|
| `GET` | `/api/transactions` | Paginated search & filter transactions (`page`, `size`, `sortBy`, `sortDir`, `type`, `categoryId`, `startDate`, `endDate`, `search`) | Yes |
| `GET` | `/api/transactions/all` | Retrieve all filtered transactions for CSV export | Yes |
| `GET` | `/api/transactions/{id}` | Retrieve single transaction details | Yes |
| `POST` | `/api/transactions` | Create a new income or expense transaction | Yes |
| `PUT` | `/api/transactions/{id}` | Update existing transaction details | Yes |
| `DELETE` | `/api/transactions/{id}` | Delete transaction | Yes |

### 3. Category Endpoints (`/api/categories`)
| Method | Endpoint | Description | Auth Required |
|---|---|---|:---:|
| `GET` | `/api/categories` | List categories available to user (filter by `type`, `month`, `year`) | Yes |
| `POST` | `/api/categories` | Create custom user category | Yes |
| `PUT` | `/api/categories/{id}` | Update custom user category | Yes |
| `DELETE` | `/api/categories/{id}` | Delete custom category (with referential integrity validation) | Yes |

### 4. Budget Endpoints (`/api/budgets`)
| Method | Endpoint | Description | Auth Required |
|---|---|---|:---:|
| `GET` | `/api/budgets` | Retrieve monthly budgets with spent, remaining, utilization, and status (`month`, `year`) | Yes |
| `POST` | `/api/budgets` | Create a category budget for a specific month and year | Yes |
| `PUT` | `/api/budgets/{id}` | Update budget limit for an individual category | Yes |
| `PUT` | `/api/budgets/batch` | Atomically update multiple category budget amounts (batch update) | Yes |
| `DELETE` | `/api/budgets/{id}` | Delete a budget record | Yes |

### 5. Dashboard Analytics Endpoints (`/api/dashboard`)
| Method | Endpoint | Description | Auth Required |
|---|---|---|:---:|
| `GET` | `/api/dashboard/summary` | Summary metrics (`period`: `THIS_MONTH`, `LAST_MONTH`, `LAST_3_MONTHS`, `LAST_6_MONTHS`, `ALL_TIME`) | Yes |
| `GET` | `/api/dashboard/monthly` | Cash flow trends over recent months (`months` default 6) | Yes |
| `GET` | `/api/dashboard/categories` | Category expense breakdown for period (`period`, `month`, `year`) | Yes |
| `GET` | `/api/dashboard/insights` | Automated spending insights and anomalies for active period | Yes |

---

## Pre-Seeded Historical Demo Dataset

FinTrack includes an 11-month historical demo dataset spanning **January 2026 through November 2026** for the demo user (`demo@fintrack.com` / `Demo@1234`). This pre-seeded dataset allows recruiters, interviewers, and evaluators to immediately test and experience all financial reporting capabilities without having to manually enter months of historical data:

| Year-Month | Transactions | Total Volume | Monthly Highlights |
|:---:|:---:|:---:|:---|
| **2026-11** | 9 | ₹1,29,050.00 | Monthly Salary, Consulting Project, Wireless Headphones, Winter Utilities |
| **2026-10** | 9 | ₹1,58,900.00 | Monthly Salary, Q3 Bonus, Festival Flight Tickets, Ethnic Wear, Sweets |
| **2026-09** | 11 | ₹1,34,150.00 | Monthly Salary, Freelance API, Ergonomic Chair, Olive Bistro, Dental |
| **2026-08** | 7 | ₹1,17,500.00 | Monthly Salary, Consulting & Code Review, Groceries, Metro Recharge |
| **2026-07** | 6 | ₹1,05,000.00 | Monthly Salary, Quarterly Interest, Intercity Train, Cloud Cert Course |
| **2026-06** | 8 | ₹1,24,000.00 | Monthly Salary, Architecture Consulting, AC Service, Summer Getaway |
| **2026-05** | 8 | ₹1,21,400.00 | Monthly Salary, UI/UX Sprint, Smart Watch, Tech Guides, Fiber Internet |
| **2026-04** | 8 | ₹1,09,400.00 | Monthly Salary, Q1 Dividends, Running Shoes, Health Screening |
| **2026-03** | 9 | ₹1,37,000.00 | Monthly Salary, Tax Refund, Kubernetes Mastery, Home Office Lighting |
| **2026-02** | 8 | ₹1,18,500.00 | Monthly Salary, Migration Consulting, Valentine Dinner, Gift Watch |
| **2026-01** | 10 | ₹1,47,300.00 | Monthly Salary, New Year Bonus, Annual Gym Membership, Winter Wear |

**Ready to Test Immediately:**
- **Dashboard Multi-Period Filter**: Seamlessly switch between `This Month`, `Last Month`, `Last 3 Months`, `Last 6 Months`, and `All Time` to view real-time recalculations.
- **Monthly Cash Flow Trend**: View the complete multi-month grouped bar chart showing cash flow fluctuations and savings margins.
- **Category Expense Breakdown**: View dynamic doughnut distributions across standard expense categories.
- **Budget Threshold Alerts**: Test threshold transitions across `NORMAL`, `WARNING`, `CRITICAL`, and `EXCEEDED` statuses with live progress bars.

---

## Security Implementation

- **Password Hashing**: Uses `BCryptPasswordEncoder` with internal work factor salt generation to prevent rainbow table attacks.
- **Stateless Session Management**: `SessionCreationPolicy.STATELESS` ensures no server-side HTTP session state is stored, eliminating CSRF vulnerabilities and enabling horizontal scaling.
- **JWT Authentication Filter**: Custom `JwtAuthenticationFilter` validates tokens on every request, verifying cryptographic signature, expiration timestamp, and subject claim before populating the Spring `SecurityContext`.
- **Multi-Tenant Ownership Verification**: Every service layer method resolves `UserPrincipal.getId()` and validates database ownership before any update, read, or delete operation.
- **Centralized Exception Handling**: Global `@RestControllerAdvice` translates entity validation and runtime errors into uniform, sanitized `ApiResponse<T>` envelopes without leaking internal stack traces.

---

## Author

**Aayush Bhardwaj**  
- GitHub: [@aayushbhardwaj003](https://github.com/aayushbhardwaj003)
- Project Repository: [https://github.com/aayushbhardwaj003/FinTrack](https://github.com/aayushbhardwaj003/FinTrack)
