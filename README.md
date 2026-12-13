# CyberDesk

CyberDesk is a database-backed cybersecurity incident management portal built with Java 17, Spring Boot, Spring JDBC, MySQL, and Thymeleaf.

## Features

- Dashboard with real incident totals and severity/status distributions
- Incident registration, listing, search, filtering, editing, deletion, and history
- Status changes recorded in `incident_history` using transactions
- Monitored-system registration and management
- Analyst listing with assigned incident counts
- REST APIs for incident CRUD
- Light, responsive enterprise UI

## Technology

- Java 17
- Spring Boot 4.2
- Spring JDBC / JdbcTemplate
- MySQL 8
- Thymeleaf
- Maven

## Prerequisites

- JDK 17 or newer
- MySQL 8
- Maven Wrapper included in the project

## Database Setup

1. Start MySQL.
2. Run `database/01_schema.sql`.
3. Run `database/02_seed_data.sql`.
4. Run `database/03_verification.sql` to inspect the setup.

## Local Configuration

`src/main/resources/application.properties` activates `local`. Preserve credentials in the ignored `application-local.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/cyberdesk_db
spring.datasource.username=root
spring.datasource.password=YOUR_LOCAL_PASSWORD
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
```

Do not commit `application-local.properties`.

## Run

```powershell
cd C:\Users\mano\Downloads\cyberdesk\cyberdesk
.\mvnw.cmd clean compile
.\mvnw.cmd test
.\mvnw.cmd spring-boot:run
```

Open `http://localhost:8080`.

## Routes

- `/` dashboard
- `/incidents`
- `/incidents/new`
- `/incidents/{id}/edit`
- `/incidents/{id}/history`
- `/systems`
- `/systems/new`
- `/analysts`
- `/api/health/database`
- `/api/incidents`

## Troubleshooting

- If the application cannot connect, confirm MySQL is running and verify the URL and credentials.
- If a table is missing, run the schema script.
- If credentials are missing, update only `application-local.properties`.
