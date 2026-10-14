# OrbitBook

Team Name: NO

Team Members: Omar Adil, Nathaniel Gaines, Maximus Upton

CptS 422 project. OrbitBook lets satellite operators reserve payload space on rideshare
launches. Prices are calculated from mass, size and target orbit, with discounts, deposits,
cancellation fees and delay refunds handled by the business rules (BR1 to BR10).

## Running it

Requires Java 17 or newer.

```
./mvnw spring-boot:run
```

Windows: `mvnw.cmd spring-boot:run`

Then open http://localhost:8080. The H2 console is at http://localhost:8080/h2-console
(JDBC URL `jdbc:h2:mem:orbitbook`, user `sa`, no password).

Sample launches are loaded on startup by `setup/InitialSetup.java`.
