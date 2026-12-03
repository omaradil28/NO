# OrbitBook – Test Case Documentation, unit tests (Nate's classes)

This replaces `M2_TestCases_Nate.md`. Changes after the Milestone 2 feedback ("test case format, traceability, stubbing/steps/expected results"):
- IDs follow the handout's sample (`UC-001-TC-001`); the use case number is the one in the specification (UC-005 is the specification's UC-05).
- Test cases are grouped by use case, each with a header table and the sample's seven columns. The business rule and JUnit method for every ID are in the traceability tables at the end.
- The **Preconditions (stubbing)** column describes what each mock returns (the `when(...).thenReturn(...)` lines in the test); **Test Steps** are numbered; **Expected Results** give the value or the exact exception message. Every error test now asserts the exact exception type and message (no broad `assertThrows`).

Classes covered: `PricingServiceImpl`, `CancellationServiceImpl`, `BookingServiceImpl`, `QuizServiceImpl`.
Framework: JUnit 5 + Mockito (`@ExtendWith(MockitoExtension.class)`, `@Mock`, `@InjectMocks`). No `@SpringBootTest`, no real database.
Result: 85 tests, 0 failures. JaCoCo 0.8.10: 100% branch and 100% line coverage on all four classes; highest method Cxty is 5.
Test code: `src/test/java/org/cpts422/orbitbook/services/`.

Common test data: today = 2026-11-12 (Thursday); Friday = 2026-11-13; Monday = 2026-11-16.

## Use Case: UC-005 - Request Booking Quote

| Field | Details |
|---|---|
| Use Case ID | UC-005 |
| Use Case Name | Request Booking Quote |
| Use Case Description | A visitor or customer enters mass, size and orbit and sees the price, with eligible discounts, without creating a booking. |

The test cases below are derived from the use case and written against `PricingServiceImpl` (no dependencies, nothing mocked: TC-001 to TC-021) and `BookingServiceImpl.getQuote` (TC-022 and TC-023), which mocks `BookingRepository`, `LaunchRepository`, `PricingService`, `CancellationService` and `QuizService`.

| ID | Test Case Name | Description | Preconditions (stubbing) | Test Steps | Expected Results | Test Data |
|---|---|---|---|---|---|---|
| UC-005-TC-001 | Base price rounds mass up | Billable mass is rounded up to whole kg (BR-01) | None | 1. Call calculateBasePrice | 1,010,000 | massKg 100.2 |
| UC-005-TC-002 | Base price, whole mass | Exact kg is not rounded | None | 1. Call calculateBasePrice | 100,000 | massKg 10 |
| UC-005-TC-003 | Base price rejects zero | Mass must be positive | None | 1. Call calculateBasePrice | IllegalArgumentException "Payload mass must be greater than 0 kg" | massKg 0 |
| UC-005-TC-004 | Base price rejects negative | Mass must be positive | None | 1. Call calculateBasePrice | IllegalArgumentException "Payload mass must be greater than 0 kg" | massKg -5 |
| UC-005-TC-005 | No surcharge at 1U | First unit is free of surcharge (BR-02) | None | 1. Call calculateSizeSurcharge | 0 | base 1,000,000; size 1 |
| UC-005-TC-006 | Surcharge per extra unit | 15% of base per unit beyond the first | None | 1. Call calculateSizeSurcharge | 300,000 | base 1,000,000; size 3 |
| UC-005-TC-007 | Size below 1U rejected | Size must be at least 1U | None | 1. Call calculateSizeSurcharge | IllegalArgumentException "Payload size must be at least 1U" | size 0 |
| UC-005-TC-008 | LEO multiplier | LEO = 1.0, case-insensitive (BR-03) | None | 1. Call getOrbitMultiplier | 1.0 | "leo" |
| UC-005-TC-009 | GTO multiplier | GTO = 1.5, case-insensitive | None | 1. Call getOrbitMultiplier | 1.5 | "GTO" |
| UC-005-TC-010 | Unknown orbit | Other orbits are rejected | None | 1. Call getOrbitMultiplier | IllegalArgumentException "Unknown orbit: MARS" | "MARS" |
| UC-005-TC-011 | Null orbit | Orbit is required | None | 1. Call getOrbitMultiplier | IllegalArgumentException "Target orbit is required" | null |
| UC-005-TC-012 | No discounts | Nothing qualifies | None | 1. Call applyDiscounts | Price unchanged: 1000 | price 1000; 2 launches; no quiz; Monday |
| UC-005-TC-013 | Loyalty discount | 15% off at 3 completed launches (BR-04) | None | 1. Call applyDiscounts | 850 | price 1000; 3 launches |
| UC-005-TC-014 | Quiz discount | 5% off (BR-05) | None | 1. Call applyDiscounts | 950 | price 1000; quiz true |
| UC-005-TC-015 | Friday discount | 2% off on Friday (BR-06) | None | 1. Call applyDiscounts | 980 | price 1000; Friday |
| UC-005-TC-016 | Null date | No Friday discount when date is null | None | 1. Call applyDiscounts | 1000 | price 1000; date null |
| UC-005-TC-017 | Discounts applied successively | All three apply one after another (BR-07) | None | 1. Call applyDiscounts | 791.35 (1000 × 0.85 × 0.95 × 0.98) | 5 launches; quiz true; Friday |
| UC-005-TC-018 | Total, plain LEO | Base price only | None | 1. Call calculateTotalPrice | 1,000,000 | 100 kg; 1U; LEO; 0 launches; no quiz; Monday |
| UC-005-TC-019 | Total, everything | Surcharge + GTO + all discounts | None | 1. Call calculateTotalPrice | 1,365,078.75 | 100 kg; 2U; GTO; 3 launches; quiz; Friday |
| UC-005-TC-020 | Total rounded to cents | Result has at most 2 decimals | None | 1. Call calculateTotalPrice | 815,575.00 | 101 kg; 1U; LEO; 3 launches; quiz; Monday |
| UC-005-TC-021 | Total rejects invalid mass | Error from base price propagates | None | 1. Call calculateTotalPrice | IllegalArgumentException "Payload mass must be greater than 0 kg" | 0 kg |
| UC-005-TC-022 | Quote uses loyalty and quiz | Quote passes completed-launch count and quiz flag to pricing | hasUnusedDiscount true; countByCustomerNameAndStatus = 4; calculateTotalPrice returns 1,365,078.75 | 1. Call getQuote | 1,365,078.75 | 100 kg; 2U; GTO |
| UC-005-TC-023 | Quote, new customer | No history, no quiz discount, no user id | hasUnusedDiscount(null) false; count 0; pricing returns 500,000 | 1. Call getQuote | 500,000 | userId null; 50 kg; LEO |

