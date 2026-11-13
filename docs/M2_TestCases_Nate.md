# OrbitBook – Milestone 2 Test Cases (Nate's classes)

Classes covered: `PricingServiceImpl`, `CancellationServiceImpl`, `BookingServiceImpl`, `QuizServiceImpl`.
Framework: JUnit 5 + Mockito (`@ExtendWith(MockitoExtension.class)`, `@Mock`, `@InjectMocks`). No `@SpringBootTest`, no real database.
Result: 85 tests, 0 failures. JaCoCo 0.8.11: 100% branch and 100% line coverage on all four classes; highest method Cxty is 5.
Test code: `src/test/java/org/cpts422/orbitbook/services/`.

Common test data: today = 2026-11-12 (Thursday); Friday = 2026-11-13; Monday = 2026-11-16.

## Pricing – PricingServiceImplTest (UC-05)
Preconditions: none. `PricingServiceImpl` has no dependencies, so nothing is mocked.

| ID | Test Case Name | Description | Preconditions (stubbing) | Test Steps | Expected Results | Test Data |
|---|---|---|---|---|---|---|
| UC-05-TC-01 | Base price rounds mass up | Billable mass is rounded up to whole kg (BR-01) | None | 1. Call calculateBasePrice | 1,010,000 | massKg 100.2 |
| UC-05-TC-02 | Base price, whole mass | Exact kg is not rounded | None | 1. Call calculateBasePrice | 100,000 | massKg 10 |
| UC-05-TC-03 | Base price rejects zero | Mass must be positive | None | 1. Call calculateBasePrice | IllegalArgumentException | massKg 0 |
| UC-05-TC-04 | Base price rejects negative | Mass must be positive | None | 1. Call calculateBasePrice | IllegalArgumentException | massKg -5 |
| UC-05-TC-05 | No surcharge at 1U | First unit is free of surcharge (BR-02) | None | 1. Call calculateSizeSurcharge | 0 | base 1,000,000; size 1 |
| UC-05-TC-06 | Surcharge per extra unit | 15% of base per unit beyond the first | None | 1. Call calculateSizeSurcharge | 300,000 | base 1,000,000; size 3 |
| UC-05-TC-07 | Size below 1U rejected | Size must be at least 1U | None | 1. Call calculateSizeSurcharge | IllegalArgumentException | size 0 |
| UC-05-TC-08 | LEO multiplier | LEO = 1.0, case-insensitive (BR-03) | None | 1. Call getOrbitMultiplier | 1.0 | "leo" |
| UC-05-TC-09 | GTO multiplier | GTO = 1.5, case-insensitive | None | 1. Call getOrbitMultiplier | 1.5 | "GTO" |
| UC-05-TC-10 | Unknown orbit | Other orbits are rejected | None | 1. Call getOrbitMultiplier | IllegalArgumentException | "MARS" |
| UC-05-TC-11 | Null orbit | Orbit is required | None | 1. Call getOrbitMultiplier | IllegalArgumentException | null |
| UC-05-TC-12 | No discounts | Nothing qualifies | None | 1. Call applyDiscounts | Price unchanged: 1000 | price 1000; 2 launches; no quiz; Monday |
| UC-05-TC-13 | Loyalty discount | 15% off at 3 completed launches (BR-04) | None | 1. Call applyDiscounts | 850 | price 1000; 3 launches |
| UC-05-TC-14 | Quiz discount | 5% off (BR-05) | None | 1. Call applyDiscounts | 950 | price 1000; quiz true |
| UC-05-TC-15 | Friday discount | 2% off on Friday (BR-06) | None | 1. Call applyDiscounts | 980 | price 1000; Friday |
| UC-05-TC-16 | Null date | No Friday discount when date is null | None | 1. Call applyDiscounts | 1000 | price 1000; date null |
| UC-05-TC-17 | Discounts applied successively | All three apply one after another (BR-07) | None | 1. Call applyDiscounts | 791.35 (1000 × 0.85 × 0.95 × 0.98) | 5 launches; quiz true; Friday |
| UC-05-TC-18 | Total, plain LEO | Base price only | None | 1. Call calculateTotalPrice | 1,000,000 | 100 kg; 1U; LEO; 0 launches; no quiz; Monday |
| UC-05-TC-19 | Total, everything | Surcharge + GTO + all discounts | None | 1. Call calculateTotalPrice | 1,365,078.75 | 100 kg; 2U; GTO; 3 launches; quiz; Friday |
| UC-05-TC-20 | Total rounded to cents | Result has at most 2 decimals | None | 1. Call calculateTotalPrice | 815,575.00 | 101 kg; 1U; LEO; 3 launches; quiz; Monday |
| UC-05-TC-21 | Total rejects invalid mass | Error from base price propagates | None | 1. Call calculateTotalPrice | IllegalArgumentException | 0 kg |

