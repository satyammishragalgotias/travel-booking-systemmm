# 🗄️ Database Documentation — MySQL & JDBC Setup

This directory contains the database definition, development seed datasets, and operational queries for the **Wanderly Travel Booking Platform**.

The backend connects directly to MySQL via **Spring JDBC (`JdbcTemplate`)** with parameterized SQL queries, without an ORM.

---

## 📁 Directory Files

- **`schema.sql`**: Database DDL defining all required tables (`users`, `destinations`, `tour_packages`, `bookings`, `reviews`), primary keys, foreign key constraints with cascade behaviors, unique constraints, and search indexes.
- **`seed.sql`**: Initial development and demo records for testing search, packages, reservations, and reviews.
- **`queries.sql`**: Ready-to-use operational, analytical, and troubleshooting SQL queries.

---

## 🚀 Setting Up the MySQL Database

### Prerequisites
- MySQL Server 8.0 or newer (or MariaDB 10.5+)
- MySQL command-line client (`mysql`) or a GUI tool like MySQL Workbench / DBeaver / phpMyAdmin

### Step 1: Create Database & Execute Schema
Run the following command from the root directory or inside `database/`:

```bash
# Log in to MySQL and run schema.sql
mysql -u root -p < database/schema.sql
```

Alternatively, inside MySQL shell:
```sql
CREATE DATABASE IF NOT EXISTS `wanderly_db` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE `wanderly_db`;
SOURCE database/schema.sql;
```

### Step 2: (Optional) Load Development Seed Data
To populate demo destinations, tour packages, sample bookings, and verified reviews:

```bash
mysql -u root -p wanderly_db < database/seed.sql
```

Or inside MySQL shell:
```sql
USE `wanderly_db`;
SOURCE database/seed.sql;
```

---

## ⚙️ Backend Connection Configuration

The Spring Boot backend reads database configuration from environment variables (or falls back to default values in `application.properties`):

| Variable | Default Value | Description |
|---|---|---|
| `DB_HOST` | `localhost` | MySQL Server hostname or IP |
| `DB_PORT` | `3306` | MySQL port |
| `DB_NAME` | `wanderly_db` | Database name |
| `DB_USERNAME` | `root` | Database username |
| `DB_PASSWORD` | `(empty)` | Database password |

### Example `.env` Configuration
```properties
DB_HOST=localhost
DB_PORT=3306
DB_NAME=wanderly_db
DB_USERNAME=root
DB_PASSWORD=your_secure_password
```

---

## 🔒 Security & Data Integrity Notes

- **Password Storage**: Passwords in the `users` table are hashed using BCrypt. Plaintext passwords are never stored.
- **SQL Injection Prevention**: All queries in Java repositories use parameterized `JdbcTemplate` calls (`?` placeholders).
- **Concurrency & Transactions**: Booking creations and cancellations are wrapped in `@Transactional` to guarantee atomicity and correct inventory / slot updates.