## Use Case: UC-006 - Create Payload Booking

| Field | Details |
|---|---|
| Use Case ID | UC-006 |
| Use Case Name | Create Payload Booking |
| Use Case Description | A visitor or customer reserves payload space on a launch. The booking records the price, a 20% deposit and a balance due date, and starts a compliance review when needed. |

The test cases below are derived from the use case and written against `BookingServiceImpl.createBooking`. Mocked: `BookingRepository`, `LaunchRepository`, `PricingService`, `CancellationService`, `QuizService`. Default setup: launch exists, status SCHEDULED, date 2027-06-01, max mass 1000 kg, no existing bookings, pricing returns 500,000, `save` returns its argument.

| ID | Test Case Name | Description | Preconditions (stubbing) | Test Steps | Expected Results | Test Data |
|---|---|---|---|---|---|---|
| UC-006-TC-001 | Valid booking | Saved as PENDING, 20% deposit, due 90 days before launch (BR-08) | Default setup; no quiz discount | 1. Call createBooking | status PENDING; orbit "LEO"; total 500,000; deposit and amountPaid 100,000; due date launch − 90 days; compliance NOT_REQUIRED; no deadline; markDiscountUsed never called | "leo"; insured true |
| UC-006-TC-002 | Export-controlled | Needs compliance review | Default setup | 1. Call createBooking | complianceStatus PENDING; review deadline set | exportControlled true |
| UC-006-TC-003 | Hazardous | Needs compliance review | Default setup | 1. Call createBooking | complianceStatus PENDING; review deadline set | hazardous true |
| UC-006-TC-004 | Quiz discount used | Discount marked used after save | Default setup; hasUnusedDiscount true | 1. Call createBooking<br>2. Verify markDiscountUsed | markDiscountUsed(userId) called once | userId 7 |
| UC-006-TC-005 | Due date already passed | Balance due today when launch is within 90 days | Launch 40 days away | 1. Call createBooking | balanceDueDate = today | launch today + 40 |
| UC-006-TC-006 | Unknown launch | Launch id not found | findById returns empty | 1. Call createBooking<br>2. Verify save never called | IllegalArgumentException "Launch not found" | – |
| UC-006-TC-007 | Scrubbed launch | Cannot book a scrubbed launch (BR-13) | Launch status SCRUBBED | 1. Call createBooking | IllegalStateException "This launch has been scrubbed" | – |
| UC-006-TC-008 | Launch today | Launch date must be in the future | Launch date = today | 1. Call createBooking | IllegalStateException "This launch is no longer taking bookings" | – |
| UC-006-TC-009 | Over capacity | Active mass + new mass > max (BR-12); cancelled bookings ignored | Max 500; existing 300 PAID, 150 PENDING, 400 CANCELLED | 1. Call createBooking<br>2. Verify save never called | IllegalStateException "only 50.0 kg of capacity left" | new mass 100 |
| UC-006-TC-010 | Exactly fills capacity | Boundary: total equals max is allowed | Max 500; existing 400 PAID | 1. Call createBooking | Booking saved, status PENDING | new mass 100 |

## Use Case: UC-007 - Pay Booking Balance

| Field | Details |
|---|---|
| Use Case ID | UC-007 |
| Use Case Name | Pay Booking Balance |
| Use Case Description | A customer pays the remaining balance of a pending booking by its due date. |