## Booking – BookingServiceImplTest (UC-05, UC-06, UC-07, UC-16)
Mocks: `BookingRepository`, `LaunchRepository`, `PricingService`, `CancellationService`, `QuizService`.
Default setup for createBooking: launch exists, status SCHEDULED, date 2027-06-01, max mass 1000 kg, no existing bookings, pricing returns 500,000, `save` returns its argument.

| ID | Test Case Name | Description | Preconditions (stubbing) | Test Steps | Expected Results | Test Data |
|---|---|---|---|---|---|---|
| UC-16-TC-01 | List all bookings | findAll returns the repository's list | findAll returns 2 bookings | 1. Call findAll | Same list returned | – |
| UC-16-TC-02 | Filter by customer | findByCustomer uses customer name | findByCustomerName("Acme") returns 1 booking | 1. Call findByCustomer | Same list returned | "Acme" |
| UC-05-TC-22 | Quote uses loyalty and quiz | Quote passes completed-launch count and quiz flag to pricing | hasUnusedDiscount true; countByCustomerNameAndStatus = 4; calculateTotalPrice returns 1,365,078.75 | 1. Call getQuote | 1,365,078.75 | 100 kg; 2U; GTO |
| UC-05-TC-23 | Quote, new customer | No history, no quiz discount, no user id | hasUnusedDiscount(null) false; count 0; pricing returns 500,000 | 1. Call getQuote | 500,000 | userId null; 50 kg; LEO |
| UC-06-TC-01 | Valid booking | Saved as PENDING, 20% deposit, due 90 days before launch (BR-08) | Default setup; no quiz discount | 1. Call createBooking | status PENDING; orbit "LEO"; total 500,000; deposit and amountPaid 100,000; due date launch − 90 days; compliance NOT_REQUIRED; no deadline; markDiscountUsed never called | "leo"; insured true |
| UC-06-TC-02 | Export-controlled | Needs compliance review | Default setup | 1. Call createBooking | complianceStatus PENDING; review deadline set | exportControlled true |
| UC-06-TC-03 | Hazardous | Needs compliance review | Default setup | 1. Call createBooking | complianceStatus PENDING; review deadline set | hazardous true |
| UC-06-TC-04 | Quiz discount used | Discount marked used after save | Default setup; hasUnusedDiscount true | 1. Call createBooking<br>2. Verify markDiscountUsed | markDiscountUsed(userId) called once | userId 7 |
| UC-06-TC-05 | Due date already passed | Balance due today when launch is within 90 days | Launch 40 days away | 1. Call createBooking | balanceDueDate = today | launch today + 40 |
| UC-06-TC-06 | Unknown launch | Launch id not found | findById returns empty | 1. Call createBooking<br>2. Verify save never called | IllegalArgumentException "Launch not found" | – |
| UC-06-TC-07 | Scrubbed launch | Cannot book a scrubbed launch (BR-13) | Launch status SCRUBBED | 1. Call createBooking | IllegalStateException "This launch has been scrubbed" | – |
| UC-06-TC-08 | Launch today | Launch date must be in the future | Launch date = today | 1. Call createBooking | IllegalStateException "no longer taking bookings" | – |
| UC-06-TC-09 | Over capacity | Active mass + new mass > max (BR-12); cancelled bookings ignored | Max 500; existing 300 PAID, 150 PENDING, 400 CANCELLED | 1. Call createBooking<br>2. Verify save never called | IllegalStateException "only 50.0 kg of capacity left" | new mass 100 |
| UC-06-TC-10 | Exactly fills capacity | Boundary: total equals max is allowed | Max 500; existing 400 PAID | 1. Call createBooking | Booking saved, status PENDING | new mass 100 |
| UC-07-TC-01 | Pay on time | Full price paid; PAID | Booking PENDING, compliance NOT_REQUIRED, due in 10 days; save returns booking | 1. Call payBalance | status PAID; amountPaid = total 500,000 | – |
| UC-07-TC-02 | Pay on due date | Boundary: due date itself is on time | Booking PENDING, compliance APPROVED, due today | 1. Call payBalance | status PAID | – |
| UC-07-TC-03 | Pay after due date | Booking cancelled, deposit kept (BR-09) | Booking PENDING, due yesterday | 1. Call payBalance<br>2. Verify save | IllegalStateException "booking was cancelled and the deposit is kept"; status CANCELLED; refund 0; saved | – |
| UC-07-TC-04 | Compliance pending | Cannot pay before review is approved | Booking PENDING, compliance PENDING | 1. Call payBalance<br>2. Verify save never called | IllegalStateException "Compliance review must be approved" | – |
| UC-07-TC-05 | Not pending | Only PENDING bookings have a balance | Booking status PAID | 1. Call payBalance | IllegalStateException "Only pending bookings have a balance to pay" | – |
| UC-07-TC-06 | Unknown booking | Booking id not found | findById returns empty | 1. Call payBalance | IllegalArgumentException "Booking not found" | – |

