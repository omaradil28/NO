# Nathaniel Gaines: Sprint 2 entry (Milestone 2)

This is a standalone draft to paste into `OrbitBook-Project-Spec-and-Sprint-Report.md`.
It has three parts, and each says where it goes.

## 1. Revision history (add as a new row after 1.2)

| 1.3 | 12 November 2026 | Milestone 2 | Added Nathaniel's Milestone 2 Sprint 2 entry: unit tests for the pricing, cancellation, booking, and quiz services. |

## 2. Sprint 2 role and task assignments (replace the "Nathaniel Gaines" placeholder line)

- **Nathaniel Gaines — pricing, cancellation, booking, and quiz services:** Write the
  unit tests for `PricingServiceImpl`, `CancellationServiceImpl`,
  `BookingServiceImpl`, and `QuizServiceImpl`, and document each test case.

## 3. Sprint 2 contributions and status — Nathaniel Gaines (add after Maximus's section)

For Milestone 2 I wrote the unit tests for the four services I built in Milestone 1:
pricing, cancellation, booking, and the quiz. There are 85 test cases in total. They use
JUnit 5 and Mockito. Every dependency of the class under test is mocked (the
repositories, and the other services the booking service calls), and there is no
`@SpringBootTest`. Each test has a display name with an ID like `UC-07-TC-01`, so every
test traces back to its use case in this specification.

| Task | Status | Evidence |
|---|---|---|
| Test pricing: mass rounding, size surcharge, orbit multiplier, successive discounts, rounding to cents (UC-05, BR-01 to BR-07) | Done | `PricingServiceImplTest` (21 cases, UC-05-TC-01 to TC-21) |
| Test cancellation fee schedule and refund rules, including the 14-day delay rule and the deposit floor (UC-08, BR-10, BR-11, BR-14) | Done | `CancellationServiceImplTest` (17 cases, UC-08-TC-01 to TC-10) |
| Test booking quotes, creating bookings, capacity and open-launch checks, paying the balance, and listing/filtering (UC-05, UC-06, UC-07, UC-16) | Done | `BookingServiceImplTest` (20 cases) |
| Test booking cancellation and free rebooking after a launch delay (UC-08, UC-09) | Done | `BookingServiceCancelRebookTest` (11 cases) |
| Test the Apollo timeline quiz: scoring, one-use discount, login and answer checks (UC-10, BR-05) | Done | `QuizServiceImplTest` (16 cases, UC-10-TC-01 to TC-16) |
| Document every test case with ID, description, stubbing, steps, expected results, and test data | Done | `docs/M2_TestCases_Nate.md` |
| Run the full suite together with the team's tests | Done | `mvnw test`: 153 tests, 0 failures |

**Result:** 85 of 85 tests pass. JaCoCo reports 100% branch and line coverage for all
four classes (Pricing 18 of 18 branches, Cancellation 12 of 12, Booking 32 of 32, Quiz
22 of 22). The highest cyclomatic complexity of any method in these classes is 5, under
the limit of 10. The booking tests are split into two classes (quote/create/pay/list, and
cancel/rebook) so teammates can work in separate files.

**Observations from writing the tests:** none of these made a test fail, so I am
reporting them as observations, not confirmed defects.

- `createBooking` checks the quiz discount twice (once directly and once inside
  `getQuote`), which means two lookups for one answer.
- `createBooking` sets the compliance review deadline from the system clock instead of
  the `today` argument, so the tests can only check that a deadline is set, not its
  exact value.
- `rebook` does not stop a booking from being moved onto the launch it is already on,
  where its own mass would count against capacity, and it does not recompute the
  balance due date for the new launch.
- `cancelBooking` for a launch whose date has passed (with a delay of 14 days or less)
  surfaces an `IllegalArgumentException` from the fee-rate method instead of a
  booking-level `IllegalStateException`.
- `payBalance` would throw a `NullPointerException` for a booking with no balance due
  date; the normal flow always sets one.
- Some code comments in the services use older rule numbers (BR2, BR6, BR8, BR9) that
  do not match the BR-01 to BR-24 numbering in this specification.

Commit history is evidence of committed work, not a complete measure of individual
effort.
