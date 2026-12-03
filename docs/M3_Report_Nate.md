# OrbitBook – Milestone 3 report sections: customer flows

## Feedback log: Milestone 2 (booking, pricing, cancellation and quiz tests)

| Review | Comment | What we changed | Where |
|---|---|---|---|
| Milestone 2 | "Broad AssertThrows. Please fix this" | Every error test now checks the exact exception type and its message | `PricingServiceImplTest`, `CancellationServiceImplTest`, `BookingServiceImplTest`, `BookingServiceCancelRebookTest`, `QuizServiceImplTest` |
| Milestone 2 | Test case format: "Did you even read the instructions?" | Rebuilt the test case tables so each row also names its business rule and JUnit method | `docs/M3_TestCases_Nate.md` |
| Milestone 2 | Test case traceability (marked down, no comment) | Added the business rule and JUnit method to every row, and a matrix from use case to unit and system tests | `docs/M3_TestCases_Nate.md`, traceability matrix |
| Milestone 2 | Stubbing, steps and expected results: "I could not see this anywhere in the report" | Each row lists what the mocks return, numbered steps and expected results. These tables belong inside the final report itself, not only in the repository | `docs/M3_TestCases_Nate.md`, to be placed in the final report |

## Mutation testing: pricing, cancellation, booking and quiz services

PIT 1.15.8 with the team's setup in `pom.xml`, run on 2 December 2026 on this branch combined with `main`.

| Class | Without `MutationKillingTest` | With it |
|---|---|---|
| PricingServiceImpl | 30 of 30 killed (100%) | 30 of 30 (100%) |
| CancellationServiceImpl | 22 of 23 (96%) | 22 of 23 (96%) |
| BookingServiceImpl | 59 of 65 (91%) | 65 of 65 (100%) |
| QuizServiceImpl | 26 of 27 (96%) | 27 of 27 (100%) |

**Mutants my unit tests alone did not kill.** `MutationKillingTest`, added to `main` by the team, kills all of these.

| Where | What PIT changed | What it showed |
|---|---|---|
| `BookingServiceImpl` lines 73, 75, 76, 78, 79 | Removed the calls that store the customer name, mass, size, export-controlled flag and hazardous flag on a new booking | The create-booking tests did not check that these request values were saved |
| `BookingServiceImpl` line 108 | Removed setting the refund to 0 when a late payment cancels the booking | The late-payment test did not check the refund, which is already 0 on a new booking |
| `QuizServiceImpl` line 105 | Made `findUser` return null | No test checked that the saved quiz result belongs to the user |

**Equivalent mutant.** `CancellationServiceImpl` line 38 changes `refund < 0` to `refund <= 0`. The two only differ when the refund is exactly 0, and then the line sets it to 0, which it already is. No test can tell them apart.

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

### Threads

A path is a flow of the use case in the specification. Every thread assumes the app has just started with its sample data. Prices are before the Friday discount; on a Friday the expected price is 2% lower.

