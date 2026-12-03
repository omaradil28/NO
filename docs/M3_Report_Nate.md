# OrbitBook – Milestone 3 report sections: customer flows

## System testing

**What I tested.** The customer flows: request a quote (UC-05), create a booking (UC-06), pay the balance (UC-07), cancel (UC-08), rebook after a delay (UC-09), the timeline quiz (UC-10), and viewing and filtering bookings (UC-16).

**How.** Playwright for Java drives a real Chromium browser against the whole application. `@SpringBootTest` starts the app on a random port with the in-memory H2 database and the normal startup data. There is one test class per use case, nested classes per flow, a `@DisplayName` with the test ID on every test, and `@Tag("system")` on the classes so they can be run or skipped separately.

**Locators.** I find elements by ARIA role and accessible name first, then by label or text. The booking form and the quiz did not give their fields accessible names, so I added `<label>` elements to `bookings.html` and an `aria-label` to the quiz selects instead of falling back to CSS selectors.

**Waiting and isolation.** There is no `Thread.sleep`; Playwright's assertions wait until the condition is true. Each test gets a fresh browser context, so no cookies are shared. The database is shared, so each test that books something uses its own unique customer name (and its own account for the quiz) and only looks at its own row. Payloads are small so launch capacity never fails a test by accident. The full set passed twice in a row, once with class and method order shuffled.

**Result.** 40 system tests, 40 passing.

| Use case | System tests |
|---|---|
| UC-05 Request booking quote | 8 |
| UC-06 Create payload booking | 8 |
| UC-07 Pay booking balance | 4 |
| UC-08 Cancel booking | 6 |
| UC-09 Rebook after launch delay | 4 |
| UC-10 Take Apollo timeline quiz | 7 |
| UC-16 View and filter bookings | 3 |

**Thread coverage.** 40 of 41 threads (98%) have a passing Playwright test. Counted by use case flow, 23 of 24 flows (96%) are covered. The one missing is UC-07 A3, paying after the due date.

**Business rule coverage.** 9 of the 10 Milestone 0.2 rules (90%) have a passing system test; the missing one is the Friday discount. In the specification's numbering, 13 of the 15 booking rules are covered: BR-01 to BR-05, BR-07, BR-08 and BR-10 to BR-15.

**What these tests do not cover.**
- BR-09 (paying after the due date cancels the booking) needs the date to move forward, which a browser test cannot do. It is covered by a unit test.
- BR-06 (Friday discount) depends on the day the test runs, because the server uses today's date. The tests adjust the expected price on Fridays, but no test can force that day. It is covered by unit tests.
- BR-10: the startup data only allows the 10% and 30% fee tiers to be reached in a browser. The 60% and 90% tiers are covered by unit tests.

## Performance testing

I wrote two k6 scripts: a money flow (quote, book, pay, cancel) and a browse flow (log in, launches, bookings, quiz). Both ramp to 10 virtual users over 30 s, hold for 1 minute and ramp down over 30 s.

| Metric | Threshold | Money flow | Browse flow |
|---|---|---|---|
| p50 | – | 10.36 ms | 4.20 ms |
| p95 | under 500 ms | 220.55 ms | 10.08 ms |
| Error rate | under 1% | 0.00% | 0.00% |
| Requests per second | – | 45.3 | 44.4 |
| App CPU (average / max) | – | 11.6% / 24.8% | 1.0% / 1.9% |
| App memory (average / max) | – | 537 / 644 MB | 266 / 284 MB |

All thresholds passed. Test machine: Intel Core Ultra 9 185H, 15.5 GB RAM, Windows 11, on battery. The money flow's p95 is much higher than its median, most likely because every action redirects to the bookings page, which lists all bookings and grows during the run. Details are in `M3_Performance_Nate.md`.

## Lessons learned

- Writing browser tests showed that the forms had no accessible names. Adding labels made the tests simpler and also helps screen reader users.
- Unit tests could set today's date, but system tests could not, so date rules are better tested at the unit level.
- Checking the exact exception message is stricter than only checking that something was thrown: the test now fails if the wrong rule rejects the input.
- The app shows errors on a normal page with status 200, so both the browser tests and the k6 checks have to read the page text.
- One system test run had a timeout because the laptop went to standby in the middle of it. Looking at the log and the Windows event times showed it was not a bug in the app or the test.
- Load testing found something the other tests could not: a page that works fine with a few bookings gets heavier as bookings pile up.

## Bugs found

| What | Found by | Symptom | Status |
|---|---|---|---|
| Session id appears in the URL | System test UC-10-ST-03 | A visitor opening `/quiz` is redirected to `/login;jsessionid=...`, so the session id can end up in browser history or logs | Observed, not fixed |
