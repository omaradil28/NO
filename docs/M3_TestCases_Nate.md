# OrbitBook – Test Case Documentation, unit tests (Nate's classes)

This replaces `M2_TestCases_Nate.md`. Changes after the Milestone 2 feedback ("test case format, traceability, stubbing/steps/expected results"):
- IDs use the team's `UC-nn-TC-nn` style (the use case number is the same as in the specification).
- Every row now names the business rule it checks and the JUnit method that implements it (traceability). The same ID is the start of the `@DisplayName`, so the test report and this table match.
- The **Preconditions (stubbing)** column describes what each mock returns (the `when(...).thenReturn(...)` lines in the test); **Test Steps** are numbered; **Expected Results** give the value or the exact exception message. Every error test now asserts the exact exception type and message (no broad `assertThrows`).

Classes covered: `PricingServiceImpl`, `CancellationServiceImpl`, `BookingServiceImpl`, `QuizServiceImpl`.
Framework: JUnit 5 + Mockito (`@ExtendWith(MockitoExtension.class)`, `@Mock`, `@InjectMocks`). No `@SpringBootTest`, no real database.
Result: 85 tests, 0 failures. JaCoCo 0.8.10: 100% branch and 100% line coverage on all four classes; highest method Cxty is 5.
Test code: `src/test/java/org/cpts422/orbitbook/services/`.

Common test data: today = 2026-11-12 (Thursday); Friday = 2026-11-13; Monday = 2026-11-16.

## Pricing – PricingServiceImplTest (UC-05)
Preconditions: none. `PricingServiceImpl` has no dependencies, so nothing is mocked.

