# Flight Reservation System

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
├── docs/
│   └── images/
│       └── swagger-ui.png
├── postman/
│   ├── Flight-Reservation-API.postman_collection.json
│   └── Flight-Reservation-Local.postman_environment.json
├── scripts/
│   └── concurrency/
│       └── parallel-booking-test.sh
├── src/
│   └── main/
│       ├── java/
│       │   └── com/
│       │       └── flightreservation/
│       │           ├── config/
│       │           ├── controller/
│       │           ├── dto/
│       │           ├── entity/
│       │           ├── enums/
│       │           ├── event/
│       │           ├── exception/
│       │           ├── listener/
│       │           ├── mapper/
│       │           ├── repository/
│       │           ├── scheduler/
│       │           ├── security/
│       │           ├── service/
│       │           └── util/
│       └── resources/
├── pom.xml
└── README.md
```

## Author

**Qutouf Ghawanmeh**

- GitHub: [https://github.com/qotoofG](https://github.com/qotoofG)
- LinkedIn: [Qutouf Ghawanmeh](https://www.linkedin.com/in/qutouf-ghawanmeh-8b709a233/)