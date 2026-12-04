# ✈️ Wanderly Full-Stack Travel Booking Platform

A modern full-stack travel booking application featuring a responsive **React + TypeScript** frontend, a high-performance **Java & Spring Boot** REST backend using **Spring JDBC (`JdbcTemplate`)**, and a **MySQL** relational database.

---

## 🏗️ Project Architecture

```
my-project/
│
├── frontend/                     # React 19 + TypeScript + Vite SPA
│   ├── .env.example              # Frontend environment template
│   ├── package.json              # NPM dependencies & scripts
│   ├── src/
│   │   ├── api/                  # REST API client (fetch)
│   │   ├── components/           # Booking & lookup modal components
│   │   ├── types/                # TypeScript domain contracts
│   │   ├── App.tsx               # Main application component
│   │   └── App.css               # Responsive design & custom styles
│   └── dist/                     # Production build artifacts
│
├── backend/                      # Production-grade Spring Boot 3.3.5 Backend
│   ├── pom.xml                   # Maven dependencies (Web, JDBC, MySQL, Validation)
│   ├── mvnw / mvnw.cmd           # Maven Wrapper (zero pre-install required)
│   └── src/
│       ├── main/
│       │   ├── java/com/wanderly/
│       │   │   ├── config/       # CORS & Security configuration
│       │   │   ├── controller/   # REST Controllers (Destinations, Packages, Bookings, Reviews, Auth)
│       │   │   ├── dto/          # Request & Response Data Transfer Objects with Bean Validation
│       │   │   ├── exception/    # Centralized REST Global Exception Handler
│       │   │   ├── model/        # Domain entities
│       │   │   ├── repository/   # Parameterized JdbcTemplate Repositories (No ORM)
│       │   │   ├── service/      # Business logic & transaction boundaries (@Transactional)
│       │   │   └── Application.java # Bootstrap entry point
│       │   └── resources/
│       │       └── application.properties # Environment-driven MySQL configuration
│       └── test/
│           ├── java/com/wanderly/ # Unit and Integration tests (MockMvc + Mockito)
│           └── resources/        # In-memory H2 test database configurations
│
├── database/                     # Database Scripts & Schema Management
│   ├── schema.sql                # DDL: Tables, constraints, foreign keys & indexes
│   ├── seed.sql                  # DML: Demo destinations, packages, sample bookings, reviews
│   ├── queries.sql               # Operational, reporting, and inspection SQL queries
│   └── README.md                 # Database setup and maintenance guide
│
├── .env.example                  # Root environment variable template
├── .gitignore                    # Version control ignore rules
└── README.md                     # Complete project documentation
```

---

## 📋 Prerequisites & Compatibility

| Component | Required Version | Installed / Tested Version |
|---|---|---|
| **Java** | 21+ | OpenJDK / Oracle JDK 26.0.2 |
| **Maven** | 3.9+ | Apache Maven 3.9.9 (or bundled `mvnw.cmd`) |
| **Node.js** | 18+ | Node.js v24.21.0 |
| **NPM** | 9+ | npm v11.19.0 |
| **MySQL** | 8.0+ | MySQL Server 8.0+ / MariaDB 10.5+ |

---

## ⚙️ Environment Configuration

1. Copy `.env.example` to `.env` or set environment variables in your environment:
   ```bash
   cp .env.example .env
   ```

2. Configuration variables:
   ```properties
   # Database connection
   DB_HOST=localhost
   DB_PORT=3306
   DB_NAME=wanderly_db
   DB_USERNAME=root
   DB_PASSWORD=your_mysql_password_here

   # Backend server port
   SERVER_PORT=8080

   # Frontend API target
   VITE_API_BASE_URL=http://localhost:8080/api
   ```

---

## 🗄️ Database Setup (MySQL)

1. Make sure your MySQL service is running.
2. Create the schema and execute `database/schema.sql`:
   ```bash
   mysql -u root -p < database/schema.sql
   ```
3. Load demo development data:
   ```bash
   mysql -u root -p wanderly_db < database/seed.sql
   ```
4. Verify using queries from `database/queries.sql`.

---

## 🚀 Running the Application

### 1. Start the Spring Boot Backend

Using Maven Wrapper (or installed Maven):
```bash
cd backend
./mvnw spring-boot:run
```
On Windows:
```powershell
cd backend
.\mvnw.cmd spring-boot:run
```
The backend starts at `http://localhost:8080`.

### 2. Start the Frontend Application

```bash
cd frontend
npm install
npm run dev
```
The frontend starts at `http://localhost:5173`.

---

## 🧪 Running Automated Tests

