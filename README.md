# OrbitBook

OrbitBook is a CptS 422 Spring MVC application for reserving satellite payload
space on rideshare launches. It supports account registration and login,
launch browsing, pricing and booking, a one-time quiz discount, manifest
operations, and compliance review.

## Team

- Team NO
- Omar Adil
- Nathaniel Gaines
- Maximus Upton

## Requirements

- Java 17 or newer
- No separate Maven installation is required; the repository includes the
  Maven Wrapper.

## Run locally

From the repository root:

**Windows**

```powershell
.\mvnw.cmd spring-boot:run
```

**macOS or Linux**

```shell
./mvnw spring-boot:run
```

When startup completes, open [http://localhost:8080](http://localhost:8080).
The home page redirects to the bookings page.

Run the Maven test phase with `.\mvnw.cmd test` on Windows or `./mvnw test` on
macOS/Linux.

`test` also runs the Playwright browser tests, which download a browser on the
first run. To run only those tests, or to skip them (in PowerShell, put quotes
around the `-D` option):

```shell
./mvnw test -Dgroups=system
./mvnw test -DexcludedGroups=system
```

Load tests need [k6](https://k6.io). Start the application, then run one flow in
a second terminal. Restart the application before running the other flow.

```shell
k6 run k6/money-flow.js
k6 run k6/browse-flow.js
```

Run mutation testing on the service layer with PIT:

```shell
./mvnw test-compile org.pitest:pitest-maven:mutationCoverage
```

The HTML report is written to `target/pit-reports`.

## Using the application

- **Bookings** (`/bookings`): view bookings, filter by customer, request a
  quote, create a booking, pay its balance, cancel it, or rebook after a
  qualifying launch delay. The current booking endpoints do not require login.
- **Register / Log in** (`/register`, `/login`): create a customer account or
  sign in. Five consecutive failed password attempts lock an account.
- **Profile** (`/profile`): while signed in, update name/email or change the
  password using the current password.
- **Launches** (`/launches`): while signed in, browse launch status, delay,
  capacity, used mass, and remaining mass.
- **Quiz** (`/quiz`): while signed in, order five Apollo timeline events. A
  perfect score earns a one-time 5% discount that is applied automatically
  to the next booking made in that account's session.
- **Manifest manager** (`/manifest`): manager accounts can review bookings,
  inspect launch manifests, bump the lowest-priority active booking, delay a
  launch, or scrub it. Manager operations enforce the manager role in the
  service layer.
- **Compliance reviews** (`/compliance`): review pending compliance bookings.
  These endpoints currently do not enforce sign-in or a compliance-officer
  role; do not expose this demo application as a production service.

The startup setup creates example launch/customer/compliance data and a
development manifest-manager account. The manager demo account is defined by
`setup/ManagerSetup.java`; its hard-coded development credentials must be
changed before any non-demo deployment. Self-registration creates CUSTOMER
accounts only.

## Database

The application uses an in-memory H2 database, so data resets on restart.

- H2 console: [http://localhost:8080/h2-console](http://localhost:8080/h2-console)
- JDBC URL: `jdbc:h2:mem:orbitbook`
- User name: `sa`
- Password: leave blank

## Project structure

- `src/main/java/org/cpts422/orbitbook/controllers` — Spring MVC endpoints
- `src/main/java/org/cpts422/orbitbook/entities` — JPA entities and enums
- `src/main/java/org/cpts422/orbitbook/repositories` — Spring Data repositories
- `src/main/java/org/cpts422/orbitbook/services` — business rules and
  application workflows
- `src/main/java/org/cpts422/orbitbook/setup` — sample data and scheduled
  compliance-review expiry
- `src/main/resources/templates` — Thymeleaf pages and shared fragments
- `src/main/resources/application.properties` — application and H2 settings

The final requirements specification, business rules, use cases, and sprint
report are in
[`docs/OrbitBook-Project-Spec-and-Sprint-Report.pdf`](docs/OrbitBook-Project-Spec-and-Sprint-Report.pdf);
the editable source is
[`docs/OrbitBook-Project-Spec-and-Sprint-Report.md`](docs/OrbitBook-Project-Spec-and-Sprint-Report.md).

## Demo/security limitations

This is a course-project demo, not a production deployment. Passwords use
salted SHA-256 rather than a production password-hashing algorithm; there is
no account recovery or administrator unlock flow; bookings do not currently
enforce ownership; and compliance review lacks role-based authorization.
Review these limitations before demonstrating or exposing the application.
