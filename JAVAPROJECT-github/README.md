# AlomGoodDeals — Enterprise IT E-Commerce Platform (`alomgooddeals.in`)

[![Java](https://img.shields.io/badge/Java-17%2B-0B0F1E?style=flat-square&logo=openjdk)](https://adoptium.net/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.5-1E40AF?style=flat-square&logo=springboot)](https://spring.io/projects/spring-boot)
[![MySQL](https://img.shields.io/badge/MySQL-8.0-059669?style=flat-square&logo=mysql)](https://www.mysql.com/)
[![Live Site](https://img.shields.io/badge/Live%20Website-alomgooddeals.in-D4A843?style=flat-square)](https://alomgooddeals.in/)

A modular **Java 17 / Spring Boot 3.2.5** reference backend and project suite for **Alom Vision Tech Private Limited** ([alomgooddeals.in](https://alomgooddeals.in/)), an enterprise IT hardware, corporate procurement, and AMC support provider based in Faridabad, Haryana, India.

> **Architecture Note:** The live public site at [https://alomgooddeals.in/](https://alomgooddeals.in/) serves as the customer-facing web storefront and enquiry portal, while this repository provides the modular **Java / Spring Boot + MySQL 8** backend architecture, exact `BigDecimal` GST billing engine, REST APIs, database schema, unit tests, and presentation deliverables.

---

## Live Website Preview ([alomgooddeals.in](https://alomgooddeals.in/))

| Hero & Value Proposition | Hardware Catalogue (`#products`) |
| :---: | :---: |
| ![AlomGoodDeals Hero](docs/screenshots/site_hero.png) | ![AlomGoodDeals Products](docs/screenshots/site_products.png) |

---

## Core Features

- **IT Hardware Catalogue & Filtering:** Category-based filtering and keyword search across Laptops, Desktops, All-in-One PCs, Servers, Interactive Panels, and Bulk Corporate Orders.
- **Precision GST Cart & Billing Engine:** Uses `java.math.BigDecimal` with `RoundingMode.HALF_UP` per line item to eliminate floating-point rounding drift.
- **Transactional Checkout & Concurrency Safety:** `@Transactional` order placement freezes unit prices and GST rates into `order_items` and executes an atomic stock decrement (`UPDATE products SET stock = stock - ? WHERE id = ? AND stock >= ?`).
- **Plain-Text Tax Invoice Generation:** `GET /api/orders/{id}/invoice` formats itemized GST tax invoices.
- **B2B Bulk Quotation Workflow:** Public enquiry submission (`POST /api/quotes`) and administrator lifecycle management (`OPEN` -> `QUOTED` -> `CLOSED`).
- **AMC & Technical Support Tickets:** Authenticated customer ticket creation (`OPEN` -> `IN_PROGRESS` -> `RESOLVED`, enforcing non-reopening of resolved tickets).
- **Security & Centralized Error Handling:** Stateless HTTP Basic auth, `BCryptPasswordEncoder`, role-based access control (`CUSTOMER` vs `ADMIN`), parameterized JDBC SQL (`?` placeholders), and `@RestControllerAdvice`.

---

## System Architecture & Database Schema

| 4-Layer Architecture | 7-Table Relational ER Schema |
| :---: | :---: |
| ![System Architecture](docs/diagrams/diag_architecture.png) | ![ER Schema](docs/diagrams/diag_er_schema.png) |

---

## Repository Structure

```text
JAVAPROJECT/
├── README.md                                  # Setup, architecture, API reference & usage
├── pom.xml                                    # Maven configuration (Spring Boot 3.2.5, Java 17)
├── Dockerfile                                 # Eclipse Temurin 17 JRE container build
├── .gitignore                                 # Ignores target/, out/, and IDE files
├── AlomGoodDeals_Project_Presentation.pdf     # Final visual presentation (PDF)
├── E-commerce_Platform_Report.pptx            # Final visual presentation (PowerPoint)
├── demo/
│   └── ConsoleDemo.java                       # Standalone zero-DB GST & stock check demo
├── docs/
│   ├── screenshots/                           # Live captures from alomgooddeals.in
│   └── diagrams/                              # Architecture, ER, sequence & workflow visuals
└── src/
    ├── main/
    │   ├── java/in/alomgooddeals/shop/
    │   │   ├── ShopApplication.java           # Spring Boot entry point
    │   │   ├── controller/                    # 5 REST controllers (Auth, Product, Order, Quote, Ticket)
    │   │   ├── service/                       # 7 business services & NotificationService abstraction
    │   │   ├── dao/                           # 5 Spring JdbcTemplate DAOs with parameterized SQL
    │   │   ├── model/                         # Domain entities, Cart, CartItem, DTOs & status enums
    │   │   ├── security/                      # SecurityConfig, AuthUser, CustomUserDetailsService
    │   │   └── exception/                     # Domain exceptions & GlobalExceptionHandler
    │   └── resources/
    │       ├── application.properties         # Datasource configuration reading ${DB_PASSWORD}
    │       └── schema.sql                     # 7-table MySQL 8 DDL + initial IT categories
    └── test/
        └── java/in/alomgooddeals/shop/
            ├── CartTest.java                  # 6 unit tests (line merge, GST, HALF_UP rounding)
            ├── OrderServiceTest.java          # 6 Mockito tests (stock race rollback, terminal state)
            └── TicketServiceTest.java         # 3 Mockito tests (validation, non-reopen rule)
```

---

## Prerequisites

- **Java Development Kit (JDK):** 17 or newer (`java -version`)
- **Apache Maven:** 3.8+ (for full Spring Boot build and JUnit tests)
- **MySQL:** 8.0+ (for running the REST API server)
- **Docker:** Optional, for containerized deployment

---

## Quick Start 1: Standalone Console Demo (No Database or Maven Required)

Run the core `Cart`, `Product`, and GST calculation engine directly with any JDK:

```bash
javac -d out src/main/java/in/alomgooddeals/shop/model/*.java demo/ConsoleDemo.java
java -cp out ConsoleDemo
```

---

## Quick Start 2: Full Spring Boot REST API + MySQL 8

### 1. Initialize the MySQL Database
```bash
mysql -u root -p < src/main/resources/schema.sql
```
Create a dedicated database user matching `spring.datasource.username` in `src/main/resources/application.properties` (`shop_user`) with privileges restricted to `alom_shop`.

### 2. Configure the Database Password Environment Variable
Never commit credentials to source control. Export `DB_PASSWORD` before starting the application:

- **Linux / macOS:**
  ```bash
  export DB_PASSWORD='your-secure-password'
  ```
- **Windows PowerShell:**
  ```powershell
  $env:DB_PASSWORD = "your-secure-password"
  ```

### 3. Run Unit Tests (15 Cases)
```bash
mvn test
```

### 4. Build & Run the Application
```bash
mvn clean package
java -jar target/ecommerce-platform-1.0.0.jar
```
The API listens on port `8080` (configurable via `application.properties`).

### 5. Docker Deployment (Optional)
```bash
mvn clean package
docker build -t alomgooddeals-backend .
docker run -p 8080:8080 -e DB_PASSWORD="your-secure-password" alomgooddeals-backend
```

---

## REST API Overview

| Method | Endpoint | Purpose | Access |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/auth/register` | Register a new customer account (BCrypt password) | Public |
| `GET` | `/api/products` | List active products (optional `?category=` or `?q=`) | Public |
| `GET` | `/api/products/{id}` | Retrieve single product details | Public |
| `POST` | `/api/products` | Add a new product | `ADMIN` |
| `PUT` | `/api/products/{id}` | Update product pricing, stock, or status | `ADMIN` |
| `DELETE` | `/api/products/{id}` | Soft-deactivate a product | `ADMIN` |
| `POST` | `/api/orders` | Place transactional order & decrement stock | `CUSTOMER` |
| `GET` | `/api/orders/my` | View authenticated customer's order history | `CUSTOMER` |
| `GET` | `/api/orders/{id}/invoice` | Generate plain-text GST tax invoice | Owner / `ADMIN` |
| `PUT` | `/api/orders/{id}/status` | Update order fulfillment status | `ADMIN` |
| `POST` | `/api/quotes` | Submit a corporate bulk quotation enquiry | Public |
| `GET` | `/api/quotes` | List all bulk quotation enquiries | `ADMIN` |
| `POST` | `/api/tickets` | Raise an AMC / technical support ticket | `CUSTOMER` |
| `GET` | `/api/tickets/my` | View authenticated customer's tickets | `CUSTOMER` |
| `PUT` | `/api/tickets/{id}/status` | Progress or resolve a support ticket | `ADMIN` |

---

## Contact & Live Deployment

- **Website:** [https://alomgooddeals.in/](https://alomgooddeals.in/)
- **Company:** Alom Vision Tech Private Limited
- **Office:** First Floor, Shop No F-35, Station-1 Mall, Sector-12, Faridabad, Haryana 121007
- **Email:** `info@alomgooddeals.in` | **Phone:** `+91-9306989155`