## Cancel and rebook – BookingServiceCancelRebookTest (UC-08, UC-09)
Same five mocks as above. Launch 100 days away, booking total 500,000, paid 100,000, mass 100 kg.

| ID | Test Case Name | Description | Preconditions (stubbing) | Test Steps | Expected Results | Test Data |
|---|---|---|---|---|---|---|
| UC-08-TC-11 | Cancel stores refund | Refund comes from CancellationService | Booking PENDING, compliance NOT_REQUIRED, review deadline set; calculateRefund(500000, 100000, 100, 0) returns 80,000 | 1. Call cancelBooking | status CANCELLED; refund 80,000; compliance unchanged; deadline null | – |
| UC-08-TC-12 | Cancel with compliance pending | Compliance review is cancelled too (BR-16) | Booking PAID, compliance PENDING; refund stub returns 0 | 1. Call cancelBooking | complianceStatus CANCELLED | – |
| UC-08-TC-13 | Already cancelled | Cannot cancel twice | Booking CANCELLED | 1. Call cancelBooking<br>2. Verify save never called | IllegalStateException "can no longer be cancelled" | – |
| UC-08-TC-14 | Completed | Cannot cancel a completed booking | Booking COMPLETED | 1. Call cancelBooking | IllegalStateException | – |
| UC-08-TC-15 | Unknown booking | Booking id not found | findById returns empty | 1. Call cancelBooking | IllegalArgumentException | – |
| UC-09-TC-01 | Free rebook | Delay > 14 days allows moving to a new launch (BR-14) | Old launch delay 15; new launch open with room | 1. Call rebook | Booking now points at the new launch; saved | – |
| UC-09-TC-02 | Delay exactly 14 | Boundary: not eligible | Old launch delay 14 | 1. Call rebook<br>2. Verify save never called | IllegalStateException "delayed more than 14 days" | – |
| UC-09-TC-03 | Unknown new launch | New launch id not found | Old delay 20; findById empty | 1. Call rebook | IllegalArgumentException "Launch not found" | – |
| UC-09-TC-04 | Scrubbed new launch | Replacement must not be scrubbed (BR-13) | Old delay 20; new launch SCRUBBED | 1. Call rebook | IllegalStateException | – |
| UC-09-TC-05 | Past new launch | Replacement date must be in the future | Old delay 20; new launch date = today | 1. Call rebook | IllegalStateException | – |
| UC-09-TC-06 | New launch full | Replacement needs capacity (BR-12) | Old delay 20; new launch max 150 with 100 kg booked | 1. Call rebook<br>2. Verify save never called | IllegalStateException | booking mass 100 |

