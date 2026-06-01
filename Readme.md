# Booking System

Backend service for managing course offerings and bookings for a live learning platform.

## Tech Stack

* Java 17
* Spring Boot 3.x
* Spring Data JPA
* PostgreSQL
* Flyway
* Lombok

---

## Features

* Teachers can create course offerings.
* Each offering can contain multiple sessions.
* Parents can view available offerings in their own timezone.
* Parents can book offerings.
* Booking conflicts are automatically prevented.
* Capacity limits are enforced.
* Concurrent booking requests are handled safely.

---

## Prerequisites

Before running the application, install:

* Java 17
* PostgreSQL

Verify installation:

```bash
java -version
psql --version
```

---

## Clone the Repository

```bash
git clone <repository-url>
cd booking-system
```

---

## Database Setup

Login to PostgreSQL:

```bash
psql -U postgres
```

Create database:

```sql
CREATE DATABASE booking;
```

Create user:

```sql
CREATE USER booking WITH PASSWORD 'booking';
```

Grant permissions:

```sql
GRANT ALL PRIVILEGES ON DATABASE booking TO booking;
```

Exit PostgreSQL:

```sql
\q
```

---

## Configure Database

Open:

```text
src/main/resources/application.yml
```

Configure:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/booking
    username: booking
    password: booking
```

---

## Build the Project

From the project root directory:

```bash
./mvnw clean install
```

---

## Run the Application

```bash
./mvnw spring-boot:run
```

Application starts on:

```text
http://localhost:8080
```

---

## Database Migration

Flyway migrations execute automatically during application startup.

No manual database schema creation is required.

---

## API Overview

### Teacher APIs

* Create Offering
* Add Sessions
* View Own Offerings

### Parent APIs

* View Available Offerings
* Book Offering
* View Bookings

---

## Timezone Handling

* All session timestamps are stored in UTC.
* Parents can view sessions in their local timezone.
* Conflict detection is performed using UTC timestamps.

---

## Concurrency Handling

The system safely handles:

1. Multiple parents booking the same offering simultaneously.
2. Concurrent overlapping booking attempts by the same parent.

Implementation uses:

* Pessimistic database locking
* Transaction management
* Database uniqueness constraints

---

## API Testing

A Postman collection is included:

```text
tests.postman_collection.json
```

Import the collection into Postman and execute the requests sequentially.

---

## Assumptions

* Sessions within the same offering cannot overlap.
* All timestamps are stored in UTC and converted to local timezones for display.