| ID | Test Case Name | Description | Preconditions (stubbing) | Test Steps | Expected Results | Test Data | Business rule | JUnit method |
|---|---|---|---|---|---|---|---|---|
| UC-05-TC-01 | Base price rounds mass up | Billable mass is rounded up to whole kg (BR-01) | None | 1. Call calculateBasePrice | 1,010,000 | massKg 100.2 | BR-01 | `PricingServiceImplTest.basePriceRoundsMassUp` |
| UC-05-TC-02 | Base price, whole mass | Exact kg is not rounded | None | 1. Call calculateBasePrice | 100,000 | massKg 10 | – | `PricingServiceImplTest.basePriceForWholeMass` |
| UC-05-TC-03 | Base price rejects zero | Mass must be positive | None | 1. Call calculateBasePrice | IllegalArgumentException "Payload mass must be greater than 0 kg" | massKg 0 | – | `PricingServiceImplTest.basePriceRejectsZeroMass` |
| UC-05-TC-04 | Base price rejects negative | Mass must be positive | None | 1. Call calculateBasePrice | IllegalArgumentException "Payload mass must be greater than 0 kg" | massKg -5 | – | `PricingServiceImplTest.basePriceRejectsNegativeMass` |
| UC-05-TC-05 | No surcharge at 1U | First unit is free of surcharge (BR-02) | None | 1. Call calculateSizeSurcharge | 0 | base 1,000,000; size 1 | BR-02 | `PricingServiceImplTest.surchargeIsZeroForOneUnit` |
| UC-05-TC-06 | Surcharge per extra unit | 15% of base per unit beyond the first | None | 1. Call calculateSizeSurcharge | 300,000 | base 1,000,000; size 3 | – | `PricingServiceImplTest.surchargeAddsFifteenPercentPerExtraUnit` |
| UC-05-TC-07 | Size below 1U rejected | Size must be at least 1U | None | 1. Call calculateSizeSurcharge | IllegalArgumentException "Payload size must be at least 1U" | size 0 | – | `PricingServiceImplTest.surchargeRejectsSizeBelowOne` |
| UC-05-TC-08 | LEO multiplier | LEO = 1.0, case-insensitive (BR-03) | None | 1. Call getOrbitMultiplier | 1.0 | "leo" | BR-03 | `PricingServiceImplTest.leoMultiplier` |
| UC-05-TC-09 | GTO multiplier | GTO = 1.5, case-insensitive | None | 1. Call getOrbitMultiplier | 1.5 | "GTO" | – | `PricingServiceImplTest.gtoMultiplier` |
| UC-05-TC-10 | Unknown orbit | Other orbits are rejected | None | 1. Call getOrbitMultiplier | IllegalArgumentException "Unknown orbit: MARS" | "MARS" | – | `PricingServiceImplTest.unknownOrbitRejected` |
| UC-05-TC-11 | Null orbit | Orbit is required | None | 1. Call getOrbitMultiplier | IllegalArgumentException "Target orbit is required" | null | – | `PricingServiceImplTest.nullOrbitRejected` |
| UC-05-TC-12 | No discounts | Nothing qualifies | None | 1. Call applyDiscounts | Price unchanged: 1000 | price 1000; 2 launches; no quiz; Monday | – | `PricingServiceImplTest.noDiscounts` |
| UC-05-TC-13 | Loyalty discount | 15% off at 3 completed launches (BR-04) | None | 1. Call applyDiscounts | 850 | price 1000; 3 launches | BR-04 | `PricingServiceImplTest.loyaltyDiscountAtThreeLaunches` |
| UC-05-TC-14 | Quiz discount | 5% off (BR-05) | None | 1. Call applyDiscounts | 950 | price 1000; quiz true | BR-05 | `PricingServiceImplTest.quizDiscount` |
| UC-05-TC-15 | Friday discount | 2% off on Friday (BR-06) | None | 1. Call applyDiscounts | 980 | price 1000; Friday | BR-06 | `PricingServiceImplTest.fridayDiscount` |
| UC-05-TC-16 | Null date | No Friday discount when date is null | None | 1. Call applyDiscounts | 1000 | price 1000; date null | – | `PricingServiceImplTest.nullDateGetsNoFridayDiscount` |
| UC-05-TC-17 | Discounts applied successively | All three apply one after another (BR-07) | None | 1. Call applyDiscounts | 791.35 (1000 × 0.85 × 0.95 × 0.98) | 5 launches; quiz true; Friday | BR-07 | `PricingServiceImplTest.allDiscountsApplySuccessively` |
| UC-05-TC-18 | Total, plain LEO | Base price only | None | 1. Call calculateTotalPrice | 1,000,000 | 100 kg; 1U; LEO; 0 launches; no quiz; Monday | – | `PricingServiceImplTest.totalPricePlainLeo` |
| UC-05-TC-19 | Total, everything | Surcharge + GTO + all discounts | None | 1. Call calculateTotalPrice | 1,365,078.75 | 100 kg; 2U; GTO; 3 launches; quiz; Friday | – | `PricingServiceImplTest.totalPriceWithEverything` |
| UC-05-TC-20 | Total rounded to cents | Result has at most 2 decimals | None | 1. Call calculateTotalPrice | 815,575.00 | 101 kg; 1U; LEO; 3 launches; quiz; Monday | – | `PricingServiceImplTest.totalPriceRoundedToCents` |
| UC-05-TC-21 | Total rejects invalid mass | Error from base price propagates | None | 1. Call calculateTotalPrice | IllegalArgumentException "Payload mass must be greater than 0 kg" | 0 kg | – | `PricingServiceImplTest.totalPriceRejectsInvalidMass` |

## Booking – BookingServiceImplTest (UC-05, UC-06, UC-07, UC-16)
Mocks: `BookingRepository`, `LaunchRepository`, `PricingService`, `CancellationService`, `QuizService`.
Default setup for createBooking: launch exists, status SCHEDULED, date 2027-06-01, max mass 1000 kg, no existing bookings, pricing returns 500,000, `save` returns its argument.

