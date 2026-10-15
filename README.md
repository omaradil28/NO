# OrbitBook

OrbitBook is a Spring MVC application for booking satellite payload space on
rideshare launches. It supports pricing quotes, bookings and payments,
cancellations and rebooking, and a compliance-review workflow.

## Team

- Omar Adil
- Nathaniel Gaines
- Maximus Upton

Course project for CptS 422.

## Requirements

- Java 17 or newer
- No separate Maven installation is required; this project includes the Maven
  Wrapper.

## Run locally

From the repository root, start the Spring Boot application:

**Windows**

```powershell
.\mvnw.cmd spring-boot:run
```

**macOS or Linux**

```shell
./mvnw spring-boot:run
```

When startup completes, open [http://localhost:8080](http://localhost:8080).
The home page redirects to the bookings screen.

To run Maven's test phase (the current repository has no checked-in test
sources):

**Windows**

```powershell
.\mvnw.cmd test
```

**macOS or Linux**

```shell
./mvnw test
```

## Available screens

- **Bookings** (`/bookings`): view bookings, filter by customer, request a
  price quote, create a booking, pay its balance, cancel it, or rebook it to a
  different launch.
- **Compliance reviews** (`/compliance`): review pending compliance bookings,
  approve or reject them. A scheduled check releases reviews that have passed
  their deadline.

The application seeds example launch and user records at startup. Seed users
represent a customer, launch manifest manager, and compliance officer; these
records are sample data and do not provide login or role-based access control.
The sample launches include scheduled, delayed, and scrubbed examples.

## Database

The application uses an in-memory H2 database. Its data is reset when the
application restarts.

- H2 console: [http://localhost:8080/h2-console](http://localhost:8080/h2-console)
- JDBC URL: `jdbc:h2:mem:orbitbook`
- User name: `sa`
- Password: leave blank

## Project structure

- `src/main/java/org/cpts422/orbitbook/controllers` — Spring MVC endpoints
- `src/main/java/org/cpts422/orbitbook/entities` — JPA entities and enums
- `src/main/java/org/cpts422/orbitbook/repositories` — Spring Data repositories
- `src/main/java/org/cpts422/orbitbook/services` — booking, pricing,
  cancellation, launch, and compliance logic
- `src/main/java/org/cpts422/orbitbook/setup` — startup sample data and the
  compliance-review scheduler
- `src/main/resources/templates` — Thymeleaf pages
- `src/main/resources/application.properties` — application and H2 settings

## Pricing and booking notes

The current pricing implementation calculates a base price from payload mass,
adds a surcharge for size units beyond the first, applies an orbit multiplier,
then applies eligible loyalty, quiz, and Friday discounts. A booking charges
20% upfront; the remaining balance and cancellation refund are handled by the
booking and cancellation services.

For implementation details, see `PricingServiceImpl`,
`BookingServiceImpl`, and `CancellationServiceImpl` under
`src/main/java/org/cpts422/orbitbook/services`.
