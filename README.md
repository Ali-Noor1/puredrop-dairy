
# PureDrop Dairy – Reporting API

A Java Spring Boot backend application designed to provide
route-based milk delivery reports for PureDrop Dairy.

The application generates reproducible sample delivery data
and provides a REST API to retrieve aggregated delivery
statistics directly from the database.

## This step

Task 1: Project Setup and First Summary Endpoint

Implemented features:

- Spring Boot project setup using Java 21.
- Maven Wrapper configuration.
- H2 in-memory database integration.
- Customer, Route and Delivery JPA entities.
- Spring Data JPA repositories.
- Automatic generation of 10,000 delivery records.
- Reproducible seeded data with a planted weekly pattern.
- Route summary endpoint using JPQL aggregation.
- Layered backend architecture.
- Automated integration tests.

## Technology Stack

- Java 21
- Spring Boot 3
- Spring Web
- Spring Data JPA
- Hibernate
- H2 Database
- Maven Wrapper
- JUnit 5
- MockMvc
- Git and GitHub

## Project Architecture

The application follows a layered architecture:

Client
-> Controller
-> Service
-> Repository
-> H2 Database

### Project Structure

```text
src/main/java/com/puredrop/dairy/
├── config/
│   └── DataSeeder.java
├── controller/
│   └── ReportController.java
├── dto/
│   └── RouteSummaryDto.java
├── entity/
│   ├── Customer.java
│   ├── Delivery.java
│   └── Route.java
├── repository/
│   ├── CustomerRepository.java
│   ├── DeliveryRepository.java
│   └── RouteRepository.java
├── service/
│   └── ReportService.java
└── DairyApplication.java
```

## Database Design

The application contains three entities:

- Route: Stores delivery route information.
- Customer: Stores customers and their assigned routes.
- Delivery: Stores delivery dates, milk quantities,
  customers and delivery routes.

Relationships:

- One Route can have many Customers.
- One Route can have many Deliveries.
- One Customer can have many Deliveries.

## Prerequisites

- Eclipse Temurin JDK 21 or another compatible JDK 21.
- Git.
- Internet connection for initial Maven dependency downloads.

A separate Maven installation is not required because
the project includes Maven Wrapper.

## Running the Application

Clone the repository:

```bash
git clone https://github.com/Ali-Noor1/puredrop-dairy.git
cd puredrop-dairy
```

### Windows

```powershell
.\mvnw.cmd spring-boot:run
```

### Linux / macOS

```bash
./mvnw spring-boot:run
```

The application runs at:

http://localhost:8080

## Seeded Data

The application automatically generates the following
sample records on startup:

| Entity | Record Count |
|--------|-------------:|
| Routes | 5 |
| Customers | 500 |
| Deliveries | 10000 |

Each route contains 100 customers.

Each customer receives one delivery per day for
20 consecutive days.

Total deliveries:

5 routes × 100 customers × 20 days = 10,000

A fixed random seed of 42 is used to ensure reproducible
delivery quantities.

The delivery period starts on November 16, 2026,
and ends on December 5, 2026.

## Planted Weekly Pattern

The generated delivery data intentionally includes
higher milk consumption on weekends.

| Day Type | Milk Quantity |
|----------|---------------|
| Monday-Friday | 1.50-2.50 litres |
| Saturday-Sunday | 2.50-3.50 litres |

Weekend deliveries receive one additional litre
compared with the randomly generated base quantity.

The expected average milk quantity is approximately
2 litres on weekdays and 3 litres on weekends.

This pattern can be verified using the H2 database.

## API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | /api/reports/route-summary | Returns total litres and delivery count per route |

## Route Summary API

The reporting endpoint uses JPQL aggregation functions
SUM(), COUNT() and GROUP BY to calculate route-based
statistics directly in the database.

### Curl Example

Linux / macOS:

```bash
curl -i http://localhost:8080/api/reports/route-summary
```

Windows PowerShell:

```powershell
curl.exe -i http://localhost:8080/api/reports/route-summary
```

### Actual API Response

HTTP/1.1 200
Content-Type: application/json
Transfer-Encoding: chunked
Date: Fri, 11 Dec 2026 07:03:57 GMT

[{"routeName":"Route A","totalLitres":4487.61,"deliveryCount":2000},{"routeName":"Route B","totalLitres":4502.77,"deliveryCount":2000},{"routeName":"Route C","totalLitres":4496.16,"deliveryCount":2000},{"routeName":"Route D","totalLitres":4493.66,"deliveryCount":2000},{"routeName":"Route E","totalLitres":4507.42,"deliveryCount":2000}]

## H2 Database Console

Open:

http://localhost:8080/h2-console

Connection settings:

| Property | Value |
|----------|-------|
| Driver Class | org.h2.Driver |
| JDBC URL | jdbc:h2:mem:puredropdb |
| Username | sa |
| Password | Leave empty |

The application uses an in-memory database.
Data is recreated and seeded on application startup.

The H2 console is intended for local development only.

## Verify Seeded Data

Execute the following SQL queries in the H2 console.

### Verify route count

```sql
SELECT COUNT(*) FROM routes;
```

Expected result: 5

### Verify customer count

```sql
SELECT COUNT(*) FROM customers;
```

Expected result: 500

### Verify delivery count

```sql
SELECT COUNT(*) FROM deliveries;
```

Expected result: 10000

### Verify Route Summary

```sql
SELECT
    r.name AS route_name,
    SUM(d.litres) AS total_litres,
    COUNT(d.id) AS delivery_count
FROM deliveries d
JOIN routes r ON d.route_id = r.id
GROUP BY r.id, r.name
ORDER BY r.name;
```

The database results should match the REST API response.

### Verify Weekly Pattern

```sql
SELECT
    CASE
        WHEN ISO_DAY_OF_WEEK(delivery_date) IN (6, 7)
        THEN 'Weekend'
        ELSE 'Weekday'
    END AS day_type,
    COUNT(*) AS delivery_count,
    ROUND(AVG(litres), 2) AS average_litres
FROM deliveries
GROUP BY
    CASE
        WHEN ISO_DAY_OF_WEEK(delivery_date) IN (6, 7)
        THEN 'Weekend'
        ELSE 'Weekday'
    END;
```

Expected results:

| Day Type | Deliveries | Average Litres |
|----------|-----------:|---------------:|
| Weekday | 7500 | Approximately 2.00 |
| Weekend | 2500 | Approximately 3.00 |

The weekend average should be higher than the weekday
average, confirming the planted weekly pattern.

## Automated Testing

The project includes integration tests covering:

- Application startup.
- Exactly 10,000 delivery records.
- Route and customer counts.
- REST endpoint response.
- Aggregated reporting totals.
- Planted weekly pattern.

Run tests on Windows:

```powershell
.\mvnw.cmd clean test
```

Run tests on Linux / macOS:

```bash
./mvnw clean test
```

## Build the Application

Windows:

```powershell
.\mvnw.cmd clean package
```

Run the executable JAR:

```bash
java -jar target/dairy-0.0.1-SNAPSHOT.jar
```

## Author

Ali Noor

Java Backend Developer

Remote Internship – EZITECH

## Project Status

Task 1 – Project Setup and First Summary Endpoint