The test cases below are derived from the use case and written against `BookingServiceImpl.payBalance`, with the same five mocks as UC-006.

| ID | Test Case Name | Description | Preconditions (stubbing) | Test Steps | Expected Results | Test Data |
|---|---|---|---|---|---|---|
| UC-007-TC-001 | Pay on time | Full price paid; PAID | Booking PENDING, compliance NOT_REQUIRED, due in 10 days; save returns booking | 1. Call payBalance | status PAID; amountPaid = total 500,000 | – |
| UC-007-TC-002 | Pay on due date | Boundary: due date itself is on time | Booking PENDING, compliance APPROVED, due today | 1. Call payBalance | status PAID | – |
| UC-007-TC-003 | Pay after due date | Booking cancelled, deposit kept (BR-09) | Booking PENDING, due yesterday | 1. Call payBalance<br>2. Verify save | IllegalStateException "booking was cancelled and the deposit is kept"; status CANCELLED; refund 0; saved | – |
| UC-007-TC-004 | Compliance pending | Cannot pay before review is approved | Booking PENDING, compliance PENDING | 1. Call payBalance<br>2. Verify save never called | IllegalStateException "Compliance review must be approved" | – |
| UC-007-TC-005 | Not pending | Only PENDING bookings have a balance | Booking status PAID | 1. Call payBalance | IllegalStateException "Only pending bookings have a balance to pay" | – |
| UC-007-TC-006 | Unknown booking | Booking id not found | findById returns empty | 1. Call payBalance | IllegalArgumentException "Booking not found" | – |

## Use Case: UC-008 - Cancel Booking

| Field | Details |
|---|---|
| Use Case ID | UC-008 |
| Use Case Name | Cancel Booking |
| Use Case Description | A customer cancels a booking and the refund is worked out from the cancellation rules. |

The test cases below are derived from the use case and written against `CancellationServiceImpl` (nothing mocked: TC-001 to TC-010) and `BookingServiceImpl.cancelBooking` (TC-011 to TC-015), with the same five mocks as UC-006. For `cancelBooking`: launch 100 days away, booking total 500,000, paid 100,000, mass 100 kg.

| ID | Test Case Name | Description | Preconditions (stubbing) | Test Steps | Expected Results | Test Data |
|---|---|---|---|---|---|---|
| UC-008-TC-001 | Fee rate schedule | Fee rate at each boundary (BR-10); one parameterized test, 8 rows | None | 1. Call getCancellationFeeRate | 0.90 / 0.90 / 0.60 / 0.60 / 0.30 / 0.30 / 0.10 / 0.10 | days 0, 29, 30, 89, 90, 179, 180, 400 |
| UC-008-TC-002 | After launch date | Negative days rejected | None | 1. Call getCancellationFeeRate | IllegalArgumentException "Cannot cancel a booking after the launch date" | days -1 |
| UC-008-TC-003 | Long delay | Delay > 14 days refunds all paid (BR-14) | None | 1. Call calculateRefund | 40,000 (amount paid) | total 100,000; paid 40,000; 5 days; delay 15 |
| UC-008-TC-004 | Delay exactly 14 | Boundary: normal fee applies | None | 1. Call calculateRefund | 10,000 | total/paid 100,000; 10 days; delay 14 |
| UC-008-TC-005 | Deposit larger than fee | Deposit (20%) is kept (BR-11) | None | 1. Call calculateRefund | 80,000 | total/paid 100,000; 200 days |
| UC-008-TC-006 | Fee larger than deposit | Fee is kept | None | 1. Call calculateRefund | 40,000 | total/paid 100,000; 60 days |
| UC-008-TC-007 | Floored at zero | Paid less than the deposit | None | 1. Call calculateRefund | 0 | total 100,000; paid 10,000; 100 days |
| UC-008-TC-008 | Rounded to cents | Refund has at most 2 decimals | None | 1. Call calculateRefund | ≈ 800.56 (2 decimals) | total 1000; paid 1000.555; 200 days |
| UC-008-TC-009 | Negative days | Rejected when no long delay | None | 1. Call calculateRefund | IllegalArgumentException "Cannot cancel a booking after the launch date" | days -3; delay 0 |
| UC-008-TC-010 | Long delay after launch date | Full refund even if days are negative | None | 1. Call calculateRefund | 20,000 | days -3; delay 30; paid 20,000 |
| UC-008-TC-011 | Cancel stores refund | Refund comes from CancellationService | Booking PENDING, compliance NOT_REQUIRED, review deadline set; calculateRefund(500000, 100000, 100, 0) returns 80,000 | 1. Call cancelBooking | status CANCELLED; refund 80,000; compliance unchanged; deadline null | – |
| UC-008-TC-012 | Cancel with compliance pending | Compliance review is cancelled too (BR-16) | Booking PAID, compliance PENDING; refund stub returns 0 | 1. Call cancelBooking | complianceStatus CANCELLED | – |
| UC-008-TC-013 | Already cancelled | Cannot cancel twice | Booking CANCELLED | 1. Call cancelBooking<br>2. Verify save never called | IllegalStateException "This booking can no longer be cancelled" | – |
| UC-008-TC-014 | Completed | Cannot cancel a completed booking | Booking COMPLETED | 1. Call cancelBooking | IllegalStateException "This booking can no longer be cancelled" | – |
| UC-008-TC-015 | Unknown booking | Booking id not found | findById returns empty | 1. Call cancelBooking | IllegalArgumentException "Booking not found" | – |

