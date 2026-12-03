# OrbitBook – Milestone 3 report sections: customer flows

## Feedback log: Milestone 2 (booking, pricing, cancellation and quiz tests)

| Review | Comment | What we changed | Where |
|---|---|---|---|
| Milestone 2 | "Broad AssertThrows. Please fix this" | Every error test now checks the exact exception type and its message | `PricingServiceImplTest`, `CancellationServiceImplTest`, `BookingServiceImplTest`, `BookingServiceCancelRebookTest`, `QuizServiceImplTest` |
| Milestone 2 | Test case format: "Did you even read the instructions?" | Test cases now follow the handout's sample: `UC-001-TC-001` IDs, a header table for each use case and the sample's seven columns | `docs/M3_TestCases_Nate.md`, test method display names |
| Milestone 2 | Test case traceability (marked down, no comment) | Added a matrix from use case to unit and system tests, and a table with the business rule and JUnit method for every test case ID | `docs/M3_TestCases_Nate.md`, traceability tables |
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

**What I tested.** The customer flows: request a quote (UC-005), create a booking (UC-006), pay the balance (UC-007), cancel (UC-008), rebook after a delay (UC-009), the timeline quiz (UC-010), and viewing and filtering bookings (UC-016).

**How.** Playwright for Java drives a real Chromium browser against the whole application. `@SpringBootTest` starts the app on a random port with the in-memory H2 database and the normal startup data. There is one test class per use case, nested classes per flow, a `@DisplayName` with the test ID on every test, and `@Tag("system")` on the classes so they can be run or skipped separately.

**Locators.** I find elements by ARIA role and accessible name first, then by label or text. The booking form and the quiz did not give their fields accessible names, so I added `<label>` elements to `bookings.html` and an `aria-label` to the quiz selects instead of falling back to CSS selectors.

**Waiting and isolation.** There is no `Thread.sleep`; Playwright's assertions wait until the condition is true. Each test gets a fresh browser context, so no cookies are shared. The database is shared, so each test that books something uses its own unique customer name (and its own account for the quiz) and only looks at its own row. Payloads are small so launch capacity never fails a test by accident. The full set passed twice in a row, once with class and method order shuffled.

**Result.** 40 system tests, 40 passing.

| Use case | System tests |
|---|---|
| UC-005 Request booking quote | 8 |
| UC-006 Create payload booking | 8 |
| UC-007 Pay booking balance | 4 |
| UC-008 Cancel booking | 6 |
| UC-009 Rebook after launch delay | 4 |
| UC-010 Take Apollo timeline quiz | 7 |
| UC-016 View and filter bookings | 3 |

**Thread coverage.** 40 of 41 threads (98%) have a passing Playwright test. Counted by use case flow, 23 of 24 flows (96%) are covered. The one missing is UC-007 A3, paying after the due date.

**Business rule coverage.** 9 of the 10 Milestone 0.2 rules (90%) have a passing system test; the missing one is the Friday discount. In the specification's numbering, 13 of the 15 booking rules are covered: BR-01 to BR-05, BR-07, BR-08 and BR-10 to BR-15.

**What these tests do not cover.**
- BR-09 (paying after the due date cancels the booking) needs the date to move forward, which a browser test cannot do. It is covered by a unit test.
- BR-06 (Friday discount) depends on the day the test runs, because the server uses today's date. The tests adjust the expected price on Fridays, but no test can force that day. It is covered by unit tests.
- BR-10: the startup data only allows the 10% and 30% fee tiers to be reached in a browser. The 60% and 90% tiers are covered by unit tests.

### Threads

A path is a flow of the use case in the specification. Every thread assumes the app has just started with its sample data. Prices are before the Friday discount; on a Friday the expected price is 2% lower.