| ID | Test Case Name | Description | Preconditions (stubbing) | Test Steps | Expected Results | Test Data | Business rule | JUnit method |
|---|---|---|---|---|---|---|---|---|
| UC-16-TC-01 | List all bookings | findAll returns the repository's list | findAll returns 2 bookings | 1. Call findAll | Same list returned | – | – | `BookingServiceImplTest.findAllReturnsRepositoryBookings` |
| UC-16-TC-02 | Filter by customer | findByCustomer uses customer name | findByCustomerName("Acme") returns 1 booking | 1. Call findByCustomer | Same list returned | "Acme" | – | `BookingServiceImplTest.findByCustomerFiltersByName` |
| UC-05-TC-22 | Quote uses loyalty and quiz | Quote passes completed-launch count and quiz flag to pricing | hasUnusedDiscount true; countByCustomerNameAndStatus = 4; calculateTotalPrice returns 1,365,078.75 | 1. Call getQuote | 1,365,078.75 | 100 kg; 2U; GTO | – | `BookingServiceImplTest.quoteUsesLoyaltyAndQuizDiscount` |
| UC-05-TC-23 | Quote, new customer | No history, no quiz discount, no user id | hasUnusedDiscount(null) false; count 0; pricing returns 500,000 | 1. Call getQuote | 500,000 | userId null; 50 kg; LEO | – | `BookingServiceImplTest.quoteForNewCustomer` |
| UC-06-TC-01 | Valid booking | Saved as PENDING, 20% deposit, due 90 days before launch (BR-08) | Default setup; no quiz discount | 1. Call createBooking | status PENDING; orbit "LEO"; total 500,000; deposit and amountPaid 100,000; due date launch − 90 days; compliance NOT_REQUIRED; no deadline; markDiscountUsed never called | "leo"; insured true | BR-08 | `BookingServiceImplTest.createsPendingBookingWithDeposit` |
| UC-06-TC-02 | Export-controlled | Needs compliance review | Default setup | 1. Call createBooking | complianceStatus PENDING; review deadline set | exportControlled true | – | `BookingServiceImplTest.exportControlledNeedsComplianceReview` |
| UC-06-TC-03 | Hazardous | Needs compliance review | Default setup | 1. Call createBooking | complianceStatus PENDING; review deadline set | hazardous true | – | `BookingServiceImplTest.hazardousNeedsComplianceReview` |
| UC-06-TC-04 | Quiz discount used | Discount marked used after save | Default setup; hasUnusedDiscount true | 1. Call createBooking<br>2. Verify markDiscountUsed | markDiscountUsed(userId) called once | userId 7 | – | `BookingServiceImplTest.quizDiscountMarkedUsedAfterSave` |
| UC-06-TC-05 | Due date already passed | Balance due today when launch is within 90 days | Launch 40 days away | 1. Call createBooking | balanceDueDate = today | launch today + 40 | – | `BookingServiceImplTest.balanceDueTodayWhenLaunchIsSoon` |
| UC-06-TC-06 | Unknown launch | Launch id not found | findById returns empty | 1. Call createBooking<br>2. Verify save never called | IllegalArgumentException "Launch not found" | – | – | `BookingServiceImplTest.rejectsUnknownLaunch` |
| UC-06-TC-07 | Scrubbed launch | Cannot book a scrubbed launch (BR-13) | Launch status SCRUBBED | 1. Call createBooking | IllegalStateException "This launch has been scrubbed" | – | BR-13 | `BookingServiceImplTest.rejectsScrubbedLaunch` |
| UC-06-TC-08 | Launch today | Launch date must be in the future | Launch date = today | 1. Call createBooking | IllegalStateException "This launch is no longer taking bookings" | – | – | `BookingServiceImplTest.rejectsLaunchHappeningToday` |
| UC-06-TC-09 | Over capacity | Active mass + new mass > max (BR-12); cancelled bookings ignored | Max 500; existing 300 PAID, 150 PENDING, 400 CANCELLED | 1. Call createBooking<br>2. Verify save never called | IllegalStateException "only 50.0 kg of capacity left" | new mass 100 | BR-12 | `BookingServiceImplTest.rejectsWhenOverCapacity` |
| UC-06-TC-10 | Exactly fills capacity | Boundary: total equals max is allowed | Max 500; existing 400 PAID | 1. Call createBooking | Booking saved, status PENDING | new mass 100 | – | `BookingServiceImplTest.acceptsBookingThatExactlyFillsCapacity` |
| UC-07-TC-01 | Pay on time | Full price paid; PAID | Booking PENDING, compliance NOT_REQUIRED, due in 10 days; save returns booking | 1. Call payBalance | status PAID; amountPaid = total 500,000 | – | – | `BookingServiceImplTest.payBalanceBeforeDueDate` |
| UC-07-TC-02 | Pay on due date | Boundary: due date itself is on time | Booking PENDING, compliance APPROVED, due today | 1. Call payBalance | status PAID | – | – | `BookingServiceImplTest.payBalanceOnDueDate` |
| UC-07-TC-03 | Pay after due date | Booking cancelled, deposit kept (BR-09) | Booking PENDING, due yesterday | 1. Call payBalance<br>2. Verify save | IllegalStateException "booking was cancelled and the deposit is kept"; status CANCELLED; refund 0; saved | – | BR-09 | `BookingServiceImplTest.payBalanceAfterDueDateCancels` |
| UC-07-TC-04 | Compliance pending | Cannot pay before review is approved | Booking PENDING, compliance PENDING | 1. Call payBalance<br>2. Verify save never called | IllegalStateException "Compliance review must be approved" | – | – | `BookingServiceImplTest.payBalanceRejectedWhilePendingCompliance` |
| UC-07-TC-05 | Not pending | Only PENDING bookings have a balance | Booking status PAID | 1. Call payBalance | IllegalStateException "Only pending bookings have a balance to pay" | – | – | `BookingServiceImplTest.payBalanceRejectedWhenNotPending` |
| UC-07-TC-06 | Unknown booking | Booking id not found | findById returns empty | 1. Call payBalance | IllegalArgumentException "Booking not found" | – | – | `BookingServiceImplTest.payBalanceRejectedForUnknownBooking` |