## Use Case: UC-009 - Rebook After Launch Delay

| Field | Details |
|---|---|
| Use Case ID | UC-009 |
| Use Case Name | Rebook After Launch Delay |
| Use Case Description | A customer moves a booking to another launch at no charge when the original launch is delayed more than 14 days. |

The test cases below are derived from the use case and written against `BookingServiceImpl.rebook`, with the same five mocks as UC-006. Booking total 500,000, paid 100,000, mass 100 kg.

| ID | Test Case Name | Description | Preconditions (stubbing) | Test Steps | Expected Results | Test Data |
|---|---|---|---|---|---|---|
| UC-009-TC-001 | Free rebook | Delay > 14 days allows moving to a new launch (BR-14) | Old launch delay 15; new launch open with room | 1. Call rebook | Booking now points at the new launch; saved | – |
| UC-009-TC-002 | Delay exactly 14 | Boundary: not eligible | Old launch delay 14 | 1. Call rebook<br>2. Verify save never called | IllegalStateException message contains "delayed more than 14 days" (full text: "Free rebooking is only allowed when the launch is delayed more than 14 days") | – |
| UC-009-TC-003 | Unknown new launch | New launch id not found | Old delay 20; findById empty | 1. Call rebook | IllegalArgumentException "Launch not found" | – |
| UC-009-TC-004 | Scrubbed new launch | Replacement must not be scrubbed (BR-13) | Old delay 20; new launch SCRUBBED | 1. Call rebook | IllegalStateException "This launch has been scrubbed" | – |
| UC-009-TC-005 | Past new launch | Replacement date must be in the future | Old delay 20; new launch date = today | 1. Call rebook | IllegalStateException "This launch is no longer taking bookings" | – |
| UC-009-TC-006 | New launch full | Replacement needs capacity (BR-12) | Old delay 20; new launch max 150 with 100 kg booked | 1. Call rebook<br>2. Verify save never called | IllegalStateException, message contains "only 50.0 kg of capacity left" | booking mass 100 |

## Use Case: UC-010 - Take Apollo Timeline Quiz

| Field | Details |
|---|---|
| Use Case ID | UC-010 |
| Use Case Name | Take Apollo Timeline Quiz |
| Use Case Description | A logged-in user orders five Apollo events. A perfect score earns a one-time 5% discount. |

The test cases below are derived from the use case and written against `QuizServiceImpl`. Mocked: `QuizResultRepository`, `UserRepository`. Correct positions for the order shown are `[3, 5, 1, 4, 2]`.

| ID | Test Case Name | Description | Preconditions (stubbing) | Test Steps | Expected Results | Test Data |
|---|---|---|---|---|---|---|
| UC-010-TC-001 | Five events | Quiz shows 5 events | None | 1. Call getEventsToOrder, getEventCount | size 5; count 5 | – |
| UC-010-TC-002 | Perfect answers | Score 5, perfect result saved | User found; no spent discount; no unused perfect result | 1. Call submitAnswers<br>2. Capture saved result | Score 5; saved result perfect, score 5 | [3,5,1,4,2] |
| UC-010-TC-003 | Wrong answers | Score counts correct only; non-perfect result saved | Same as above | 1. Call submitAnswers | Score 1; saved result not perfect | [1,1,1,1,1] |
| UC-010-TC-004 | Null answer | A null position counts wrong | Same as above | 1. Call submitAnswers | Score 4 | [3,null,1,4,2] |
| UC-010-TC-005 | Unused discount exists | No new result saved | User found; unused perfect result exists | 1. Call submitAnswers<br>2. Verify save never called | Score 5; nothing saved | [3,5,1,4,2] |
| UC-010-TC-006 | Null user id | Must be logged in | None | 1. Call submitAnswers | RuleViolationException "Please log in to take the quiz."; repository untouched | userId null |
| UC-010-TC-007 | Unknown user | User not found | findById empty | 1. Call submitAnswers | RuleViolationException "Please log in to take the quiz." | userId 7 |
| UC-010-TC-008 | Discount already spent | Once per account (BR-05) | User found; existsByUserIdAndDiscountUsedTrue true | 1. Call submitAnswers<br>2. Verify save never called | RuleViolationException message contains "already used your quiz discount" | – |
| UC-010-TC-009 | Null answer list | Answers required | User found; discount not spent | 1. Call submitAnswers | RuleViolationException "Please give a position for every event." | null |
| UC-010-TC-010 | Wrong number of answers | Every event needs a position | User found; discount not spent | 1. Call submitAnswers | RuleViolationException "Please give a position for every event." | [1,2,3,4] |
| UC-010-TC-011 | hasUnusedDiscount, null user | No discount; repository untouched | None | 1. Call hasUnusedDiscount | false | null |
| UC-010-TC-012 | hasUnusedDiscount, found | Unused perfect result exists | findFirst... returns a result | 1. Call hasUnusedDiscount | true | userId 7 |
| UC-010-TC-013 | hasUnusedDiscount, none | No unused perfect result | findFirst... returns empty | 1. Call hasUnusedDiscount | false | userId 7 |
| UC-010-TC-014 | markDiscountUsed, null user | Does nothing | None | 1. Call markDiscountUsed | Repository untouched | null |
| UC-010-TC-015 | markDiscountUsed, found | Flags result and saves it | findFirst... returns a result | 1. Call markDiscountUsed<br>2. Verify save | discountUsed true; save(result) called | userId 7 |
| UC-010-TC-016 | markDiscountUsed, none | Nothing to mark | findFirst... returns empty | 1. Call markDiscountUsed<br>2. Verify save never called | Nothing saved | userId 7 |