| Thread | Path | Preconditions | Inputs | Expected output |
|---|---|---|---|---|
| UC-05-ST-01 | Main | Seeded launches | New customer, 100 kg, 1U, LEO; Get quote | Quote of $1,000,000.00 |
| UC-05-ST-02 | Main | Seeded launches | 100 kg, 2U, GTO; Get quote | Quote of $1,725,000.00 |
| UC-05-ST-03 | Main | Seeded launches | 100.2 kg, 1U, LEO; Get quote | Billed as 101 kg: $1,010,000.00 |
| UC-05-ST-04 | Main | Maxar has 3 completed launches | Customer Maxar, 100 kg, 1U, LEO | Quote of $850,000.00 |
| UC-05-ST-05 | Main | Customer has no bookings | 10 kg, 1U, LEO; Get quote | Quote of $100,000.00 and no booking is created |
| UC-05-ST-06 | A1 | Form posted directly (browser blocks 0) | 0 kg, 1U, LEO | "Payload mass must be greater than 0 kg" |
| UC-05-ST-07 | A1 | Form posted directly (browser blocks 0) | 10 kg, 0U, LEO | "Payload size must be at least 1U" |
| UC-05-ST-08 | A2 | Form posted directly (not in the list) | 10 kg, 1U, orbit MARS | "Unknown orbit: MARS" |
| UC-06-ST-01 | Main | Falcon Rideshare 12 launches in 200 days | 10 kg, 1U, LEO; Book | Booking created; total 100,000.00, paid 20,000.00, due in 110 days, PENDING |
| UC-06-ST-02 | Main, step 5 | Seeded launches | 1 kg on Falcon 12, export-controlled ticked | Compliance PENDING with a deadline |
| UC-06-ST-03 | Main, step 5 | Seeded launches | 1 kg on Falcon 12, hazardous ticked | Compliance PENDING with a deadline |
| UC-06-ST-04 | Main | Transporter 15 launches in 45 days | 1 kg on Transporter 15; Book | Balance due today |
| UC-06-ST-05 | A1 | Vega C Flight 4 is scrubbed | 1 kg on Vega C Flight 4; Book | "This launch has been scrubbed"; no booking |
| UC-06-ST-06 | A1 | Falcon Rideshare 9 already launched | 1 kg on Falcon Rideshare 9; Book | "This launch is no longer taking bookings"; no booking |
| UC-06-ST-07 | A2 | Falcon 12 carries at most 500 kg | 501 kg on Falcon 12; Book | "Booking declined: only ... kg of capacity left"; no booking |
| UC-06-ST-08 | A3 | Browser size limit removed | 1 kg, 0U on Falcon 12; Book | "Payload size must be at least 1U"; no booking |
| UC-07-ST-01 | Main | Pending booking on Falcon 12 | Pay balance | "Balance paid."; PAID; paid equals total |
| UC-07-ST-02 | Main | Pending booking due today (Transporter 15) | Pay balance | "Balance paid."; PAID |
| UC-07-ST-03 | A1 | Booking already paid | Pay balance again | "Only pending bookings have a balance to pay"; stays PAID |
| UC-07-ST-04 | A2 | Export-controlled booking in review | Pay balance | "Compliance review must be approved before the balance can be paid"; stays PENDING |
| UC-07-ST-05 | A3 | Pending booking past its due date | Pay balance | Booking cancelled, deposit kept, error shown |
| UC-08-ST-01 | Main | Pending booking, deposit paid | Cancel | "Booking cancelled."; refund 0.00 |
| UC-08-ST-02 | Main | 10,000.00 booking paid, 200 days out | Cancel | Refund 8,000.00 (deposit kept) |
| UC-08-ST-03 | Main | 10,000.00 booking paid, 100 days out | Cancel | Refund 7,000.00 (30% fee) |
| UC-08-ST-04 | Main, step 3 | Booking on a launch delayed 21 days | Cancel | Everything paid (2,000.00) refunded |
| UC-08-ST-05 | Main, step 5 | Booking in compliance review | Cancel | Booking and review CANCELLED; deadline cleared |
| UC-08-ST-06 | A1 | Booking already cancelled | Cancel again | "This booking can no longer be cancelled" |
| UC-09-ST-01 | Main | Booking on Transporter 15 (delayed 21 days) | Rebook to Electron Mission 7 | Moved; total and paid unchanged |
| UC-09-ST-02 | A1 | Booking on an on-time launch | Rebook to Electron Mission 7 | Refused: delay must be more than 14 days |
| UC-09-ST-03 | A2 | Booking on Transporter 15 | Rebook to Vega C Flight 4 | "This launch has been scrubbed"; booking stays |
| UC-09-ST-04 | A3 | 200 kg booking on Transporter 15 | Rebook to Electron (150 kg limit) | Declined for capacity; booking stays |
| UC-10-ST-01 | Main | New account, logged in | All five events in the right order | Perfect score; 5% earned |
| UC-10-ST-02 | Main | New account, logged in | All answers left at position 1 | 1 of 5; no discount on the next quote |
| UC-10-ST-03 | A1 | Not logged in | Open /quiz | Sent to the login page |
| UC-10-ST-04 | Main | Perfect score, discount unused | Quote 100 kg, 1U, LEO | Quote of $950,000.00 |
| UC-10-ST-05 | A3 | Discount spent on a 10 kg booking | Quote again, then retake the quiz | Booking 95,000.00; next quote $100,000.00; retake refused |
| UC-10-ST-06 | A2 | Logged in | Submit with one event unanswered | "Please give a position for every event."; no discount |
| UC-10-ST-07 | Main, then UC-05 | Perfect score; Maxar has 3 launches | Quote for Maxar, 100 kg, 1U, LEO | Quote of $807,500.00 |
| UC-16-ST-01 | Main | Two customers have bookings | Filter by the first name | Only that customer's booking |
| UC-16-ST-02 | A1 | Bookings exist | Blank filter | All bookings, including seeded ones |
| UC-16-ST-03 | A2 | Bookings exist | Filter by an unknown name | Empty list |