| Thread | Path | Preconditions | Inputs | Expected output |
|---|---|---|---|---|
| UC-005-ST-001 | Main | Seeded launches | New customer, 100 kg, 1U, LEO; Get quote | Quote of $1,000,000.00 |
| UC-005-ST-002 | Main | Seeded launches | 100 kg, 2U, GTO; Get quote | Quote of $1,725,000.00 |
| UC-005-ST-003 | Main | Seeded launches | 100.2 kg, 1U, LEO; Get quote | Billed as 101 kg: $1,010,000.00 |
| UC-005-ST-004 | Main | Maxar has 3 completed launches | Customer Maxar, 100 kg, 1U, LEO | Quote of $850,000.00 |
| UC-005-ST-005 | Main | Customer has no bookings | 10 kg, 1U, LEO; Get quote | Quote of $100,000.00 and no booking is created |
| UC-005-ST-006 | A1 | Form posted directly (browser blocks 0) | 0 kg, 1U, LEO | "Payload mass must be greater than 0 kg" |
| UC-005-ST-007 | A1 | Form posted directly (browser blocks 0) | 10 kg, 0U, LEO | "Payload size must be at least 1U" |
| UC-005-ST-008 | A2 | Form posted directly (not in the list) | 10 kg, 1U, orbit MARS | "Unknown orbit: MARS" |
| UC-006-ST-001 | Main | Falcon Rideshare 12 launches in 200 days | 10 kg, 1U, LEO; Book | Booking created; total 100,000.00, paid 20,000.00, due in 110 days, PENDING |
| UC-006-ST-002 | Main, step 5 | Seeded launches | 1 kg on Falcon 12, export-controlled ticked | Compliance PENDING with a deadline |
| UC-006-ST-003 | Main, step 5 | Seeded launches | 1 kg on Falcon 12, hazardous ticked | Compliance PENDING with a deadline |
| UC-006-ST-004 | Main | Transporter 15 launches in 45 days | 1 kg on Transporter 15; Book | Balance due today |
| UC-006-ST-005 | A1 | Vega C Flight 4 is scrubbed | 1 kg on Vega C Flight 4; Book | "This launch has been scrubbed"; no booking |
| UC-006-ST-006 | A1 | Falcon Rideshare 9 already launched | 1 kg on Falcon Rideshare 9; Book | "This launch is no longer taking bookings"; no booking |
| UC-006-ST-007 | A2 | Falcon 12 carries at most 500 kg | 501 kg on Falcon 12; Book | "Booking declined: only ... kg of capacity left"; no booking |
| UC-006-ST-008 | A3 | Browser size limit removed | 1 kg, 0U on Falcon 12; Book | "Payload size must be at least 1U"; no booking |
| UC-007-ST-001 | Main | Pending booking on Falcon 12 | Pay balance | "Balance paid."; PAID; paid equals total |
| UC-007-ST-002 | Main | Pending booking due today (Transporter 15) | Pay balance | "Balance paid."; PAID |
| UC-007-ST-003 | A1 | Booking already paid | Pay balance again | "Only pending bookings have a balance to pay"; stays PAID |
| UC-007-ST-004 | A2 | Export-controlled booking in review | Pay balance | "Compliance review must be approved before the balance can be paid"; stays PENDING |
| UC-007-ST-005 | A3 | Pending booking past its due date | Pay balance | Booking cancelled, deposit kept, error shown |
| UC-008-ST-001 | Main | Pending booking, deposit paid | Cancel | "Booking cancelled."; refund 0.00 |
| UC-008-ST-002 | Main | 10,000.00 booking paid, 200 days out | Cancel | Refund 8,000.00 (deposit kept) |
| UC-008-ST-003 | Main | 10,000.00 booking paid, 100 days out | Cancel | Refund 7,000.00 (30% fee) |
| UC-008-ST-004 | Main, step 3 | Booking on a launch delayed 21 days | Cancel | Everything paid (2,000.00) refunded |
| UC-008-ST-005 | Main, step 5 | Booking in compliance review | Cancel | Booking and review CANCELLED; deadline cleared |
| UC-008-ST-006 | A1 | Booking already cancelled | Cancel again | "This booking can no longer be cancelled" |
| UC-009-ST-001 | Main | Booking on Transporter 15 (delayed 21 days) | Rebook to Electron Mission 7 | Moved; total and paid unchanged |
| UC-009-ST-002 | A1 | Booking on an on-time launch | Rebook to Electron Mission 7 | Refused: delay must be more than 14 days |
| UC-009-ST-003 | A2 | Booking on Transporter 15 | Rebook to Vega C Flight 4 | "This launch has been scrubbed"; booking stays |
| UC-009-ST-004 | A3 | 200 kg booking on Transporter 15 | Rebook to Electron (150 kg limit) | Declined for capacity; booking stays |
| UC-010-ST-001 | Main | New account, logged in | All five events in the right order | Perfect score; 5% earned |
| UC-010-ST-002 | Main | New account, logged in | All answers left at position 1 | 1 of 5; no discount on the next quote |
| UC-010-ST-003 | A1 | Not logged in | Open /quiz | Sent to the login page |
| UC-010-ST-004 | Main | Perfect score, discount unused | Quote 100 kg, 1U, LEO | Quote of $950,000.00 |
| UC-010-ST-005 | A3 | Discount spent on a 10 kg booking | Quote again, then retake the quiz | Booking 95,000.00; next quote $100,000.00; retake refused |
| UC-010-ST-006 | A2 | Logged in | Submit with one event unanswered | "Please give a position for every event."; no discount |
| UC-010-ST-007 | Main, then UC-005 | Perfect score; Maxar has 3 launches | Quote for Maxar, 100 kg, 1U, LEO | Quote of $807,500.00 |
| UC-016-ST-001 | Main | Two customers have bookings | Filter by the first name | Only that customer's booking |
| UC-016-ST-002 | A1 | Bookings exist | Blank filter | All bookings, including seeded ones |
| UC-016-ST-003 | A2 | Bookings exist | Filter by an unknown name | Empty list |