## Cancel and rebook – BookingServiceCancelRebookTest (UC-08, UC-09)
Same five mocks as above. Launch 100 days away, booking total 500,000, paid 100,000, mass 100 kg.

| ID | Test Case Name | Description | Preconditions (stubbing) | Test Steps | Expected Results | Test Data | Business rule | JUnit method |
|---|---|---|---|---|---|---|---|---|
| UC-08-TC-11 | Cancel stores refund | Refund comes from CancellationService | Booking PENDING, compliance NOT_REQUIRED, review deadline set; calculateRefund(500000, 100000, 100, 0) returns 80,000 | 1. Call cancelBooking | status CANCELLED; refund 80,000; compliance unchanged; deadline null | – | – | `BookingServiceCancelRebookTest.cancelStoresRefund` |
| UC-08-TC-12 | Cancel with compliance pending | Compliance review is cancelled too (BR-16) | Booking PAID, compliance PENDING; refund stub returns 0 | 1. Call cancelBooking | complianceStatus CANCELLED | – | BR-16 | `BookingServiceCancelRebookTest.cancelCancelsPendingCompliance` |
| UC-08-TC-13 | Already cancelled | Cannot cancel twice | Booking CANCELLED | 1. Call cancelBooking<br>2. Verify save never called | IllegalStateException "This booking can no longer be cancelled" | – | – | `BookingServiceCancelRebookTest.cancelRejectsCancelledBooking` |
| UC-08-TC-14 | Completed | Cannot cancel a completed booking | Booking COMPLETED | 1. Call cancelBooking | IllegalStateException "This booking can no longer be cancelled" | – | – | `BookingServiceCancelRebookTest.cancelRejectsCompletedBooking` |
| UC-08-TC-15 | Unknown booking | Booking id not found | findById returns empty | 1. Call cancelBooking | IllegalArgumentException "Booking not found" | – | – | `BookingServiceCancelRebookTest.cancelRejectsUnknownBooking` |
| UC-09-TC-01 | Free rebook | Delay > 14 days allows moving to a new launch (BR-14) | Old launch delay 15; new launch open with room | 1. Call rebook | Booking now points at the new launch; saved | – | BR-14 | `BookingServiceCancelRebookTest.rebookMovesBookingToNewLaunch` |
| UC-09-TC-02 | Delay exactly 14 | Boundary: not eligible | Old launch delay 14 | 1. Call rebook<br>2. Verify save never called | IllegalStateException message contains "delayed more than 14 days" (full text: "Free rebooking is only allowed when the launch is delayed more than 14 days") | – | – | `BookingServiceCancelRebookTest.rebookRejectsDelayOfFourteenDays` |
| UC-09-TC-03 | Unknown new launch | New launch id not found | Old delay 20; findById empty | 1. Call rebook | IllegalArgumentException "Launch not found" | – | – | `BookingServiceCancelRebookTest.rebookRejectsUnknownNewLaunch` |
| UC-09-TC-04 | Scrubbed new launch | Replacement must not be scrubbed (BR-13) | Old delay 20; new launch SCRUBBED | 1. Call rebook | IllegalStateException "This launch has been scrubbed" | – | BR-13 | `BookingServiceCancelRebookTest.rebookRejectsScrubbedNewLaunch` |
| UC-09-TC-05 | Past new launch | Replacement date must be in the future | Old delay 20; new launch date = today | 1. Call rebook | IllegalStateException "This launch is no longer taking bookings" | – | – | `BookingServiceCancelRebookTest.rebookRejectsPastNewLaunch` |
| UC-09-TC-06 | New launch full | Replacement needs capacity (BR-12) | Old delay 20; new launch max 150 with 100 kg booked | 1. Call rebook<br>2. Verify save never called | IllegalStateException, message contains "only 50.0 kg of capacity left" | booking mass 100 | BR-12 | `BookingServiceCancelRebookTest.rebookRejectsFullNewLaunch` |