### Traceability

| Business rule | Use case | Thread | Playwright test | Result |
|---|---|---|---|---|
| BR-01, BR-02, BR-03 | UC-05 | UC-05-ST-01 | `QuoteSystemTest.plainLeoQuote` | Pass |
| BR-02, BR-03 | UC-05 | UC-05-ST-02 | `QuoteSystemTest.sizeSurchargeAndGtoMultiplier` | Pass |
| BR-01 | UC-05 | UC-05-ST-03 | `QuoteSystemTest.massIsRoundedUp` | Pass |
| BR-04 | UC-05 | UC-05-ST-04 | `QuoteSystemTest.loyaltyDiscountForMaxar` | Pass |
| None | UC-05 | UC-05-ST-05 | `QuoteSystemTest.quoteCreatesNoBooking` | Pass |
| BR-01 | UC-05 | UC-05-ST-06 | `QuoteSystemTest.zeroMassRejected` | Pass |
| BR-02 | UC-05 | UC-05-ST-07 | `QuoteSystemTest.sizeBelowOneUnitRejected` | Pass |
| BR-03 | UC-05 | UC-05-ST-08 | `QuoteSystemTest.unknownOrbitRejected` | Pass |
| BR-08 | UC-06 | UC-06-ST-01 | `BookingSystemTest.validBooking` | Pass |
| BR-15 | UC-06 | UC-06-ST-02 | `BookingSystemTest.exportControlledStartsComplianceReview` | Pass |
| BR-15 | UC-06 | UC-06-ST-03 | `BookingSystemTest.hazardousPayloadStartsComplianceReview` | Pass |
| BR-08 | UC-06 | UC-06-ST-04 | `BookingSystemTest.balanceDueTodayWhenLaunchIsClose` | Pass |
| BR-13 | UC-06 | UC-06-ST-05 | `BookingSystemTest.scrubbedLaunchRefused` | Pass |
| BR-13 | UC-06 | UC-06-ST-06 | `BookingSystemTest.pastLaunchRefused` | Pass |
| BR-12 | UC-06 | UC-06-ST-07 | `BookingSystemTest.overCapacityDeclined` | Pass |
| BR-02 | UC-06 | UC-06-ST-08 | `BookingSystemTest.invalidSizeIsNotBooked` | Pass |
| None | UC-07 | UC-07-ST-01 | `PayBalanceSystemTest.payPendingBooking` | Pass |
| BR-08 | UC-07 | UC-07-ST-02 | `PayBalanceSystemTest.payOnDueDate` | Pass |
| None | UC-07 | UC-07-ST-03 | `PayBalanceSystemTest.alreadyPaidBooking` | Pass |
| BR-15 | UC-07 | UC-07-ST-04 | `PayBalanceSystemTest.compliancePending` | Pass |
| BR-09 | UC-07 | UC-07-ST-05 | Not automated: a browser cannot move the date (unit test UC-07-TC-03) | Not run |
| BR-11 | UC-08 | UC-08-ST-01 | `CancelBookingSystemTest.depositOnlyRefundsNothing` | Pass |
| BR-10, BR-11 | UC-08 | UC-08-ST-02 | `CancelBookingSystemTest.paidInFullFarOut` | Pass |
| BR-10 | UC-08 | UC-08-ST-03 | `CancelBookingSystemTest.paidInFullMidRange` | Pass |
| BR-14 | UC-08 | UC-08-ST-04 | `CancelBookingSystemTest.longDelayRefundsEverythingPaid` | Pass |
| None | UC-08 | UC-08-ST-05 | `CancelBookingSystemTest.cancelEndsPendingComplianceReview` | Pass |
| None | UC-08 | UC-08-ST-06 | `CancelBookingSystemTest.cannotCancelTwice` | Pass |
| BR-14 | UC-09 | UC-09-ST-01 | `RebookSystemTest.rebookFreeAfterLongDelay` | Pass |
| BR-14 | UC-09 | UC-09-ST-02 | `RebookSystemTest.refusedWhenLaunchIsNotDelayed` | Pass |
| BR-13 | UC-09 | UC-09-ST-03 | `RebookSystemTest.refusedWhenReplacementIsScrubbed` | Pass |
| BR-12 | UC-09 | UC-09-ST-04 | `RebookSystemTest.refusedWhenReplacementHasNoCapacity` | Pass |
| BR-05 | UC-10 | UC-10-ST-01 | `QuizSystemTest.perfectScore` | Pass |
| BR-05 | UC-10 | UC-10-ST-02 | `QuizSystemTest.wrongOrderEarnsNoDiscount` | Pass |
| None | UC-10 | UC-10-ST-03 | `QuizSystemTest.visitorIsRedirectedToLogin` | Pass |
| BR-05 | UC-10 | UC-10-ST-04 | `QuizSystemTest.perfectScoreDiscountsQuote` | Pass |
| BR-05 | UC-10 | UC-10-ST-05 | `QuizSystemTest.bookingSpendsTheDiscount` | Pass |
| None | UC-10 | UC-10-ST-06 | `QuizSystemTest.missingAnswerIsRefused` | Pass |
| BR-04, BR-05, BR-07 | UC-10 | UC-10-ST-07 | `QuizSystemTest.loyaltyAndQuizDiscountsStack` | Pass |
| None | UC-16 | UC-16-ST-01 | `BookingSystemTest.filterShowsOnlyThatCustomer` | Pass |
| None | UC-16 | UC-16-ST-02 | `BookingSystemTest.blankFilterShowsEverything` | Pass |
| None | UC-16 | UC-16-ST-03 | `BookingSystemTest.filterWithNoMatchShowsNothing` | Pass |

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