### Traceability

| Business rule | Use case | Thread | Playwright test | Result |
|---|---|---|---|---|
| BR-01, BR-02, BR-03 | UC-005 | UC-005-ST-001 | `QuoteSystemTest.plainLeoQuote` | Pass |
| BR-02, BR-03 | UC-005 | UC-005-ST-002 | `QuoteSystemTest.sizeSurchargeAndGtoMultiplier` | Pass |
| BR-01 | UC-005 | UC-005-ST-003 | `QuoteSystemTest.massIsRoundedUp` | Pass |
| BR-04 | UC-005 | UC-005-ST-004 | `QuoteSystemTest.loyaltyDiscountForMaxar` | Pass |
| None | UC-005 | UC-005-ST-005 | `QuoteSystemTest.quoteCreatesNoBooking` | Pass |
| BR-01 | UC-005 | UC-005-ST-006 | `QuoteSystemTest.zeroMassRejected` | Pass |
| BR-02 | UC-005 | UC-005-ST-007 | `QuoteSystemTest.sizeBelowOneUnitRejected` | Pass |
| BR-03 | UC-005 | UC-005-ST-008 | `QuoteSystemTest.unknownOrbitRejected` | Pass |
| BR-08 | UC-006 | UC-006-ST-001 | `BookingSystemTest.validBooking` | Pass |
| BR-15 | UC-006 | UC-006-ST-002 | `BookingSystemTest.exportControlledStartsComplianceReview` | Pass |
| BR-15 | UC-006 | UC-006-ST-003 | `BookingSystemTest.hazardousPayloadStartsComplianceReview` | Pass |
| BR-08 | UC-006 | UC-006-ST-004 | `BookingSystemTest.balanceDueTodayWhenLaunchIsClose` | Pass |
| BR-13 | UC-006 | UC-006-ST-005 | `BookingSystemTest.scrubbedLaunchRefused` | Pass |
| BR-13 | UC-006 | UC-006-ST-006 | `BookingSystemTest.pastLaunchRefused` | Pass |
| BR-12 | UC-006 | UC-006-ST-007 | `BookingSystemTest.overCapacityDeclined` | Pass |
| BR-02 | UC-006 | UC-006-ST-008 | `BookingSystemTest.invalidSizeIsNotBooked` | Pass |
| None | UC-007 | UC-007-ST-001 | `PayBalanceSystemTest.payPendingBooking` | Pass |
| BR-08 | UC-007 | UC-007-ST-002 | `PayBalanceSystemTest.payOnDueDate` | Pass |
| None | UC-007 | UC-007-ST-003 | `PayBalanceSystemTest.alreadyPaidBooking` | Pass |
| BR-15 | UC-007 | UC-007-ST-004 | `PayBalanceSystemTest.compliancePending` | Pass |
| BR-09 | UC-007 | UC-007-ST-005 | Not automated: a browser cannot move the date (unit test UC-007-TC-003) | Not run |
| BR-11 | UC-008 | UC-008-ST-001 | `CancelBookingSystemTest.depositOnlyRefundsNothing` | Pass |
| BR-10, BR-11 | UC-008 | UC-008-ST-002 | `CancelBookingSystemTest.paidInFullFarOut` | Pass |
| BR-10 | UC-008 | UC-008-ST-003 | `CancelBookingSystemTest.paidInFullMidRange` | Pass |
| BR-14 | UC-008 | UC-008-ST-004 | `CancelBookingSystemTest.longDelayRefundsEverythingPaid` | Pass |
| None | UC-008 | UC-008-ST-005 | `CancelBookingSystemTest.cancelEndsPendingComplianceReview` | Pass |
| None | UC-008 | UC-008-ST-006 | `CancelBookingSystemTest.cannotCancelTwice` | Pass |
| BR-14 | UC-009 | UC-009-ST-001 | `RebookSystemTest.rebookFreeAfterLongDelay` | Pass |
| BR-14 | UC-009 | UC-009-ST-002 | `RebookSystemTest.refusedWhenLaunchIsNotDelayed` | Pass |
| BR-13 | UC-009 | UC-009-ST-003 | `RebookSystemTest.refusedWhenReplacementIsScrubbed` | Pass |
| BR-12 | UC-009 | UC-009-ST-004 | `RebookSystemTest.refusedWhenReplacementHasNoCapacity` | Pass |
| BR-05 | UC-010 | UC-010-ST-001 | `QuizSystemTest.perfectScore` | Pass |
| BR-05 | UC-010 | UC-010-ST-002 | `QuizSystemTest.wrongOrderEarnsNoDiscount` | Pass |
| None | UC-010 | UC-010-ST-003 | `QuizSystemTest.visitorIsRedirectedToLogin` | Pass |
| BR-05 | UC-010 | UC-010-ST-004 | `QuizSystemTest.perfectScoreDiscountsQuote` | Pass |
| BR-05 | UC-010 | UC-010-ST-005 | `QuizSystemTest.bookingSpendsTheDiscount` | Pass |
| None | UC-010 | UC-010-ST-006 | `QuizSystemTest.missingAnswerIsRefused` | Pass |
| BR-04, BR-05, BR-07 | UC-010 | UC-010-ST-007 | `QuizSystemTest.loyaltyAndQuizDiscountsStack` | Pass |
| None | UC-016 | UC-016-ST-001 | `BookingSystemTest.filterShowsOnlyThatCustomer` | Pass |
| None | UC-016 | UC-016-ST-002 | `BookingSystemTest.blankFilterShowsEverything` | Pass |
| None | UC-016 | UC-016-ST-003 | `BookingSystemTest.filterWithNoMatchShowsNothing` | Pass |