## Cancellation fees and refunds – CancellationServiceImplTest (UC-08)
Preconditions: none. No dependencies, so nothing is mocked.

| ID | Test Case Name | Description | Preconditions (stubbing) | Test Steps | Expected Results | Test Data |
|---|---|---|---|---|---|---|
| UC-08-TC-01 (×8) | Fee rate schedule | Fee rate at each boundary (BR-10); one parameterized test, 8 rows | None | 1. Call getCancellationFeeRate | 0.90 / 0.90 / 0.60 / 0.60 / 0.30 / 0.30 / 0.10 / 0.10 | days 0, 29, 30, 89, 90, 179, 180, 400 |
| UC-08-TC-02 | After launch date | Negative days rejected | None | 1. Call getCancellationFeeRate | IllegalArgumentException | days -1 |
| UC-08-TC-03 | Long delay | Delay > 14 days refunds all paid (BR-14) | None | 1. Call calculateRefund | 40,000 (amount paid) | total 100,000; paid 40,000; 5 days; delay 15 |
| UC-08-TC-04 | Delay exactly 14 | Boundary: normal fee applies | None | 1. Call calculateRefund | 10,000 | total/paid 100,000; 10 days; delay 14 |
| UC-08-TC-05 | Deposit larger than fee | Deposit (20%) is kept (BR-11) | None | 1. Call calculateRefund | 80,000 | total/paid 100,000; 200 days |
| UC-08-TC-06 | Fee larger than deposit | Fee is kept | None | 1. Call calculateRefund | 40,000 | total/paid 100,000; 60 days |
| UC-08-TC-07 | Floored at zero | Paid less than the deposit | None | 1. Call calculateRefund | 0 | total 100,000; paid 10,000; 100 days |
| UC-08-TC-08 | Rounded to cents | Refund has at most 2 decimals | None | 1. Call calculateRefund | ≈ 800.56 (2 decimals) | total 1000; paid 1000.555; 200 days |
| UC-08-TC-09 | Negative days | Rejected when no long delay | None | 1. Call calculateRefund | IllegalArgumentException | days -3; delay 0 |
| UC-08-TC-10 | Long delay after launch date | Full refund even if days are negative | None | 1. Call calculateRefund | 20,000 | days -3; delay 30; paid 20,000 |

## Quiz – QuizServiceImplTest (UC-10)
Mocks: `QuizResultRepository`, `UserRepository`. Correct positions for the order shown are `[3, 5, 1, 4, 2]`.