## Bugs found and fixed

**Fixed**

| Bug | Found by | Symptom | Fix |
|---|---|---|---|
| Booking form and quiz fields had no accessible names | Writing the Playwright tests | Screen readers, and role-based locators, could not tell the fields apart | Added `<label>` elements in `bookings.html` and an `aria-label` on each quiz list in `quiz.html` |

**Found, not fixed**

| Bug | Found by | Symptom | Fix |
|---|---|---|---|
| Session id appears in the URL | System test UC-10-ST-03 | A visitor opening `/quiz` is redirected to `/login;jsessionid=...`, so the session id can end up in browser history or logs | Not fixed. A likely fix is to track sessions by cookie only (not tried) |

**Noted while writing the unit tests (no test failed, not fixed)**

- `createBooking` checks the quiz discount twice, once directly and once inside `getQuote`.
- `createBooking` sets the compliance review deadline from the system clock instead of the `today` argument, so the exact value cannot be tested.
- Cancelling after the launch date (with a delay of 14 days or less) raises the fee method's `IllegalArgumentException` instead of a booking-level error. The page still shows the message.
- `payBalance` would fail with a `NullPointerException` for a booking with no balance due date. The normal flow always sets one.
- Some code comments use older rule numbers (BR2, BR6, BR8, BR9) that do not match the specification.

**Rebooking: behavior the specification does not define**

- Rebooking onto the current launch counts the booking's own mass against capacity.
- The balance due date is not recalculated for the new launch.
- Rebooking does not check that the booking is still active (also listed under known limitations in the specification).