## Performance testing

**Scenarios.** Two k6 scripts, each ramping to 10 virtual users over 30 s, holding for 1 minute and ramping down over 30 s, with a 1 s pause per iteration.

| Script | What one iteration does |
|---|---|
| `k6/money-flow.js` (money moves) | Get a quote, book (20% deposit charged), find the booking, pay the balance, cancel (refund) |
| `k6/browse-flow.js` | Log in, list launches, list all bookings, filter by one customer, open the quiz |

| Metric | Threshold | Money flow | Browse flow |
|---|---|---|---|
| p50 | – | 10.36 ms | 4.20 ms |
| p95 | under 500 ms | 220.55 ms (pass) | 10.08 ms (pass) |
| Error rate | under 1% | 0.00% of 5499 requests (pass) | 0.00% of 5340 requests (pass) |
| Checks passed | over 99% | 3055 of 3055 (pass) | 4450 of 4450 (pass) |
| Requests per second | – | 45.3 | 44.4 |
| App CPU (average / max) | – | 11.6% / 24.8% | 1.0% / 1.9% |
| App memory (average / max) | – | 537 / 644 MB | 266 / 284 MB |
| Whole machine CPU (average / max) | – | 16.3% / 51.0% | 5.8% / 17.0% |
| Whole machine RAM used (average / max) | – | 71.3% / 72.8% | 68.7% / 69.3% |

Test machine: Intel Core Ultra 9 185H (16 cores, 22 threads), 15.5 GB RAM, Windows 11, JDK 21, k6 2.4.0, on battery, with k6 on the same machine as the app. The app was restarted before each flow. Run on 2 December 2026.

CPU and memory were read with PowerShell every 2 seconds while k6 ran. App CPU is its share of all 22 logical cores and app memory is its working set.

**What the results show.** All thresholds passed. In the money flow the 95th percentile (221 ms) is about 20 times the median (10 ms). The likely cause is the bookings page: every action redirects to `/bookings`, which lists every booking, including cancelled ones, so it grows during the run (611 bookings by the end). That is also why the money flow received 983 MB and the browse flow 22 MB. Showing bookings in pages, or only the current customer's, would fix it; that change was not made.

**How to run.** Start the app with `./mvnw spring-boot:run`, then in a second terminal run `k6 run k6/money-flow.js`. Restart the app before running `k6 run k6/browse-flow.js`.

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
| Session id appears in the URL | System test UC-010-ST-003 | A visitor opening `/quiz` is redirected to `/login;jsessionid=...`, so the session id can end up in browser history or logs | Not fixed. A likely fix is to track sessions by cookie only (not tried) |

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
