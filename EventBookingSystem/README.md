# 🎟️ Event Booking System (Web Version)

A **Java + Javalin** Web-based Event Booking System built for a college project.  
Demonstrates core concepts: **REST APIs, Single Page Applications (SPA), JDBC, SQL, and Unit Testing**.

---

## 📁 Project Structure

```
EventBookingSystem/
├── pom.xml                          ← Maven configuration
├── README.md
└── src/
    ├── main/
    │   ├── java/com/eventbooking/
    │   │   ├── Main.java                ← Javalin Web Server Entry
    │   │   ├── model/                   ← Entities
    │   │   ├── dao/                     ← Database operations (JDBC)
    │   │   ├── service/                 ← Business logic
    │   │   └── util/                    ← Sub-utilities (H2 DB setup)
    │   └── resources/
    │       └── public/
    │           ├── index.html           ← Single Page App Layout
    │           ├── style.css            ← Premium Glassmorphism Design
    │           └── app.js               ← REST API intergration logic
    └── test/java/com/eventbooking/
        └── EventBookingSystemTest.java  ← JUnit 5 Tests (14 test cases)
```

---

## 🛠️ Technologies Used

| Technology    | Purpose                          |
|---------------|----------------------------------|
| Java 11       | Core programming language        |
| Maven         | Build tool & dependency manager  |
| H2 Database   | Embedded SQL database (no setup) |
| JDBC          | Database connectivity            |
| JUnit 5       | Unit testing framework           |

---

## 🚀 How to Run

### Prerequisites
- Java 11+ installed
- Maven installed

### Run the Application
```bash
cd EventBookingSystem
mvn clean package -DskipTests
java -jar target/EventBookingSystem-jar-with-dependencies.jar
```

### Run Tests
```bash
mvn test
```

---

## 👤 Default Login Credentials

| Role  | Email               | Password  |
|-------|---------------------|-----------|
| Admin | admin@events.com    | admin123  |

> New users can register from the main menu.

---

## ✨ Features

### 👥 For Users
- Register & Login
- Browse upcoming events
- Search events by name or category
- Book tickets (with seat validation)
- View personal bookings
- Cancel confirmed bookings

### 🔧 For Admins
- Create, Update, Delete events
- View all bookings across the system
- Cancel any booking
- Revenue report per event
- View all registered users

### 💾 Data Persistence
- H2 file-based database stores all data between sessions
- Database is auto-created on first run with 5 sample events

---

## 📊 Architecture

```
       ┌──────────┐
       │   Main   │  ← Console UI / Controller
       └────┬─────┘
            │
     ┌──────┴───────┐
     │   Services   │  ← Business Logic Layer
     │  UserService │
     │ EventService │
     │BookingService│
     └──────┬───────┘
            │
     ┌──────┴───────┐
     │    DAO Layer │  ← Data Access Layer (JDBC + SQL)
     │   UserDAO    │
     │   EventDAO   │
     │  BookingDAO  │
     └──────┬───────┘
            │
     ┌──────┴───────┐
     │  H2 Database │  ← Persistence Layer
     └──────────────┘
```

---

## 🧪 Test Coverage

14 unit tests covering:
- User registration & validation
- Login authentication
- Event creation & validation
- Event search
- Ticket booking & seat management
- Booking cancellation & seat release
- Double-cancellation guard

---

*Developed as a college project to demonstrate Java OOP, JDBC, Maven, and software architecture concepts.*
