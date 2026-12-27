# Hostel Management System

A Java 21 and Spring Boot REST backend for managing students, rooms and bed assignments. Persistence uses Spring Data JPA and PostgreSQL.

## Modules

- Student management supports creation, updates, deletion, lookup and paginated listing.
- Room management supports creation, lookup, capacity changes and deletion of empty rooms.
- Room allocation supports assignment, transfer and vacancy. Transactions and database row locks coordinate allocation changes. Occupancy is calculated from student assignments.

## Run locally

Install Java 21 and PostgreSQL. Create the database with `CREATE DATABASE hostel_db;` in PostgreSQL.

The datasource settings are in `src/main/resources/application.properties`. Set `DB_USERNAME` and `DB_PASSWORD` for your local PostgreSQL account before starting the application. The default username is `postgres` and the placeholder password is `change_me`.

Run `mvn spring-boot:run` from the project directory. The default HTTP port is 8080.

Run `mvn clean test` for the automated tests. Tests use an in-memory H2 database. PostgreSQL behavior should also be verified against a running PostgreSQL instance.

## API examples

| Method | Path | Purpose |
| --- | --- | --- |
| POST | /api/students | Create a student |
| GET | /api/students?page=0&size=20&query=anita | List students |
| GET, PUT, DELETE | /api/students/{id} | Read, update or delete a student |
| POST | /api/rooms | Create a room |
| GET | /api/rooms | List rooms |
| GET | /api/rooms/available?page=0&size=20 | List rooms with free beds |
| GET | /api/dashboard/occupancy | Get bed and occupancy totals |
| GET, DELETE | /api/rooms/{id} | Read or delete a room |
| PATCH | /api/rooms/{id}/capacity?capacity=4 | Change capacity |
| PUT | /api/students/{studentId}/assign/{roomId} | Assign or transfer a student |
| DELETE | /api/students/{id}/room | Vacate a room |

Student request body

```json
{"name":"Anita","email":"anita@example.com"}
```

Room request body

```json
{"roomNumber":101,"capacity":3}
```

The original /students and /rooms URL prefixes remain available.

## Project structure

Controllers expose HTTP endpoints, services coordinate business operations, repositories handle persistence, and DTOs define request and response shapes. Integration tests cover transfers, full rooms, repeated assignments and vacancy.

## Database queries

Room summaries use a grouped query to count assignments. Student search and available-room listings are paginated. A student room foreign-key index is declared in the JPA mapping for lookup and count operations.

The project imports the external properties file specified in `src/main/resources/application.properties`. Update that path to your local file. The external file should contain the PostgreSQL datasource settings.

## Additional modules

### Fees

Create a monthly fee for an existing student. The billing month must be the first day of the month.

POST /api/fees

    {"studentId":1,"billingMonth":"2026-09-01","amount":5000.00}

Record a partial or full payment with POST /api/fees/{id}/payments

    {"amount":2500.00}

Use GET /api/fees/outstanding, GET /api/fees/student/{studentId}, and GET /api/fees/{id}/payments for paginated results. Duplicate monthly fees and overpayments are rejected.

### Maintenance

POST /api/maintenance

    {"studentId":1,"description":"Leaking bathroom tap"}

PATCH /api/maintenance/{id}

    {"status":"IN_PROGRESS","assignedStaff":"Staff A"}

Statuses are OPEN, IN_PROGRESS and RESOLVED. GET /api/maintenance supports studentId, page and size parameters.

### Leave requests

POST /api/leaves

    {"studentId":1,"startDate":"2026-09-10","endDate":"2026-09-12","reason":"Family visit"}

PATCH /api/leaves/{id}/decision

    {"status":"APPROVED"}

Decisions can be APPROVED or REJECTED. GET /api/leaves supports studentId, page and size parameters.

### Allocation history

GET /api/allocations/history/student/{studentId} returns assignment, transfer and vacancy events with timestamps. Use page and size for pagination. History is recorded for changes made after this module is installed.

New tables are created by the existing Hibernate update setting. Existing records are not automatically backfilled into allocation history. Financial and history records retain student IDs after student deletion.

## Admin and student API views

Admin routes reuse the existing hostel services.

- GET /api/admin/dashboard
- /api/admin/students and /api/admin/rooms
- /api/admin/fees, /api/admin/maintenance and /api/admin/leaves
- GET /api/admin/allocations/history/student/{studentId}

Student routes use a student ID in the URL.

- GET /api/student/{studentId}/profile
- GET /api/student/{studentId}/room
- GET /api/student/{studentId}/fees
- GET /api/student/{studentId}/payments
- GET or POST /api/student/{studentId}/maintenance
- GET or POST /api/student/{studentId}/leaves
- GET /api/student/{studentId}/room-history

Student maintenance submission takes a description. Leave submission takes startDate, endDate and reason. List routes accept page and size.

These are backend API views. The student ID is supplied by the caller, and the route prefixes alone do not establish a signed-in identity or enforce portal access. No frontend screens are included.

## Admin profiles

POST /api/admin/profiles creates a profile with fullName, email and department.
GET /api/admin/profiles/{id} retrieves it. PUT /api/admin/profiles/{id} updates the same fields.
Profiles store business details only and do not create login accounts.
## Web interface

Start the Spring Boot application and open [Hostel Hub](http://localhost:8081/). Use the port configured in your external application.properties if it differs.

The Admin workspace includes the dashboard, students, rooms, fees, maintenance, leaves, allocation history and admin profiles. The Student workspace lets you select a student ID to view their records and submit maintenance or leave requests.

The interface is served from `src/main/resources/static` and calls the existing REST APIs on the same origin. No separate frontend installation is required. The student selector is a demo record selector and does not establish a signed-in identity.