## Cancellation fees and refunds – CancellationServiceImplTest (UC-08)
Preconditions: none. No dependencies, so nothing is mocked.

| ID | Test Case Name | Description | Preconditions (stubbing) | Test Steps | Expected Results | Test Data | Business rule | JUnit method |
|---|---|---|---|---|---|---|---|---|
| UC-08-TC-01 (×8) | Fee rate schedule | Fee rate at each boundary (BR-10); one parameterized test, 8 rows | None | 1. Call getCancellationFeeRate | 0.90 / 0.90 / 0.60 / 0.60 / 0.30 / 0.30 / 0.10 / 0.10 | days 0, 29, 30, 89, 90, 179, 180, 400 | BR-10 | `CancellationServiceImplTest.feeRateBoundaries` |
| UC-08-TC-02 | After launch date | Negative days rejected | None | 1. Call getCancellationFeeRate | IllegalArgumentException "Cannot cancel a booking after the launch date" | days -1 | – | `CancellationServiceImplTest.feeRateRejectsNegativeDays` |
| UC-08-TC-03 | Long delay | Delay > 14 days refunds all paid (BR-14) | None | 1. Call calculateRefund | 40,000 (amount paid) | total 100,000; paid 40,000; 5 days; delay 15 | BR-14 | `CancellationServiceImplTest.longDelayRefundsAllPaid` |
| UC-08-TC-04 | Delay exactly 14 | Boundary: normal fee applies | None | 1. Call calculateRefund | 10,000 | total/paid 100,000; 10 days; delay 14 | – | `CancellationServiceImplTest.delayOfFourteenDaysDoesNotQualify` |
| UC-08-TC-05 | Deposit larger than fee | Deposit (20%) is kept (BR-11) | None | 1. Call calculateRefund | 80,000 | total/paid 100,000; 200 days | BR-11 | `CancellationServiceImplTest.depositKeptWhenLargerThanFee` |
| UC-08-TC-06 | Fee larger than deposit | Fee is kept | None | 1. Call calculateRefund | 40,000 | total/paid 100,000; 60 days | – | `CancellationServiceImplTest.feeKeptWhenLargerThanDeposit` |
| UC-08-TC-07 | Floored at zero | Paid less than the deposit | None | 1. Call calculateRefund | 0 | total 100,000; paid 10,000; 100 days | – | `CancellationServiceImplTest.refundFlooredAtZero` |
| UC-08-TC-08 | Rounded to cents | Refund has at most 2 decimals | None | 1. Call calculateRefund | ≈ 800.56 (2 decimals) | total 1000; paid 1000.555; 200 days | – | `CancellationServiceImplTest.refundRoundedToCents` |
| UC-08-TC-09 | Negative days | Rejected when no long delay | None | 1. Call calculateRefund | IllegalArgumentException "Cannot cancel a booking after the launch date" | days -3; delay 0 | – | `CancellationServiceImplTest.refundRejectsNegativeDays` |
| UC-08-TC-10 | Long delay after launch date | Full refund even if days are negative | None | 1. Call calculateRefund | 20,000 | days -3; delay 30; paid 20,000 | – | `CancellationServiceImplTest.longDelayIgnoresNegativeDays` |

## Quiz – QuizServiceImplTest (UC-10)
Mocks: `QuizResultRepository`, `UserRepository`. Correct positions for the order shown are `[3, 5, 1, 4, 2]`.