Run backend unit and integration tests (uses fast in-memory H2 database, requiring no live MySQL instance):

```powershell
cd backend
.\mvnw.cmd test
```

Build the production frontend bundle with TypeScript type-checking:
```powershell
cd frontend
npm run build
```

---

## 📡 REST API Reference

All endpoints return JSON responses and use standard HTTP status codes (`200 OK`, `201 Created`, `400 Bad Request`, `404 Not Found`, `409 Conflict`, `500 Internal Server Error`).

### Destinations
- `GET /api/destinations` — Retrieve all destinations
- `GET /api/destinations/{id}` — Retrieve a single destination

### Tour Packages
- `GET /api/packages` — Retrieve all tour packages (filters: `?destination=bali&maxPrice=50000`)
- `GET /api/packages/{id}` — Retrieve a package by ID

### Bookings
- `POST /api/bookings` — Create a reservation (atomic slot decrement & reference generation)
- `GET /api/bookings/{reference}` — Retrieve booking details by reference (e.g. `WAN-8A9X2B`)
- `GET /api/bookings?email={email}` — List reservations for a customer email
- `POST /api/bookings/{reference}/cancel` — Cancel a reservation and restore package slots

### Example Booking Request:
```http
POST /api/bookings HTTP/1.1
Content-Type: application/json

{
  "packageId": 1,
  "customerName": "Jane Doe",
  "customerEmail": "jane.doe@example.com",
  "customerPhone": "+91 9876543210",
  "travelDate": "2026-11-20",
  "travelersCount": 2,
  "paymentMethod": "Credit Card",
  "specialRequests": "Vegetarian meal preference"
}
```

### Example Booking Response (`201 Created`):
```json
{
  "id": 1,
  "bookingReference": "WAN-B8K39P",
  "packageId": 1,
  "packageTitle": "Tropical Bali Escape",
  "packageLocation": "Bali, Indonesia",
  "customerName": "Jane Doe",
  "customerEmail": "jane.doe@example.com",
  "customerPhone": "+91 9876543210",
  "travelDate": "2026-11-20",
  "travelersCount": 2,
  "totalPrice": 49998.00,
  "paymentMethod": "Credit Card",
  "paymentStatus": "PAID",
  "status": "CONFIRMED",
  "specialRequests": "Vegetarian meal preference",
  "createdAt": "2026-10-15T16:15:00"
}
```

### Reviews
- `GET /api/reviews?packageId={id}` — Retrieve reviews for a package
- `POST /api/reviews` — Submit a traveler review

### Authentication (Optional Accounts)
- `POST /api/auth/register` — Register a customer account (BCrypt password hash)
- `POST /api/auth/login` — Sign in and receive session token

---

## 🛠️ Troubleshooting & Common Errors

| Issue | Cause | Solution |
|---|---|---|
| `CommunicationsException: Communications link failure` | MySQL Server is not running or port 3306 is blocked | Ensure MySQL service is running (`net start MySQL80` or start via Services / XAMPP) and verify credentials in `.env` |
| `Access denied for user 'root'@'localhost'` | Incorrect database credentials | Set `DB_PASSWORD` in your `.env` file or export `DB_PASSWORD=your_pass` |
| `Port 8080 already in use` | Another process is listening on 8080 | Set `SERVER_PORT=8081` in `.env` or kill the existing process |
| `CORS Error in Browser` | Frontend running on custom port | `backend/src/main/java/com/wanderly/config/CorsConfig.java` allows `5173`, `3000`, and `8080`. Add your port if different |

---

## 🗄️ Entity-Relationship (ER) Diagram

```mermaid
erDiagram
    DESTINATIONS ||--o{ TOUR_PACKAGES : "features"
    TOUR_PACKAGES ||--o{ BOOKINGS : "reserved_in"
    TOUR_PACKAGES ||--o{ REVIEWS : "receives"

    USERS {
        bigint id PK
        varchar email UK
        varchar password_hash
        varchar full_name
        varchar phone
        varchar role
    }
    DESTINATIONS {
        bigint id PK
        varchar name
        varchar country
        decimal starting_price
        varchar image_url
    }
    TOUR_PACKAGES {
        bigint id PK
        bigint destination_id FK
        varchar title
        varchar location
        varchar days
        decimal price
        int available_slots
    }
    BOOKINGS {
        bigint id PK
        varchar booking_reference UK
        bigint package_id FK
        varchar customer_name
        varchar customer_email
        date travel_date
        int travelers_count
        decimal total_price
        varchar status
    }
    REVIEWS {
        bigint id PK
        bigint package_id FK
        varchar reviewer_name
        int rating
        text comment
    }
```