## Use Case: UC-016 - View and Filter Bookings

| Field | Details |
|---|---|
| Use Case ID | UC-016 |
| Use Case Name | View and Filter Bookings |
| Use Case Description | A visitor or customer views the bookings list, optionally filtered by customer name. |

The test cases below are derived from the use case and written against `BookingServiceImpl.findAll` and `findByCustomer`, with the same five mocks as UC-006.

| ID | Test Case Name | Description | Preconditions (stubbing) | Test Steps | Expected Results | Test Data |
|---|---|---|---|---|---|---|
| UC-016-TC-001 | List all bookings | findAll returns the repository's list | findAll returns 2 bookings | 1. Call findAll | Same list returned | – |
| UC-016-TC-002 | Filter by customer | findByCustomer uses customer name | findByCustomerName("Acme") returns 1 booking | 1. Call findByCustomer | Same list returned | "Acme" |

## Coverage and complexity (JaCoCo 0.8.10, `./mvnw test`, report in `target/site/jacoco/index.html`)

| Class | Tests | Branches covered | Lines missed | Highest method Cxty |
|---|---|---|---|---|---|---|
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


## Traceability matrix (use case → unit tests → system tests)

| Use case | Business rules | Unit tests (Mockito) | System tests (Playwright) |
|---|---|---|---|
| UC-005 Request Booking Quote | BR-01 to BR-07 | 23 tests: UC-005-TC-001 … TC-023 | 8 tests: UC-005-ST-001 … ST-008 |
| UC-006 Create Payload Booking | BR-08, BR-12, BR-13, BR-15 | 10 tests: UC-006-TC-001 … TC-010 | 8 tests: UC-006-ST-001 … ST-008 |
| UC-007 Pay Booking Balance | BR-08, BR-09, BR-15 | 6 tests: UC-007-TC-001 … TC-006 | 4 tests: UC-007-ST-001 … ST-004 |
| UC-008 Cancel Booking | BR-10, BR-11, BR-14 | 15 tests: UC-008-TC-001 … TC-015 | 6 tests: UC-008-ST-001 … ST-006 |
| UC-009 Rebook After Launch Delay | BR-12, BR-13, BR-14 | 6 tests: UC-009-TC-001 … TC-006 | 4 tests: UC-009-ST-001 … ST-004 |
| UC-010 Take Apollo Timeline Quiz | BR-05 | 16 tests: UC-010-TC-001 … TC-016 | 7 tests: UC-010-ST-001 … ST-007 |
| UC-016 View and Filter Bookings | – | 2 tests: UC-016-TC-001 … TC-002 | 3 tests: UC-016-ST-001 … ST-003 |

Unit tests for UC-016 (list/filter) are `BookingServiceImplTest` UC-016-TC-001/002 and appear above under UC-016.

### Unit test traceability

