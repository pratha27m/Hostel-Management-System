# Hostel Management System

Hostel Hub is a Java 21 and Spring Boot application for managing students, rooms, fees and hostel requests. It includes a browser interface and REST APIs backed by PostgreSQL.

## Features

| Workspace | Features |
| --- | --- |
| Admin | Occupancy dashboard, student records and search, rooms and capacity, allocation and transfers, fees and payments, maintenance, leave decisions, allocation history and admin profiles |
| Student | Profile, assigned room, fees, payment history, maintenance requests, leave requests and room history |

Room allocation and payment updates use transactions. The application checks room capacity, rejects duplicate monthly fees and prevents payments exceeding a fee balance.

## Run locally

1. Install Java 21, Maven and PostgreSQL.
2. Create a PostgreSQL database named `hostel_db`.
3. Create an external `application.properties` file and point the project import at its location.
4. Start the application with `mvn spring-boot:run` or run `HostelManagementSystemApplication` in IntelliJ.
5. Open the application in your browser. The default port is 8080. If you set `server.port=8081`, open [Hostel Hub](http://localhost:8081/).

The project file `src/main/resources/application.properties` contains the external configuration import. For example:

```properties
spring.config.import=file:D:/Hostel_Config/application.properties
```

Use your actual file path. An example external configuration is:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/hostel_db
spring.datasource.username=postgres
spring.datasource.password=YOUR_PASSWORD
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
server.port=8081
```

Replace the placeholder with the password for your local database account. Keep the external file outside the repository. Hibernate's update setting creates or updates tables on startup.

## Web interface

The interface is served from `src/main/resources/static/` by Spring Boot. No separate frontend installation is required.

- Select **Admin** to use the dashboard and management forms.
- Select **Student**, enter an existing student ID and select **Open** to view that student's records and submit requests.

The student selector uses a supplied ID. The application does not yet implement signed-in accounts or enforce role-specific access. Use the interface with local demo data.

## REST API examples

| Method | Path | Purpose |
| --- | --- | --- |
| GET | /api/admin/dashboard | Admin summary |
| POST, GET | /api/admin/students | Create or list students |
| GET, PUT, DELETE | /api/admin/students/{id} | Read, update or delete a student |
| PUT | /api/admin/students/{studentId}/assign/{roomId} | Assign or transfer a student |
| DELETE | /api/admin/students/{id}/room | Vacate a room |
| POST, GET | /api/admin/rooms | Create or list rooms |
| GET | /api/admin/rooms/available | List rooms with free beds |
| PATCH | /api/admin/rooms/{id}/capacity?capacity=4 | Change room capacity |
| POST | /api/admin/fees | Create a monthly fee |
| POST | /api/admin/fees/{id}/payments | Record a payment |
| GET | /api/admin/fees/outstanding | List outstanding fees |
| GET, PATCH | /api/admin/maintenance and /api/admin/maintenance/{id} | List or update maintenance requests |
| GET | /api/admin/leaves | List leave requests |
| PATCH | /api/admin/leaves/{id}/decision | Decide a leave request |
| GET | /api/admin/allocations/history/student/{studentId} | View allocation history |
| POST, GET, PUT | /api/admin/profiles and /api/admin/profiles/{id} | Create, read or update admin profiles |
| GET | /api/student/{studentId}/profile | View student profile |
| GET | /api/student/{studentId}/room | View assigned room |
| GET | /api/student/{studentId}/fees | View fees |
| GET | /api/student/{studentId}/payments | View payments |
| GET, POST | /api/student/{studentId}/maintenance | List or submit maintenance requests |
| GET, POST | /api/student/{studentId}/leaves | List or submit leave requests |
| GET | /api/student/{studentId}/room-history | View room history |

List endpoints that return pages accept `page` and `size`. Student listing also accepts `query` for name or email search. The original API routes remain available.

### Example request bodies

Create a student:

```json
{"name":"Anita Sharma","email":"anita@example.com"}
```

Create a room:

```json
{"roomNumber":101,"capacity":3}
```

Create a fee using the returned student ID and the first day of the billing month:

```json
{"studentId":1,"billingMonth":"2026-09-01","amount":5000}
```

Record a payment:

```json
{"amount":2500}
```

Submit a student maintenance request:

```json
{"description":"Leaking bathroom tap"}
```

Submit a student leave request:

```json
{"startDate":"2026-09-10","endDate":"2026-09-12","reason":"Family visit"}
```

Use IDs returned by the API in subsequent requests.

## Tests

Run `mvn clean test` from the project directory. Automated tests use an in-memory H2 database and cover hostel services and API routes. Run the application against PostgreSQL to verify your local database configuration.

## Project layout

- `src/main/java/com/HostelManagementSystem/controller` — HTTP endpoints
- `src/main/java/com/HostelManagementSystem/service` — Business operations
- `src/main/java/com/HostelManagementSystem/repository` — Data access
- `src/main/java/com/HostelManagementSystem/entity` and `dto` — Persistence and request/response models
- `src/main/resources/static` — Browser interface
- `src/test` — Automated tests and test configuration