| ID | Test Case Name | Description | Preconditions (stubbing) | Test Steps | Expected Results | Test Data |
|---|---|---|---|---|---|---|
| UC-10-TC-01 | Five events | Quiz shows 5 events | None | 1. Call getEventsToOrder, getEventCount | size 5; count 5 | – |
| UC-10-TC-02 | Perfect answers | Score 5, perfect result saved | User found; no spent discount; no unused perfect result | 1. Call submitAnswers<br>2. Capture saved result | Score 5; saved result perfect, score 5 | [3,5,1,4,2] |
| UC-10-TC-03 | Wrong answers | Score counts correct only; non-perfect result saved | Same as above | 1. Call submitAnswers | Score 1; saved result not perfect | [1,1,1,1,1] |
| UC-10-TC-04 | Null answer | A null position counts wrong | Same as above | 1. Call submitAnswers | Score 4 | [3,null,1,4,2] |
| UC-10-TC-05 | Unused discount exists | No new result saved | User found; unused perfect result exists | 1. Call submitAnswers<br>2. Verify save never called | Score 5; nothing saved | [3,5,1,4,2] |
| UC-10-TC-06 | Null user id | Must be logged in | None | 1. Call submitAnswers | RuleViolationException "Please log in to take the quiz."; repository untouched | userId null |
| UC-10-TC-07 | Unknown user | User not found | findById empty | 1. Call submitAnswers | RuleViolationException "Please log in..." | userId 7 |
| UC-10-TC-08 | Discount already spent | Once per account (BR-05) | User found; existsByUserIdAndDiscountUsedTrue true | 1. Call submitAnswers<br>2. Verify save never called | RuleViolationException "already used your quiz discount" | – |
| UC-10-TC-09 | Null answer list | Answers required | User found; discount not spent | 1. Call submitAnswers | RuleViolationException | null |
| UC-10-TC-10 | Wrong number of answers | Every event needs a position | User found; discount not spent | 1. Call submitAnswers | RuleViolationException "Please give a position for every event." | [1,2,3,4] |
| UC-10-TC-11 | hasUnusedDiscount, null user | No discount; repository untouched | None | 1. Call hasUnusedDiscount | false | null |
| UC-10-TC-12 | hasUnusedDiscount, found | Unused perfect result exists | findFirst... returns a result | 1. Call hasUnusedDiscount | true | userId 7 |
| UC-10-TC-13 | hasUnusedDiscount, none | No unused perfect result | findFirst... returns empty | 1. Call hasUnusedDiscount | false | userId 7 |
| UC-10-TC-14 | markDiscountUsed, null user | Does nothing | None | 1. Call markDiscountUsed | Repository untouched | null |
| UC-10-TC-15 | markDiscountUsed, found | Flags result and saves it | findFirst... returns a result | 1. Call markDiscountUsed<br>2. Verify save | discountUsed true; save(result) called | userId 7 |
| UC-10-TC-16 | markDiscountUsed, none | Nothing to mark | findFirst... returns empty | 1. Call markDiscountUsed<br>2. Verify save never called | Nothing saved | userId 7 |

## Coverage and complexity (JaCoCo 0.8.11, `./mvnw test`, report in `target/site/jacoco/index.html`)

| Class | Tests | Branches covered | Lines missed | Highest method Cxty |
|---|---|---|---|---|
| PricingServiceImpl | 21 | 18/18 | 0 | 5 (applyDiscounts) |
| CancellationServiceImpl | 17 | 12/12 | 0 | 5 (getCancellationFeeRate) |
| BookingServiceImpl | 31 (20 + 11) | 32/32 | 0 | 4 (createBooking, payBalance, cancelBooking) |
| QuizServiceImpl | 16 | 22/22 | 0 | 4 (countCorrect) |

## Observations for the "bugs found / notes" section
These are things I saw while writing tests. None made a test fail; they are candidates to discuss, not confirmed defects.
1. `createBooking` asks `quizService.hasUnusedDiscount` twice (once directly and once inside `getQuote`). Two repository lookups for one answer, and the result could in theory change between them.
2. `createBooking` sets the compliance review deadline with `LocalDateTime.now().plusDays(7)` instead of using the `today` argument. Every other date is injected, so this one can't be tested for an exact value (the test only checks it is set).
3. `rebook` does not check that the new launch differs from the current one. Rebooking onto the same launch counts the booking's own mass against capacity, so it could be wrongly declined.
4. `rebook` does not recompute the balance due date for the new launch or reset any compliance/payment state; the old due date stays.
5. `cancelBooking` for a launch whose date has passed (and delay is 14 days or less) throws `IllegalArgumentException` from the fee-rate method rather than a booking-level `IllegalStateException`, so the controller gets a different exception type than for the other cancel errors.
6. `payBalance` calls `today.isAfter(booking.getBalanceDueDate())`; a booking with a null due date would throw a `NullPointerException` (the normal flow always sets it).
7. Code comments in the services use older rule numbers (BR2, BR6, BR8, BR9) that don't match the BR-01 to BR-24 numbering in the spec.