| Test case | Business rule | JUnit method |
|---|---|---|
| UC-005-TC-001 | BR-01 | `PricingServiceImplTest.basePriceRoundsMassUp` |
| UC-005-TC-002 | – | `PricingServiceImplTest.basePriceForWholeMass` |
| UC-005-TC-003 | – | `PricingServiceImplTest.basePriceRejectsZeroMass` |
| UC-005-TC-004 | – | `PricingServiceImplTest.basePriceRejectsNegativeMass` |
| UC-005-TC-005 | BR-02 | `PricingServiceImplTest.surchargeIsZeroForOneUnit` |
| UC-005-TC-006 | – | `PricingServiceImplTest.surchargeAddsFifteenPercentPerExtraUnit` |
| UC-005-TC-007 | – | `PricingServiceImplTest.surchargeRejectsSizeBelowOne` |
| UC-005-TC-008 | BR-03 | `PricingServiceImplTest.leoMultiplier` |
| UC-005-TC-009 | – | `PricingServiceImplTest.gtoMultiplier` |
| UC-005-TC-010 | – | `PricingServiceImplTest.unknownOrbitRejected` |
| UC-005-TC-011 | – | `PricingServiceImplTest.nullOrbitRejected` |
| UC-005-TC-012 | – | `PricingServiceImplTest.noDiscounts` |
| UC-005-TC-013 | BR-04 | `PricingServiceImplTest.loyaltyDiscountAtThreeLaunches` |
| UC-005-TC-014 | BR-05 | `PricingServiceImplTest.quizDiscount` |
| UC-005-TC-015 | BR-06 | `PricingServiceImplTest.fridayDiscount` |
| UC-005-TC-016 | – | `PricingServiceImplTest.nullDateGetsNoFridayDiscount` |
| UC-005-TC-017 | BR-07 | `PricingServiceImplTest.allDiscountsApplySuccessively` |
| UC-005-TC-018 | – | `PricingServiceImplTest.totalPricePlainLeo` |
| UC-005-TC-019 | – | `PricingServiceImplTest.totalPriceWithEverything` |
| UC-005-TC-020 | – | `PricingServiceImplTest.totalPriceRoundedToCents` |
| UC-005-TC-021 | – | `PricingServiceImplTest.totalPriceRejectsInvalidMass` |
| UC-005-TC-022 | – | `BookingServiceImplTest.quoteUsesLoyaltyAndQuizDiscount` |
| UC-005-TC-023 | – | `BookingServiceImplTest.quoteForNewCustomer` |
| UC-006-TC-001 | BR-08 | `BookingServiceImplTest.createsPendingBookingWithDeposit` |
| UC-006-TC-002 | – | `BookingServiceImplTest.exportControlledNeedsComplianceReview` |
| UC-006-TC-003 | – | `BookingServiceImplTest.hazardousNeedsComplianceReview` |
| UC-006-TC-004 | – | `BookingServiceImplTest.quizDiscountMarkedUsedAfterSave` |
| UC-006-TC-005 | – | `BookingServiceImplTest.balanceDueTodayWhenLaunchIsSoon` |
| UC-006-TC-006 | – | `BookingServiceImplTest.rejectsUnknownLaunch` |
| UC-006-TC-007 | BR-13 | `BookingServiceImplTest.rejectsScrubbedLaunch` |
| UC-006-TC-008 | – | `BookingServiceImplTest.rejectsLaunchHappeningToday` |
| UC-006-TC-009 | BR-12 | `BookingServiceImplTest.rejectsWhenOverCapacity` |
| UC-006-TC-010 | – | `BookingServiceImplTest.acceptsBookingThatExactlyFillsCapacity` |
| UC-007-TC-001 | – | `BookingServiceImplTest.payBalanceBeforeDueDate` |
| UC-007-TC-002 | – | `BookingServiceImplTest.payBalanceOnDueDate` |
| UC-007-TC-003 | BR-09 | `BookingServiceImplTest.payBalanceAfterDueDateCancels` |
| UC-007-TC-004 | – | `BookingServiceImplTest.payBalanceRejectedWhilePendingCompliance` |
| UC-007-TC-005 | – | `BookingServiceImplTest.payBalanceRejectedWhenNotPending` |
| UC-007-TC-006 | – | `BookingServiceImplTest.payBalanceRejectedForUnknownBooking` |
| UC-008-TC-001 | BR-10 | `CancellationServiceImplTest.feeRateBoundaries` |
| UC-008-TC-002 | – | `CancellationServiceImplTest.feeRateRejectsNegativeDays` |
| UC-008-TC-003 | BR-14 | `CancellationServiceImplTest.longDelayRefundsAllPaid` |
| UC-008-TC-004 | – | `CancellationServiceImplTest.delayOfFourteenDaysDoesNotQualify` |
| UC-008-TC-005 | BR-11 | `CancellationServiceImplTest.depositKeptWhenLargerThanFee` |
| UC-008-TC-006 | – | `CancellationServiceImplTest.feeKeptWhenLargerThanDeposit` |
| UC-008-TC-007 | – | `CancellationServiceImplTest.refundFlooredAtZero` |
| UC-008-TC-008 | – | `CancellationServiceImplTest.refundRoundedToCents` |
| UC-008-TC-009 | – | `CancellationServiceImplTest.refundRejectsNegativeDays` |
| UC-008-TC-010 | – | `CancellationServiceImplTest.longDelayIgnoresNegativeDays` |
| UC-008-TC-011 | – | `BookingServiceCancelRebookTest.cancelStoresRefund` |
| UC-008-TC-012 | BR-16 | `BookingServiceCancelRebookTest.cancelCancelsPendingCompliance` |
| UC-008-TC-013 | – | `BookingServiceCancelRebookTest.cancelRejectsCancelledBooking` |
| UC-008-TC-014 | – | `BookingServiceCancelRebookTest.cancelRejectsCompletedBooking` |
| UC-008-TC-015 | – | `BookingServiceCancelRebookTest.cancelRejectsUnknownBooking` |
| UC-009-TC-001 | BR-14 | `BookingServiceCancelRebookTest.rebookMovesBookingToNewLaunch` |
| UC-009-TC-002 | – | `BookingServiceCancelRebookTest.rebookRejectsDelayOfFourteenDays` |
| UC-009-TC-003 | – | `BookingServiceCancelRebookTest.rebookRejectsUnknownNewLaunch` |
| UC-009-TC-004 | BR-13 | `BookingServiceCancelRebookTest.rebookRejectsScrubbedNewLaunch` |
| UC-009-TC-005 | – | `BookingServiceCancelRebookTest.rebookRejectsPastNewLaunch` |
| UC-009-TC-006 | BR-12 | `BookingServiceCancelRebookTest.rebookRejectsFullNewLaunch` |
| UC-010-TC-001 | – | `QuizServiceImplTest.quizShowsFiveEvents` |
| UC-010-TC-002 | – | `QuizServiceImplTest.perfectAnswersSavePerfectResult` |
| UC-010-TC-003 | – | `QuizServiceImplTest.wrongAnswersSaveNonPerfectResult` |
| UC-010-TC-004 | – | `QuizServiceImplTest.nullAnswerCountsAsWrong` |
| UC-010-TC-005 | – | `QuizServiceImplTest.noSaveWhenUnusedDiscountExists` |
| UC-010-TC-006 | – | `QuizServiceImplTest.rejectsNullUserId` |
| UC-010-TC-007 | – | `QuizServiceImplTest.rejectsUnknownUser` |
| UC-010-TC-008 | BR-05 | `QuizServiceImplTest.rejectsWhenDiscountAlreadySpent` |
| UC-010-TC-009 | – | `QuizServiceImplTest.rejectsNullAnswers` |
| UC-010-TC-010 | – | `QuizServiceImplTest.rejectsWrongNumberOfAnswers` |
| UC-010-TC-011 | – | `QuizServiceImplTest.noDiscountForNullUser` |
| UC-010-TC-012 | – | `QuizServiceImplTest.hasDiscountWhenUnusedPerfectResultExists` |
| UC-010-TC-013 | – | `QuizServiceImplTest.noDiscountWhenNoUnusedPerfectResult` |
| UC-010-TC-014 | – | `QuizServiceImplTest.markUsedIgnoresNullUser` |
| UC-010-TC-015 | – | `QuizServiceImplTest.markUsedFlagsAndSavesResult` |
| UC-010-TC-016 | – | `QuizServiceImplTest.markUsedDoesNothingWithoutResult` |
| UC-016-TC-001 | – | `BookingServiceImplTest.findAllReturnsRepositoryBookings` |
| UC-016-TC-002 | – | `BookingServiceImplTest.findByCustomerFiltersByName` |

