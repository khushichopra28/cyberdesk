# CyberDesk Project Report

**Cybersecurity Incident Management Portal**

**Student/Institution:** [Editable placeholder]

**Supervisor:** [Editable placeholder]

**Date:** [Editable placeholder]

---

## 1. Abstract

CyberDesk is a database-backed web application for registering, assigning, filtering, updating, and resolving cybersecurity incidents. It uses Spring Boot, Spring JDBC, MySQL, and Thymeleaf. The application provides live dashboard statistics, incident status history, monitored-system management, and analyst workload information.

## 2. Introduction

Cybersecurity teams need consistent incident records and visible ownership. CyberDesk provides a beginner-friendly portal that organizes incidents and links them to systems and analysts.

## 3. Problem Statement

Manual incident records can become inconsistent, difficult to search, and lack reliable status history. CyberDesk centralizes data and provides structured CRUD operations.

## 4. Existing System and Limitations

The initial implementation provided basic incident registration and listing. It lacked live dashboard statistics, edit/delete workflows, filtering, status history, systems management, and analysts management.

## 5. Proposed Solution

The complete MVP uses a five-table MySQL schema and a layered Java architecture. SQL statements are parameterized and executed through JdbcTemplate.

## 6. Objectives

- Register and classify security incidents
- Assign incidents to active analysts
- Search and filter records
- Maintain status history
- Manage monitored systems
- Display real database statistics

## 7. Scope

The scope includes incident CRUD, status tracking, dashboard reporting, system management, and analyst views. Authentication, external threat feeds, and AI features are intentionally excluded.

## 8. Functional Requirements

- Create, read, update, and delete incidents
- Filter by title, severity, status, type, and hostname
- Record status changes
- Manage systems
- View analyst assignments
- Return incident data through REST APIs

## 9. Non-Functional Requirements

- Parameterized SQL
- Responsive enterprise light theme
- Transactional status updates
- Clear validation messages
- MySQL referential integrity

## 10. Technology Stack

Java 17, Spring Boot 4.2, Spring JDBC, JdbcTemplate, MySQL 8, Thymeleaf, HTML, CSS, Maven.

## 11. Architecture

Browser → Thymeleaf Controller → Incident/Management/Dashboard Service → Repository → JdbcTemplate → MySQL.

REST clients can call `/api/incidents` directly; API requests use the same service layer.

## 12. Database Schema

The database contains `users`, `systems`, `incident_status`, `incidents`, and `incident_history`.

### Entity Relationships

- One system can have many incidents.
- One analyst can be assigned many incidents.
- One status can be assigned to many incidents.
- One incident can have many history records.
- Incident deletion cascades to incident history.

## 13. ER Diagram

```text
USERS 1 ----< INCIDENTS >---- 1 SYSTEMS
  |              |
  |              +----< INCIDENT_HISTORY
  |
  +------------< INCIDENTS ASSIGNED_TO

INCIDENT_STATUS 1 ----< INCIDENTS
INCIDENT_STATUS 1 ----< INCIDENT_HISTORY
```

## 14. Table Descriptions

| Table | Purpose |
|---|---|
| users | Analysts and administrators |
| systems | Monitored host systems |
| incident_status | Open, Investigating, and Resolved states |
| incidents | Incident records |
| incident_history | Status transition audit trail |

## 15. Keys and Constraints

Primary keys use auto-incremented `BIGINT UNSIGNED` IDs. Foreign keys connect incidents to systems, users, and statuses. The incident history incident foreign key cascades on deletion.

## 16. JDBC Implementation

Repositories use `JdbcTemplate`, prepared parameters, generated-key holders, row mappers, SQL JOIN operations, and `COUNT`/`GROUP BY` queries.

## 17. CRUD Operations

- Create: parameterized INSERT and initial history entry
- Read: JOIN-based incident retrieval and dashboard queries
- Update: incident fields updated; status transitions create history
- Delete: incident deletion removes cascade history records

## 18. Application Modules

- Dashboard
- Incident management
- Incident history
- Systems management
- Analysts
- REST incident API

## 19. Testing

Validation completed:

| Check | Result |
|---|---|
| Maven clean compile | Passed |
| Maven test | 1 test passed |
| `/` | HTTP 200 |
| `/incidents` | HTTP 200 |
| `/systems` | HTTP 200 |
| `/analysts` | HTTP 200 |
| `/api/health/database` | status UP, 5 tables |
| API create/update/delete | Temporary verification record created and deleted |

No fake incidents were added for the dashboard. Existing database records are preserved.

## 20. Security and Configuration

Database credentials remain in the ignored `application-local.properties` file. Java source contains no credentials. SQL values use parameters.

## 21. Limitations

- No authentication module
- Analysts are managed as seeded database users, with no administrative user CRUD UI
- No file attachments or notifications

## 22. Future Enhancements

- Authentication and role-based authorization
- Password reset and analyst account management
- Audit reporting and export
- Advanced dashboards and charts

## 23. Conclusion

CyberDesk delivers a functional MVP with database-backed incident workflows, status history, live dashboard statistics, systems management, and analyst visibility.

## 24. References

- Spring Framework Documentation
- Spring Boot Documentation
- MySQL 8.0 Reference Manual
- Thymeleaf Documentation
