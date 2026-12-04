# 🥐 LVT Maison — Bakery Management System

**A modern JavaFX & PostgreSQL desktop application for artisanal bakery operations, customer ordering, and real-time sales analytics.**

![Java](https://img.shields.io/badge/Java-25-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![JavaFX](https://img.shields.io/badge/JavaFX-27.0.1-4285F4?style=for-the-badge&logo=java&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-14+-316192?style=for-the-badge&logo=postgresql&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-Wrapper-C71A36?style=for-the-badge&logo=apachemaven&logoColor=white)

---

## ✨ Overview

**LVT Maison** streamlines daily bakery workflows through a clean, layered architecture (`DTO` → `DAO` → `BUS` → `Controller`). The system serves two distinct user experiences:

* **Customer Storefront:** Browse curated pastries, filter by category, manage a live shopping cart, and submit online orders.
* **Manager & Cashier Dashboard:** Track 7-day revenue analytics, monitor product inventory in real time, and process/approve incoming customer orders.

---

## 🛠️ Tech Stack & Prerequisites

To build and run the project after extracting the `.zip` archive, ensure your environment has:

* **JDK 25+** *(configured via `<maven.compiler.release>25</maven.compiler.release>`)*
* **PostgreSQL 14+** *(with `pgAdmin 4` or `psql` CLI)*
* **IntelliJ IDEA** *(recommended for automatic Maven & JavaFX module resolution)*
* **Build & Core Libraries** *(automatically resolved by the bundled Maven Wrapper)*:
  * `JavaFX Controls & FXML` (`27.0.1`) — UI layout & analytics charts
  * `PostgreSQL JDBC Driver` (`42.7.2`) — Database connectivity
  * `Kotlin Standard Library` (`2.4.10`) — Runtime module support
  * `JavaFX Maven Plugin` (`0.0.8`) — Direct application execution

---

## 🚀 Quick Start Guide

### 1. Set Up PostgreSQL Database
Create a new database named **`bakery_db`** in **pgAdmin 4** (or `psql`), then run the two SQL scripts inside `database/` in order:
1. `database/schema.sql` — Creates all tables (`users`, `cakes`, `orders`, `order_details`, etc.).
2. `database/seed.sql` — Loads 33 bakery items, demo accounts, and 7-day sample transactions.

### 2. Configure Database Credentials
Duplicate **`db.properties.example`** in the project root, rename it to **`db.properties`**, and adjust your PostgreSQL credentials if needed:

```properties
db.url=jdbc:postgresql://localhost:5432/bakery_db
db.user=postgres
db.password=postgres
```

### 3. Build & Launch
Via IntelliJ IDEA:

Open the project folder (pom.xml) and confirm Project SDK is set to JDK 25.

Run src/main/java/com/bakery/bakerymanagementsystem/Launcher.java (Shift + F10).

Windows

.\mvnw.cmd clean javafx:run

macOS / Linux

./mvnw clean javafx:run

## 🔐 Demo Accounts
Use these pre-seeded accounts from database/seed.sql to test both portals immediately:

Cashier / Manager: Username Cashier | Password 5678

Customer: Username Customer | Password 1234

## 📂 Project Architecture
```
BakeryShopManagement/
├── database/
│   ├── schema.sql                # PostgreSQL schema definitions
│   └── seed.sql                  # Initial products, users & order data
├── src/main/
│   ├── java/
│   │   ├── bus/                  # Business logic (AuthBUS, CakeBUS, OrderBUS, ManagementBUS)
│   │   ├── dao/                  # Data access interfaces & PostgreSQL implementations
│   │   ├── dto/                  # Domain models (Cake, Order, User, OrderDetail, ...)
│   │   ├── exception/            # Custom business exception handling
│   │   ├── com/bakery/bakerymanagementsystem/
│   │   │   ├── Launcher.java                   # Entry point
│   │   │   ├── HelloApplication.java           # JavaFX stage setup
│   │   │   ├── HelloController.java            # Authentication & registration view
│   │   │   ├── CustomerController.java         # Storefront & cart view
│   │   │   └── ManagerDashboardController.java # Analytics & order management view
│   │   └── module-info.java      # Java Module System configuration
│   └── resources/com/bakery/bakerymanagementsystem/
│       ├── images/               # Product photography, banners & brand logo
│       ├── *.fxml                # JavaFX view templates
│       └── *.css                 # Custom stylesheets
├── db.properties.example         # Database configuration template
└── pom.xml                       # Maven build & dependency manifest

```