## System tests – Playwright, Nate's customer flows (`src/test/java/org/cpts422/orbitbook/system/`)
Each class is `@Tag("system")` with a `@DisplayName`, flows are `@Nested` classes, locators are role/label/text based, and there is no `Thread.sleep`. Run with `./mvnw test -Dgroups=system`; CI should skip them with `-DexcludedGroups=system`. Every test uses its own uniquely named customer, so tests do not depend on each other or on order.

| ID | Test Case Name | Business rule / flow | Class.method |
|---|---|---|---|
| UC-005-ST-001 | 100 kg, 1U, LEO costs 1,000,000 (BR-01, BR-02, BR-03) | UC-005 | `QuoteSystemTest.plainLeoQuote` |
| UC-005-ST-002 | size surcharge and GTO multiplier are added (BR-02, BR-03) | UC-005 | `QuoteSystemTest.sizeSurchargeAndGtoMultiplier` |
| UC-005-ST-003 | mass is rounded up to whole kilograms (BR-01) | UC-005 | `QuoteSystemTest.massIsRoundedUp` |
| UC-005-ST-004 | customer with 3 completed launches gets the 15% loyalty discount (BR-04) | UC-005 | `QuoteSystemTest.loyaltyDiscountForMaxar` |
| UC-005-ST-005 | a quote does not create a booking | UC-005 | `QuoteSystemTest.quoteCreatesNoBooking` |
| UC-005-ST-006 | zero mass is rejected (A1, BR-01) | UC-005 | `QuoteSystemTest.zeroMassRejected` |
| UC-005-ST-007 | size below 1U is rejected (A1, BR-02) | UC-005 | `QuoteSystemTest.sizeBelowOneUnitRejected` |
| UC-005-ST-008 | unknown orbit is rejected and named (A2, BR-03) | UC-005 | `QuoteSystemTest.unknownOrbitRejected` |
| UC-006-ST-001 | valid booking is pending with a 20% deposit and a balance due date (BR-08) | UC-006 | `BookingSystemTest.validBooking` |
| UC-006-ST-002 | export-controlled payload starts a compliance review with a deadline (BR-15) | UC-006 | `BookingSystemTest.exportControlledStartsComplianceReview` |
| UC-006-ST-003 | hazardous payload starts a compliance review with a deadline (BR-15) | UC-006 | `BookingSystemTest.hazardousPayloadStartsComplianceReview` |
| UC-006-ST-004 | launch inside 90 days has its balance due today (BR-08) | UC-006 | `BookingSystemTest.balanceDueTodayWhenLaunchIsClose` |
| UC-006-ST-005 | scrubbed launch cannot be booked (A1, BR-13) | UC-006 | `BookingSystemTest.scrubbedLaunchRefused` |
| UC-006-ST-006 | launch that already left cannot be booked (A1, BR-13) | UC-006 | `BookingSystemTest.pastLaunchRefused` |
| UC-006-ST-007 | payload heavier than the launch can carry is declined (A2, BR-12) | UC-006 | `BookingSystemTest.overCapacityDeclined` |
| UC-006-ST-008 | booking with a size below 1U is refused and not saved (A3, BR-02) | UC-006 | `BookingSystemTest.invalidSizeIsNotBooked` |
| UC-007-ST-001 | paying a pending booking marks it PAID and pays the full price | UC-007 | `PayBalanceSystemTest.payPendingBooking` |
| UC-007-ST-002 | balance due today can still be paid on the due date (BR-08) | UC-007 | `PayBalanceSystemTest.payOnDueDate` |
| UC-007-ST-003 | an already paid booking has no balance to pay (A1) | UC-007 | `PayBalanceSystemTest.alreadyPaidBooking` |
| UC-007-ST-004 | balance cannot be paid while compliance review is pending (A2, BR-15) | UC-007 | `PayBalanceSystemTest.compliancePending` |
| UC-008-ST-001 | cancelling with only the deposit paid refunds nothing (BR-11) | UC-008 | `CancelBookingSystemTest.depositOnlyRefundsNothing` |
| UC-008-ST-002 | paid in full, 180+ days out: the 20% deposit is kept, 80% comes back (BR-10, BR-11) | UC-008 | `CancelBookingSystemTest.paidInFullFarOut` |
| UC-008-ST-003 | paid in full, 90-179 days out: 30% fee, 70% comes back (BR-10) | UC-008 | `CancelBookingSystemTest.paidInFullMidRange` |
| UC-008-ST-004 | launch delayed more than 14 days: everything paid is refunded (BR-14) | UC-008 | `CancelBookingSystemTest.longDelayRefundsEverythingPaid` |
| UC-008-ST-005 | cancelling a booking in compliance review cancels the review too | UC-008 | `CancelBookingSystemTest.cancelEndsPendingComplianceReview` |
| UC-008-ST-006 | a cancelled booking cannot be cancelled again (A1) | UC-008 | `CancelBookingSystemTest.cannotCancelTwice` |
| UC-009-ST-001 | booking on a long-delayed launch moves to another launch at no charge (BR-14) | UC-009 | `RebookSystemTest.rebookFreeAfterLongDelay` |
| UC-009-ST-002 | launch delayed 14 days or less gives no free rebooking (A1, BR-14) | UC-009 | `RebookSystemTest.refusedWhenLaunchIsNotDelayed` |
| UC-009-ST-003 | scrubbed replacement launch is refused (A2, BR-13) | UC-009 | `RebookSystemTest.refusedWhenReplacementIsScrubbed` |
| UC-009-ST-004 | replacement launch without enough capacity is refused (A3, BR-12) | UC-009 | `RebookSystemTest.refusedWhenReplacementHasNoCapacity` |
| UC-010-ST-001 | all five events in the right order is a perfect score (BR-05) | UC-010 | `QuizSystemTest.perfectScore` |
| UC-010-ST-002 | a wrong order shows the score and earns no discount (BR-05) | UC-010 | `QuizSystemTest.wrongOrderEarnsNoDiscount` |
| UC-010-ST-003 | visitor who is not logged in is sent to the login page (A1) | UC-010 | `QuizSystemTest.visitorIsRedirectedToLogin` |
| UC-010-ST-004 | a perfect score takes 5% off the next quote and the quiz page says so (BR-05) | UC-010 | `QuizSystemTest.perfectScoreDiscountsQuote` |
| UC-010-ST-005 | booking spends the discount: next quote is full price and the quiz cannot be retaken (BR-05) | UC-010 | `QuizSystemTest.bookingSpendsTheDiscount` |
| UC-010-ST-006 | submission with an unanswered event is refused and earns nothing (A2) | UC-010 | `QuizSystemTest.missingAnswerIsRefused` |
| UC-010-ST-007 | loyalty and quiz discounts are applied one after another (BR-04, BR-05, BR-07) | UC-010 | `QuizSystemTest.loyaltyAndQuizDiscountsStack` |
| UC-016-ST-001 | filter shows only the named customer's bookings | UC-016 | `BookingSystemTest.filterShowsOnlyThatCustomer` |
| UC-016-ST-002 | blank filter shows all bookings, including seeded ones (A1) | UC-016 | `BookingSystemTest.blankFilterShowsEverything` |
| UC-016-ST-003 | filter with no match shows no bookings (A2) | UC-016 | `BookingSystemTest.filterWithNoMatchShowsNothing` |
