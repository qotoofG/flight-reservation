# Flight Reservation System

[![CI](https://github.com/qotoofG/flight-reservation/actions/workflows/ci.yml/badge.svg)](https://github.com/qotoofG/flight-reservation/actions/workflows/ci.yml)

## Overview

A RESTful flight reservation system built with Java 21 and Spring Boot. The application allows customers to search for available flights, create and manage reservations, and verify bookings through email. It also provides administrative functionality for managing flights and monitoring reservations.

The project demonstrates backend development concepts including REST API design, database persistence, authentication and authorization, transaction management, concurrency control, background processing, and automated API testing.

## Features

### Flight Management
- Search flights by departure and arrival airports and departure date.
- Support pagination for flight search results.
- Display only bookable flights: scheduled or delayed flights with available seats that depart more than 60 minutes from now (the booking cutoff).
- Interpret the departure date using the local calendar date at the departure airport.
- Retrieve detailed flight information.
- Create, update, delete, and cancel flights through administrative endpoints.
- Track flight statuses: `SCHEDULED`, `DELAYED`, `CANCELLED`, and `COMPLETED`.

### Booking Management
- Create reservations with passenger and contact information.
- Verify bookings through email verification codes.
- Retrieve bookings using a booking reference and the passenger's last name.
- Update booking and passenger information.
- Cancel bookings according to the cancellation rules.
- Mask passport numbers in booking responses.
- Validate passenger information and prevent duplicate active passport bookings for the same flight.

### Dynamic Pricing
- Calculate prices based on flight class.
- Apply price increases based on remaining seat availability.
- Apply an additional price increase when departure is within seven days.
- Display the price per passenger in flight search results before booking fees and taxes.
- Calculate the final booking total, including applicable fees and taxes, when a booking is started.

### Administrative Features
- Protect administrative endpoints using HTTP Basic Authentication.
- Manage flights and flight cancellations.
- Retrieve bookings using flight, date, and booking-status filters.
- Support pagination for administrative booking queries.

### API Documentation
- Interactive OpenAPI 3 documentation with Swagger UI, generated automatically from the controllers, request and response objects, and validation rules.
- Basic Authentication support in Swagger UI for trying the administrative endpoints.

### Email Verification
- Send booking verification codes using Gmail SMTP.
- Process email notifications asynchronously after successful database transactions.
- Use Mailpit to capture and inspect outgoing emails during local development.

## Technical Highlights
- **Transaction management:** Use transactional operations to maintain consistency during booking creation and cancellation.
- **Concurrency control:** Use database locking to protect seat availability and prevent conflicting simultaneous bookings.
- **Background processing:** Automatically complete flights based on arrival times.
- **Booking expiration:** Expire unverified pending bookings and release their reserved seats.
- **Asynchronous processing:** Send verification emails after successful transaction commits.
- **Data validation:** Validate request data and passenger information.
- **Time zone handling:** Account for airport-specific time zones when handling departure dates and flight schedules.
- **Pagination:** Support paginated flight search and administrative booking retrieval.
- **API documentation:** Generate OpenAPI 3 documentation and an interactive Swagger UI with springdoc, including a Basic Authentication scheme for the administrative endpoints.

## Technologies
- Java 21
- Spring Boot 4.1.2
- Spring Data JPA
- Hibernate
- Spring Security
- Spring Mail
- Bean Validation
- springdoc OpenAPI (Swagger UI)
- Lombok
- PostgreSQL
- Maven
- Gmail SMTP
- Mailpit
- Postman

## Quick Start

### Prerequisites
- Java 21
- PostgreSQL
- Maven
- Mailpit (for local email testing)

### 1. Clone the Repository

```bash
git clone https://github.com/qotoofG/flight-reservation.git
cd flight-reservation
```

### 2. Create the Database

Create a PostgreSQL database named `flightReservation`:

```sql
CREATE DATABASE "flightReservation";
```

### 3. Configure the Application

Review the application configuration files and provide the required database connection details and administrative credentials.

Keep sensitive credentials outside version control.

See [Configuration](#configuration) for additional details.

### 4. Start Mailpit

For local development, Mailpit captures outgoing verification emails.

The development profile uses:
- SMTP host: `localhost`
- SMTP port: `1025`
- Web interface: `http://localhost:8025`

Make sure Mailpit is running before testing email verification.

### 5. Run the Application

Start the application using the development profile:

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

The application runs at:

```text
http://localhost:8080
```

Interactive API documentation (Swagger UI) is available at:

```text
http://localhost:8080/swagger-ui/index.html
```

## Running with Docker

The application and its PostgreSQL database can be started together with Docker Compose. No local Java, Maven, or PostgreSQL installation is required.

### Prerequisites

- Docker Desktop (includes Docker Compose)
- A Gmail account with an App Password (requires 2-Step Verification on the Google account) for sending verification emails

### Services

| Service | Image | Port | Purpose |
|---|---|---|---|
| `db` | `postgres:18` | 5432 | PostgreSQL database with a health check and a persistent named volume |
| `app` | Built from the `Dockerfile` | 8080 | Spring Boot application, started after the database is healthy |

The Docker image is built in two stages: Maven builds the application on Java 21, and the final image runs it on a Java 21 JRE. Tests are skipped during the image build and run in the [CI workflow](#continuous-integration).

### 1. Configure Environment Variables

Create a `.env` file in the project root directory with the following variables:

```properties
DB_NAME=flightReservation
DB_USER=your_database_username
DB_PASSWORD=your_database_password

MAIL_USERNAME=your_gmail_address
MAIL_PASSWORD=your_gmail_app_password

INITIAL_ADMIN_EMAIL=your_admin_email
INITIAL_ADMIN_FIRST_NAME=your_first_name
INITIAL_ADMIN_LAST_NAME=your_last_name
INITIAL_ADMIN_PASSWORD=your_admin_password
```

- `DB_*` configure the PostgreSQL container and the application's connection to it.
- `MAIL_*` are the Gmail address and App Password used to send verification emails.
- `INITIAL_ADMIN_*` define the first administrator account. It is created on the first startup if it does not already exist.

The `.env` file is listed in `.gitignore`. Do not commit it or share its values.

### 2. Build and Start the Containers

From the project root, run:

```bash
docker compose up --build -d
```

The first build downloads dependencies and can take a few minutes.

### 3. Verify the Containers

```bash
docker compose ps
```

View the application logs:

```bash
docker compose logs -f app
```

### 4. Access the Application

- Application: `http://localhost:8080`
- Swagger UI: `http://localhost:8080/swagger-ui/index.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`

For the administrative endpoints, log in with `INITIAL_ADMIN_EMAIL` as the username and `INITIAL_ADMIN_PASSWORD` as the password.

### 5. Stop and Restart

```bash
docker compose down
```

This stops and removes the containers and network while preserving the database volume.

To start again:

```bash
docker compose up -d
```

After changing the code, rebuild the image:

```bash
docker compose up --build -d
```

### Database Persistence

PostgreSQL data is stored in the Docker named volume `postgres_data`, so records survive container recreation.

**Warning:** `docker compose down -v` also removes the volume and permanently deletes the database data.

### Email in Docker

The Docker setup sends verification emails through Gmail SMTP using `MAIL_USERNAME` and `MAIL_PASSWORD`. If these are missing or invalid, the application still starts and bookings can be created, but verification emails are not delivered, so those bookings cannot be verified. The failure is written to the application log.

To test the email flow without Gmail, run the application locally with the `dev` profile and Mailpit (see [Quick Start](#quick-start)). The Postman collection reads verification codes from Mailpit, so run it against the local setup, not the Docker setup.

### Troubleshooting

- **Port 5432 or 8080 already in use:** stop the local service using it, or change the left-hand port number in `compose.yaml`.
- **The `app` container exits right after starting:** run `docker compose logs app`. A missing `INITIAL_ADMIN_*` value is the most common cause.

## Configuration

The application uses Spring Boot configuration profiles to separate development settings from other environments.

### Database
Configure the PostgreSQL connection details, including:
- Database URL
- Database username
- Database password

### Administrative Credentials
Configure the administrator credentials used by Spring Security.

Administrative endpoints use HTTP Basic Authentication.

### Email Configuration
The application integrates with Gmail SMTP for sending booking verification emails.

For local development, the `dev` profile overrides the SMTP configuration to use Mailpit instead:

- SMTP host: `localhost`
- SMTP port: `1025`
- Mailpit interface: `http://localhost:8025`

## API Endpoints

The API is organized into four main endpoint groups:

- `/flights` - Search flights and retrieve flight details (Public).
- `/bookings` - Create, verify, retrieve, update, and cancel bookings (Public).
- `/admin/flights` - Create, update, delete, and cancel flights (Admin).
- `/admin/bookings` - Retrieve and filter bookings (Admin).

Administrative endpoints require HTTP Basic Authentication.

For request and response details, see [API Documentation](#api-documentation).

## API Documentation

Interactive API documentation is generated automatically with springdoc-openapi and is available while the application is running:

- Swagger UI: `http://localhost:8080/swagger-ui/index.html`
- OpenAPI description (JSON): `http://localhost:8080/v3/api-docs`


### Trying the Endpoints
- Public endpoints (`/flights`, `/bookings`) can be tried directly with **Try it out**. No login is needed.
- For administrative endpoints (`/admin/**`), click **Authorize**, enter the administrator email as the username and the administrator password, and then send requests.

The documentation is generated from the controllers, request and response objects, and validation rules, so it stays consistent with the code. Swagger UI is used for exploring the API, and the Postman collection (see [Testing](#testing)) is used for automated testing.

## Business Rules

### Flight Availability
- Only scheduled and delayed flights can be booked.
- Flights must have available seats.
- Bookings are not permitted within 60 minutes of departure.
- Flight departure dates are interpreted using the departure airport's local time zone.

### Booking Verification
- A verification code is required to confirm a booking.
- Verification codes expire after 10 minutes.
- Customers have a limited number of verification attempts.
- Pending bookings reserve seats until they are verified or expire.
- Expired pending bookings are cancelled and their reserved seats are released.

### Pricing
- Flight class affects the base ticket price.
- Remaining seat availability affects dynamic pricing.
- An additional price increase applies to departures within seven days.
- Booking fees and taxes are included in the final booking total.

### Cancellation and Refund Eligibility
- Refund eligibility is based on whether the booking is cancelled within 24 hours of its creation.
- The API reports refund eligibility but does not process actual refunds because payment processing is not implemented in v1.

## Testing

### Postman Collection

The `postman/` directory contains:
- `Flight-Reservation-API.postman_collection.json`
- `Flight-Reservation-Local.postman_environment.json`

To run the API tests:

1. Import the collection into Postman.
2. Import the local environment template.
3. Select the **Flight Reservation – Local** environment.
4. Configure your local administrative credentials.
5. Start the Spring Boot application and Mailpit.
6. Run the regular collection using Postman Collection Runner.

The collection covers:
- Public flight search and flight details.
- Booking creation and email verification.
- Booking retrieval, updates, and cancellation.
- Dynamic pricing.
- Administrative flight management.
- Administrative booking filters and pagination.
- Authentication, authorization, validation, and error handling.

The optional concurrency tests are kept separate from the regular collection run.

### Concurrency Testing

The project includes a shell script for testing simultaneous booking requests:

```text
scripts/
└── concurrency/
    └── parallel-booking-test.sh
```

Two scenarios are supported:

**1. Parallel Last-Seat Bookings**

Simulates two customers attempting to reserve the same remaining seat. Only one booking should succeed.

**2. Parallel Same-Passport Bookings**

Simulates two simultaneous booking requests using the same passport number for the same flight. The API should prevent duplicate active passenger bookings.

Make the script executable:

```bash
chmod +x scripts/concurrency/parallel-booking-test.sh
```

Run the last-seat scenario:

```bash
./scripts/concurrency/parallel-booking-test.sh last-seat <FLIGHT_ID>
```

Run the same-passport scenario:

```bash
./scripts/concurrency/parallel-booking-test.sh same-passport <FLIGHT_ID>
```

Replace `<FLIGHT_ID>` with the ID of the corresponding test flight created through the Postman setup requests.

These tests require the application and PostgreSQL to be running.

## Continuous Integration

GitHub Actions runs automated checks on every push and on pull requests targeting `main`.

The workflow is defined in `.github/workflows/ci.yml` (workflow name: **Flight Reservation CI**) and contains one job, **Build and Test**, which runs on `ubuntu-latest`.

### Triggers

- Pushes to any branch.
- Pull requests targeting the `main` branch.

### Environment

- Java 21 (Temurin) with Maven dependency caching.
- A PostgreSQL 18 service container with a health check. It uses CI-only credentials that are independent of any local or Docker database.

### Steps

1. **Checkout:** retrieves the source code.
2. **Set up Java 21:** configures the Java environment and the Maven cache.
3. **Code formatting:** `./mvnw spotless:check` verifies the Java formatting (Google Java Format).
4. **Build and test:** `./mvnw clean verify` compiles the application and runs the tests.
5. **Static analysis:** `./mvnw spotbugs:check` runs SpotBugs. Exclusions are configured in `config/spotbugs/spotbugs-exclude.xml`.
6. **Test reports:** the Surefire reports are uploaded as the `test-reports` artifact, even when an earlier step fails.

### Current Test Coverage

The automated test suite currently contains the Spring Boot application-context smoke test, which verifies that the application starts and connects to PostgreSQL. API behavior is covered by the Postman collection and the concurrency script (see [Testing](#testing)). Unit and integration tests are planned for a future version.

### Running the Checks Locally

```bash
./mvnw spotless:apply     # fix formatting
./mvnw spotless:check     # verify formatting
./mvnw clean verify       # build and run tests
./mvnw spotbugs:check     # static analysis
```

The test step starts the application, so it needs a reachable PostgreSQL database configured the same way as for the application.

## Security
- Administrative endpoints are protected using Spring Security and HTTP Basic Authentication.
- Public flight and customer booking endpoints do not require authentication.
- Retrieving, updating, and cancelling an existing booking require the booking reference and passenger's last name.
- Booking verification requires the booking reference and verification code.
- Passport numbers are masked in booking responses.
- Sensitive configuration values should not be committed to version control.
- The OpenAPI specification and Swagger UI are publicly accessible in this version. Although administrative endpoints remain protected by HTTP Basic Authentication, the documentation exposes the API structure. For production deployments, access to API documentation should be reviewed and potentially restricted.

Additional improvements are planned for future versions.

## Project Structure

```text
flight-reservation/
├── .github/
│   └── workflows/
│       └── ci.yml                      # GitHub Actions CI workflow
├── .mvn/                               # Maven wrapper configuration
├── config/
│   └── spotbugs/
│       └── spotbugs-exclude.xml        # SpotBugs exclusions
├── postman/
│   ├── Flight-Reservation-API.postman_collection.json
│   └── Flight-Reservation-Local.postman_environment.json
├── scripts/
│   └── concurrency/
│       └── parallel-booking-test.sh    # Parallel booking tests
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/
│   │   │       └── flightreservation/
│   │   │           ├── config/
│   │   │           ├── controller/
│   │   │           ├── dto/
│   │   │           ├── entity/
│   │   │           ├── enums/
│   │   │           ├── event/
│   │   │           ├── exception/
│   │   │           ├── listener/
│   │   │           ├── mapper/
│   │   │           ├── repository/
│   │   │           ├── scheduler/
│   │   │           ├── security/
│   │   │           ├── service/
│   │   │           └── util/
│   │   └── resources/
│   │       ├── application.properties
│   │       └── application-dev.properties
│   └── test/
├── .dockerignore
├── .gitattributes
├── .gitignore
├── compose.yaml                        # Docker Compose: application + PostgreSQL
├── Dockerfile                          # Multi-stage build (Maven, then JRE 21)
├── mvnw
├── mvnw.cmd
├── pom.xml
└── README.md
```

## Author

**Qutouf Ghawanmeh**

- GitHub: [https://github.com/qotoofG](https://github.com/qotoofG)
- LinkedIn: [Qutouf Ghawanmeh](https://www.linkedin.com/in/qutouf-ghawanmeh-8b709a233/)