| ID | Test Case Name | Description | Preconditions (stubbing) | Test Steps | Expected Results | Test Data | Business rule | JUnit method |
|---|---|---|---|---|---|---|---|---|
| UC-10-TC-01 | Five events | Quiz shows 5 events | None | 1. Call getEventsToOrder, getEventCount | size 5; count 5 | – | – | `QuizServiceImplTest.quizShowsFiveEvents` |
| UC-10-TC-02 | Perfect answers | Score 5, perfect result saved | User found; no spent discount; no unused perfect result | 1. Call submitAnswers<br>2. Capture saved result | Score 5; saved result perfect, score 5 | [3,5,1,4,2] | – | `QuizServiceImplTest.perfectAnswersSavePerfectResult` |
| UC-10-TC-03 | Wrong answers | Score counts correct only; non-perfect result saved | Same as above | 1. Call submitAnswers | Score 1; saved result not perfect | [1,1,1,1,1] | – | `QuizServiceImplTest.wrongAnswersSaveNonPerfectResult` |
| UC-10-TC-04 | Null answer | A null position counts wrong | Same as above | 1. Call submitAnswers | Score 4 | [3,null,1,4,2] | – | `QuizServiceImplTest.nullAnswerCountsAsWrong` |
| UC-10-TC-05 | Unused discount exists | No new result saved | User found; unused perfect result exists | 1. Call submitAnswers<br>2. Verify save never called | Score 5; nothing saved | [3,5,1,4,2] | – | `QuizServiceImplTest.noSaveWhenUnusedDiscountExists` |
| UC-10-TC-06 | Null user id | Must be logged in | None | 1. Call submitAnswers | RuleViolationException "Please log in to take the quiz."; repository untouched | userId null | – | `QuizServiceImplTest.rejectsNullUserId` |
| UC-10-TC-07 | Unknown user | User not found | findById empty | 1. Call submitAnswers | RuleViolationException "Please log in to take the quiz." | userId 7 | – | `QuizServiceImplTest.rejectsUnknownUser` |
| UC-10-TC-08 | Discount already spent | Once per account (BR-05) | User found; existsByUserIdAndDiscountUsedTrue true | 1. Call submitAnswers<br>2. Verify save never called | RuleViolationException message contains "already used your quiz discount" | – | BR-05 | `QuizServiceImplTest.rejectsWhenDiscountAlreadySpent` |
| UC-10-TC-09 | Null answer list | Answers required | User found; discount not spent | 1. Call submitAnswers | RuleViolationException "Please give a position for every event." | null | – | `QuizServiceImplTest.rejectsNullAnswers` |
| UC-10-TC-10 | Wrong number of answers | Every event needs a position | User found; discount not spent | 1. Call submitAnswers | RuleViolationException "Please give a position for every event." | [1,2,3,4] | – | `QuizServiceImplTest.rejectsWrongNumberOfAnswers` |
| UC-10-TC-11 | hasUnusedDiscount, null user | No discount; repository untouched | None | 1. Call hasUnusedDiscount | false | null | – | `QuizServiceImplTest.noDiscountForNullUser` |
| UC-10-TC-12 | hasUnusedDiscount, found | Unused perfect result exists | findFirst... returns a result | 1. Call hasUnusedDiscount | true | userId 7 | – | `QuizServiceImplTest.hasDiscountWhenUnusedPerfectResultExists` |
| UC-10-TC-13 | hasUnusedDiscount, none | No unused perfect result | findFirst... returns empty | 1. Call hasUnusedDiscount | false | userId 7 | – | `QuizServiceImplTest.noDiscountWhenNoUnusedPerfectResult` |
| UC-10-TC-14 | markDiscountUsed, null user | Does nothing | None | 1. Call markDiscountUsed | Repository untouched | null | – | `QuizServiceImplTest.markUsedIgnoresNullUser` |
| UC-10-TC-15 | markDiscountUsed, found | Flags result and saves it | findFirst... returns a result | 1. Call markDiscountUsed<br>2. Verify save | discountUsed true; save(result) called | userId 7 | – | `QuizServiceImplTest.markUsedFlagsAndSavesResult` |
| UC-10-TC-16 | markDiscountUsed, none | Nothing to mark | findFirst... returns empty | 1. Call markDiscountUsed<br>2. Verify save never called | Nothing saved | userId 7 | – | `QuizServiceImplTest.markUsedDoesNothingWithoutResult` |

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
| UC-05 Request Booking Quote | BR-01 to BR-07 | 23 tests: UC-05-TC-01 … TC-23 | 8 tests: UC-05-ST-01 … ST-08 |
| UC-06 Create Payload Booking | BR-08, BR-12, BR-13, BR-15 | 10 tests: UC-06-TC-01 … TC-10 | 8 tests: UC-06-ST-01 … ST-08 |
| UC-07 Pay Booking Balance | BR-08, BR-09, BR-15 | 6 tests: UC-07-TC-01 … TC-06 | 4 tests: UC-07-ST-01 … ST-04 |
| UC-08 Cancel Booking | BR-10, BR-11, BR-14 | 14 tests: UC-08-TC-02 … TC-15 | 6 tests: UC-08-ST-01 … ST-06 |
| UC-09 Rebook After Launch Delay | BR-12, BR-13, BR-14 | 6 tests: UC-09-TC-01 … TC-06 | 4 tests: UC-09-ST-01 … ST-04 |
| UC-10 Take Apollo Timeline Quiz | BR-05 | 16 tests: UC-10-TC-01 … TC-16 | 7 tests: UC-10-ST-01 … ST-07 |
| UC-16 View and Filter Bookings | – | 2 tests: UC-16-TC-01 … TC-02 | 3 tests: UC-16-ST-01 … ST-03 |

Unit tests for UC-16 (list/filter) are `BookingServiceImplTest` UC-16-TC-01/02 and appear above under UC-16.

## System tests – Playwright, Nate's customer flows (`src/test/java/org/cpts422/orbitbook/system/`)
Each class is `@Tag("system")` with a `@DisplayName`, flows are `@Nested` classes, locators are role/label/text based, and there is no `Thread.sleep`. Run with `./mvnw test -Dgroups=system`; CI should skip them with `-DexcludedGroups=system`. Every test uses its own uniquely named customer, so tests do not depend on each other or on order.

| ID | Test Case Name | Business rule / flow | Class.method |
|---|---|---|---|
| UC-05-ST-01 | 100 kg, 1U, LEO costs 1,000,000 (BR-01, BR-02, BR-03) | UC-05 | `QuoteSystemTest.plainLeoQuote` |
| UC-05-ST-02 | size surcharge and GTO multiplier are added (BR-02, BR-03) | UC-05 | `QuoteSystemTest.sizeSurchargeAndGtoMultiplier` |
| UC-05-ST-03 | mass is rounded up to whole kilograms (BR-01) | UC-05 | `QuoteSystemTest.massIsRoundedUp` |
| UC-05-ST-04 | customer with 3 completed launches gets the 15% loyalty discount (BR-04) | UC-05 | `QuoteSystemTest.loyaltyDiscountForMaxar` |
| UC-05-ST-05 | a quote does not create a booking | UC-05 | `QuoteSystemTest.quoteCreatesNoBooking` |
| UC-05-ST-06 | zero mass is rejected (A1, BR-01) | UC-05 | `QuoteSystemTest.zeroMassRejected` |
| UC-05-ST-07 | size below 1U is rejected (A1, BR-02) | UC-05 | `QuoteSystemTest.sizeBelowOneUnitRejected` |
| UC-05-ST-08 | unknown orbit is rejected and named (A2, BR-03) | UC-05 | `QuoteSystemTest.unknownOrbitRejected` |
| UC-06-ST-01 | valid booking is pending with a 20% deposit and a balance due date (BR-08) | UC-06 | `BookingSystemTest.validBooking` |
| UC-06-ST-02 | export-controlled payload starts a compliance review with a deadline (BR-15) | UC-06 | `BookingSystemTest.exportControlledStartsComplianceReview` |
| UC-06-ST-03 | hazardous payload starts a compliance review with a deadline (BR-15) | UC-06 | `BookingSystemTest.hazardousPayloadStartsComplianceReview` |
| UC-06-ST-04 | launch inside 90 days has its balance due today (BR-08) | UC-06 | `BookingSystemTest.balanceDueTodayWhenLaunchIsClose` |
| UC-06-ST-05 | scrubbed launch cannot be booked (A1, BR-13) | UC-06 | `BookingSystemTest.scrubbedLaunchRefused` |
| UC-06-ST-06 | launch that already left cannot be booked (A1, BR-13) | UC-06 | `BookingSystemTest.pastLaunchRefused` |
| UC-06-ST-07 | payload heavier than the launch can carry is declined (A2, BR-12) | UC-06 | `BookingSystemTest.overCapacityDeclined` |
| UC-06-ST-08 | booking with a size below 1U is refused and not saved (A3, BR-02) | UC-06 | `BookingSystemTest.invalidSizeIsNotBooked` |
| UC-07-ST-01 | paying a pending booking marks it PAID and pays the full price | UC-07 | `PayBalanceSystemTest.payPendingBooking` |
| UC-07-ST-02 | balance due today can still be paid on the due date (BR-08) | UC-07 | `PayBalanceSystemTest.payOnDueDate` |
| UC-07-ST-03 | an already paid booking has no balance to pay (A1) | UC-07 | `PayBalanceSystemTest.alreadyPaidBooking` |
| UC-07-ST-04 | balance cannot be paid while compliance review is pending (A2, BR-15) | UC-07 | `PayBalanceSystemTest.compliancePending` |
| UC-08-ST-01 | cancelling with only the deposit paid refunds nothing (BR-11) | UC-08 | `CancelBookingSystemTest.depositOnlyRefundsNothing` |
| UC-08-ST-02 | paid in full, 180+ days out: the 20% deposit is kept, 80% comes back (BR-10, BR-11) | UC-08 | `CancelBookingSystemTest.paidInFullFarOut` |
| UC-08-ST-03 | paid in full, 90-179 days out: 30% fee, 70% comes back (BR-10) | UC-08 | `CancelBookingSystemTest.paidInFullMidRange` |
| UC-08-ST-04 | launch delayed more than 14 days: everything paid is refunded (BR-14) | UC-08 | `CancelBookingSystemTest.longDelayRefundsEverythingPaid` |
| UC-08-ST-05 | cancelling a booking in compliance review cancels the review too | UC-08 | `CancelBookingSystemTest.cancelEndsPendingComplianceReview` |
| UC-08-ST-06 | a cancelled booking cannot be cancelled again (A1) | UC-08 | `CancelBookingSystemTest.cannotCancelTwice` |
| UC-09-ST-01 | booking on a long-delayed launch moves to another launch at no charge (BR-14) | UC-09 | `RebookSystemTest.rebookFreeAfterLongDelay` |
| UC-09-ST-02 | launch delayed 14 days or less gives no free rebooking (A1, BR-14) | UC-09 | `RebookSystemTest.refusedWhenLaunchIsNotDelayed` |
| UC-09-ST-03 | scrubbed replacement launch is refused (A2, BR-13) | UC-09 | `RebookSystemTest.refusedWhenReplacementIsScrubbed` |
| UC-09-ST-04 | replacement launch without enough capacity is refused (A3, BR-12) | UC-09 | `RebookSystemTest.refusedWhenReplacementHasNoCapacity` |
| UC-10-ST-01 | all five events in the right order is a perfect score (BR-05) | UC-10 | `QuizSystemTest.perfectScore` |
| UC-10-ST-02 | a wrong order shows the score and earns no discount (BR-05) | UC-10 | `QuizSystemTest.wrongOrderEarnsNoDiscount` |
| UC-10-ST-03 | visitor who is not logged in is sent to the login page (A1) | UC-10 | `QuizSystemTest.visitorIsRedirectedToLogin` |
| UC-10-ST-04 | a perfect score takes 5% off the next quote and the quiz page says so (BR-05) | UC-10 | `QuizSystemTest.perfectScoreDiscountsQuote` |
| UC-10-ST-05 | booking spends the discount: next quote is full price and the quiz cannot be retaken (BR-05) | UC-10 | `QuizSystemTest.bookingSpendsTheDiscount` |
| UC-10-ST-06 | submission with an unanswered event is refused and earns nothing (A2) | UC-10 | `QuizSystemTest.missingAnswerIsRefused` |
| UC-10-ST-07 | loyalty and quiz discounts are applied one after another (BR-04, BR-05, BR-07) | UC-10 | `QuizSystemTest.loyaltyAndQuizDiscountsStack` |
| UC-16-ST-01 | filter shows only the named customer's bookings | UC-16 | `BookingSystemTest.filterShowsOnlyThatCustomer` |
| UC-16-ST-02 | blank filter shows all bookings, including seeded ones (A1) | UC-16 | `BookingSystemTest.blankFilterShowsEverything` |
| UC-16-ST-03 | filter with no match shows no bookings (A2) | UC-16 | `BookingSystemTest.filterWithNoMatchShowsNothing` |
