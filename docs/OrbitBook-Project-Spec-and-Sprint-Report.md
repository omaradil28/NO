# OrbitBook
## Project Specification and Sprint Report

**Final product documentation**
**Course:** CptS 422
**Team:** NO
**Team members:** Omar Adil, Nathaniel Gaines, Maximus Upton
**Prepared:** 19 October 2026



[[PAGEBREAK]]

# Revision History

| Version | Date | Milestone | Summary of changes |
|---|---|---|---|
| 0.1 | 15 October 2026 | Milestone 1 | Initial repository-based specification and sprint report. |
| 0.2 | 15 October 2026 | Milestone 1 | Added a commit-grounded summary of Maximus's code and documentation contributions. |
| 0.3 | 19 October 2026 | Milestone 1 update | Added account, manifest, launch operations, and quiz/discount features found in the repository. |
| 0.4 | 19 October 2026 | Milestone 1 requirements review | Added numbered business rules, complete use cases, handout-aligned structure, and updated README/PDF content. |
| 0.5 | 19 October 2026 | Milestone 1 submission review | Added requirement-to-use-case traceability, corrected documentation for the current application, and tightened the sprint report to the requested length. |
| 1.0 | 19 October 2026 | Milestone 1 final | Finalized project scope, business rules, use cases, current implementation notes, README, and combined PDF. |
| 1.1 | 12 November 2026 | Milestone 1 contributions update | Added commit-by-commit evidence of Maximus's Milestone 1 contributions to Appendix A and the sprint report. |
| 1.2 | 12 November 2026 | Milestone 2 | Added Maximus's Milestone 2 unit-test suite, JaCoCo setup, and `PasswordHasher` fix to Appendix A and the sprint report. |
| 1.3 | 12 November 2026 | Milestone 2 | Added Nathaniel's Milestone 2 Sprint 2 entry: unit tests for the pricing, cancellation, booking, and quiz services. |
| 1.4 | 3 December 2026 | Milestone 3 | Added Maximus's Milestone 3 mutation testing, CI workflow, and typed-exception changes to Appendix A and the sprint report. |
| 1.5 | 3 December 2026 | Milestone 3 | Added Omar's Milestone 3 system tests, unit test cases and traceability, mutation and performance results, and bug entries. |

# Table of Contents

- Introduction
- Product Overview
- Specification Status and Sources
- Stakeholders and Roles
- Scope
- Implemented Business Rules
- Functional Requirements
- Use Cases
- Data and Application Design
- Acceptance Checks
- Known Product Limitations
- Appendix A — Maximus Upton Detailed Contribution (Milestone 1, Milestone 2, and Milestone 3)
- Appendix B — Omar Adil Contribution
- Appendix C — Nathaniel Gaines Detailed Contribution
- Glossary
- Sprint Report
  - Sprint 1 (Milestone 1)
  - Sprint 2 (Milestone 2)
  - Sprint 3 (Milestone 3)

# Introduction

## Purpose

OrbitBook is a course-project application for booking satellite payload space
on rideshare launches. It provides business-rule-driven pricing, booking and
payment workflows, and operational tools for reviewing and managing launch
manifests.

## Scope

This is the final Milestone 1 requirements specification and sprint report for
OrbitBook, dated 19 October 2026. It describes the product scope, business
rules, functional requirements, complete use cases, implementation overview,
acceptance checks, known limitations, and team contributions. Business rules
and limitations are documented against the delivered application.

## Intended users

The intended users are satellite payload customers, launch manifest managers,
and compliance reviewers. Customers use booking and account features; launch
manifest managers use operational pages; compliance reviewers are intended to
review sensitive payload bookings. Current compliance endpoints are not
restricted to an authenticated compliance officer.

# Product Overview

OrbitBook is a Spring MVC web application for reserving satellite payload space
on rideshare launches. Customers can create accounts, browse launches, request
price quotes, take an Apollo timeline quiz, create and manage bookings, and
maintain a profile. Launch manifest managers can review bookings and manage
launch manifests, including bumping payloads, recording delays, and scrubbing
launches. Bookings involving export-controlled or hazardous payloads also
enter a compliance review queue.

The application uses Spring Boot 3.1.3, Java 17, Spring MVC, Thymeleaf, Spring
Data JPA, and an in-memory H2 database. The current UI is served at
`http://localhost:8080`.

# Specification Status and Sources

This final specification was checked against the OrbitBook source, the project
checklist, and the repository history through 19 October 2026. Business rules
describe the behavior delivered in the application; the known-gaps section
identifies limitations that remain in the final product.


# Stakeholders and Roles

- **Customer / payload operator:** Requests quotes and manages bookings.
- **Launch manifest manager:** Can access manager pages and perform
  service-guarded manifest operations when logged in with the manager role.
- **Compliance officer:** A sample user role exists, and the application
  provides a pending-review screen with approve and reject actions. The
  compliance endpoints do not currently enforce sign-in or role-based access
  control.

# Scope

## Included in the current implementation

- Register, log in, log out, and update account profile details.
- Browse launches with capacity summaries and view/filter bookings.
- Calculate booking quotes using mass, payload size, destination orbit, and
  eligible discounts, including a one-use quiz discount.
- Create bookings subject to launch-date, scrubbed-status, and payload-mass
  capacity checks.
- Collect a deposit, track the balance due date, and accept balance payment.
- Calculate cancellation refunds and allow rebooking for launches delayed
  more than 14 days.
- Review bookings awaiting manifest review, confirm or deny them, and view
  launch manifests with active bookings and remaining capacity.
- Bump the lowest-priority booking, delay launches, and scrub launches with
  refunds for active bookings.
- Take an Apollo timeline quiz; a perfect score earns a 5% discount applied
  automatically to the user's next booking.
- Route export-controlled or hazardous-material bookings to compliance review.
- Approve or reject pending compliance reviews and automatically release
  expired reviews.
- Seed sample users, launches, and bookings at application startup.

## Not included in the current implementation

- Persistent production storage; the configured H2 database is in memory.
- An insurance pricing, policy, or claims workflow; the current booking form
  records an insured flag.
- A launch-creation/editing screen; the launch-management pages operate on
  existing launches.
- A production-grade password hashing or account recovery/administrator
  unlock workflow.

# Implemented Business Rules

These numbered rules define the final documented OrbitBook behavior for this
deliverable.

## Pricing and quiz

- **BR-01 — Mass price:** Payload mass must be positive. Billable mass is
  rounded up to a whole kilogram and multiplied by $10,000 per kg.
- **BR-02 — Payload size:** Size must be at least 1U. Each unit beyond the
  first adds a surcharge of 15% of the base mass price.
- **BR-03 — Orbit multiplier:** LEO uses 1.0 and GTO uses 1.5; any other orbit
  is rejected.
- **BR-04 — Loyalty discount:** Customers with at least three completed
  launches receive a 15% discount.
- **BR-05 — Quiz discount:** A perfect Apollo timeline quiz earns a 5%
  discount. The discount is account-associated, automatically applied to the
  next booking, and usable only once per account.
- **BR-06 — Friday discount:** A booking dated Friday receives a 2% discount.
- **BR-07 — Discount calculation and rounding:** Eligible discounts are
  applied successively to the running price after the orbit multiplier. The
  final quote is rounded to cents.

## Booking, capacity, and cancellation

- **BR-08 — Deposit and due date:** A booking records a 20% deposit, rounded
  to cents. The balance is due 90 days before launch; if that date is already
  past at booking time, the due date is the booking date.
- **BR-09 — Missed balance:** Paying after the balance due date cancels the
  booking and retains the deposit.
- **BR-10 — Cancellation fee schedule:** The fee rate is 10% at least 180 days
  before launch, 30% at 90-179 days, 60% at 30-89 days, and 90% at 0-29 days.
- **BR-11 — Cancellation refund:** The fee is calculated from amount paid.
  The amount retained is at least the original deposit. Refund is amount paid
  minus amount retained, floored at zero and rounded to cents.
- **BR-12 — Capacity:** Active booking mass must not exceed launch maximum
  mass. Cancelled bookings do not count toward used capacity.
- **BR-13 — Booking availability:** New bookings and replacement launches
  require a launch date in the future and a launch not marked SCRUBBED.
- **BR-14 — Long-delay cancellation/rebooking:** A recorded delay greater than
  14 days entitles the customer to a full refund of amount paid on
  cancellation, or a no-charge rebooking to an available future launch with
  capacity. A delay of exactly 14 days does not qualify.

## Compliance and account access

- **BR-15 — Compliance review:** Export-controlled or hazardous-material
  bookings require review and receive a deadline seven days after creation.
  A pending review blocks balance payment.
- **BR-16 — Compliance rejection/expiry:** Rejection or deadline expiry
  cancels the booking and refunds amount paid. The scheduler checks expired
  reviews every 60 seconds; approve/reject requests also detect expired
  deadlines.
- **BR-17 — Registration identity:** Email is trimmed, lowercased, validated
  for basic email syntax, and unique. Self-registration creates CUSTOMER
  accounts only.
- **BR-18 — Credential fields:** Name is required and 2-50 characters.
  Password must contain at least eight characters, including a letter and a
  digit. The current implementation stores a salted SHA-256 hash.
- **BR-19 — Login lockout:** Five consecutive failed password attempts lock
  the account. Successful login resets the failed-attempt counter. The
  implementation does not impose the example handout's 15-minute window.
- **BR-20 — Profile changes:** Name and email edits use registration
  validation and cannot claim another user's email. Changing a password
  requires the current password and a valid new password.
- **BR-21 — Access control:** Launch browsing requires a logged-in user.
  Manifest operations require the LAUNCH_MANIFEST_MANAGER role. Compliance
  endpoints currently have no corresponding authorization guard.

## Manifest and launch operation

- **BR-22 — Manifest review:** Only a manager may confirm or deny bookings
  awaiting review. Confirmation requires a non-scrubbed launch within
  capacity. Denial cancels the booking and refunds amount paid.
- **BR-23 — Bumping:** The most recently made active booking is treated as
  lowest priority. Bumping cancels it and records a refund of amount paid plus
  10% compensation.
- **BR-24 — Delay and scrub:** Delay increments must be 1-365 days and add to
  the recorded delay. A scrubbed launch cannot be delayed or scrubbed again.
  Scrubbing cancels active bookings and refunds amount paid.

# Functional Requirements

These requirements describe the current application, with important security
limitations called out rather than treated as intended behavior.

| ID | Requirement | Related use cases |
|---|---|---|
| FR-01 | The application shall display bookings and allow filtering by customer name. | UC-16 |
| FR-02 | The application shall calculate a quote from validated mass, size, orbit, and eligible discounts. | UC-05 |
| FR-03 | The application shall reject booking on unavailable launches or bookings exceeding remaining capacity. | UC-06 |
| FR-04 | The application shall record deposits/balance due dates, accept eligible balance payment, and cancel missed balances. | UC-06, UC-07 |
| FR-05 | The application shall calculate cancellation refunds and support qualifying delay refunds/rebooking. | UC-08, UC-09 |
| FR-06 | The application shall route flagged bookings to compliance review and support approval, rejection, and expiry. | UC-06, UC-15 |
| FR-07 | The application shall support registration, login/logout, lockout, profile edits, and password changes. | UC-01, UC-02, UC-03 |
| FR-08 | The application shall show launch capacity summaries to logged-in users. | UC-04 |
| FR-09 | The application shall provide manager-authorized booking review, manifest, bump, delay, and scrub operations. | UC-11, UC-12, UC-13, UC-14 |
| FR-10 | The application shall offer an Apollo timeline quiz and apply a perfect-score discount to one later booking. | UC-05, UC-06, UC-10 |

# Use Cases

The following use cases are written against the current implementation.
“System” means OrbitBook, not an actor. Alternative flows document observable
validation and rule failures; unavailable-system flows are omitted. Business
rule IDs refer to the implementation-derived rules above and remain subject
to team approval.

## Use case summary

| ID | Name | Primary actor |
|---|---|---|
| UC-01 | Register Customer Account | Visitor |
| UC-02 | Log In and Log Out | Registered User |
| UC-03 | Edit Profile and Change Password | Logged-in User |
| UC-04 | Browse Launches and Capacity | Logged-in User |
| UC-05 | Request Booking Quote | Visitor or Customer |
| UC-06 | Create Payload Booking | Visitor or Customer |
| UC-07 | Pay Booking Balance | Customer |
| UC-08 | Cancel Booking | Customer |
| UC-09 | Rebook After Launch Delay | Customer |
| UC-10 | Take Apollo Timeline Quiz | Logged-in User |
| UC-11 | Review Manifest Booking | Launch Manifest Manager |
| UC-12 | Inspect Manifest and Bump Booking | Launch Manifest Manager |
| UC-13 | Delay Launch | Launch Manifest Manager |
| UC-14 | Scrub Launch | Launch Manifest Manager |
| UC-15 | Review Compliance Booking | Compliance Reviewer (role not enforced) |
| UC-16 | View and Filter Bookings | Visitor or Customer |

## UC-01 — Register Customer Account

- **Actors:** Visitor.
- **Preconditions:** Visitor does not have an account using the desired email.
- **Trigger:** Visitor opens the registration page and submits the registration
  form.
- **Main flow:**
  1. Visitor enters name, email, and password.
  2. System normalizes the email and validates the name, email, and password
     (BR-17, BR-18).
  3. System checks that the normalized email is not already registered
     (BR-17).
  4. System creates a CUSTOMER account and stores a salted password hash
     (BR-17, BR-18).
  5. System redirects the visitor to the login page.
- **Alternative flows:**
  - **A1: Invalid name, email, or password (step 2):** System displays the
    validation error and does not create an account (BR-17, BR-18).
  - **A2: Duplicate email (step 3):** System displays an account-exists error
    and does not create another account (BR-17).
- **Postconditions:** Success: a CUSTOMER account exists and the visitor may
  log in. Failure: no new account is created and the visitor sees an error.
- **Business rules:** BR-17, BR-18.

## UC-02 — Log In and Log Out

- **Actors:** Registered User.
- **Preconditions:** User has an account and is not currently logged in.
- **Trigger:** User submits the login form, or selects Log out while logged in.
- **Main flow:**
  1. User enters email and password.
  2. System normalizes the email and checks the account lock state and
     password hash (BR-19).
  3. System resets the failed-attempt count after successful authentication
     (BR-19).
  4. System creates a session and redirects the user to the profile page.
  5. To log out, user selects Log out and the system invalidates the session.
- **Alternative flows:**
  - **A1: Invalid email/password (step 2):** System records a failed password
    attempt when the account exists, displays a generic credential error, and
    does not create a session (BR-19).
  - **A2: Account locked (step 2):** System rejects login even when the
    supplied password is correct and displays a locked-account error (BR-19).
- **Postconditions:** Success: login establishes a session; logout invalidates
  it. Failure: user remains unauthenticated.
- **Business rules:** BR-19.

## UC-03 — Edit Profile and Change Password

- **Actors:** Logged-in User.
- **Preconditions:** User has an active session and an existing account.
- **Trigger:** User opens the profile page and submits a profile or password
  change form.
- **Main flow:**
  1. User views current profile information.
  2. User submits a new name/email or current and new passwords.
  3. System validates fields, checks email uniqueness or verifies the current
     password, and saves the requested change (BR-18, BR-20).
  4. System redisplays the profile page with a success message.
- **Alternative flows:**
  - **A1: Invalid name/email or email belongs to another account (step 3):**
    System displays an error and retains the existing profile (BR-17, BR-18,
    BR-20).
  - **A2: Current password is incorrect (step 3):** System refuses the change
    and displays an error (BR-20).
  - **A3: New password fails validation (step 3):** System refuses the change
    and displays the password requirements (BR-18, BR-20).
- **Postconditions:** Success: the selected profile fields or password hash
  are updated. Failure: existing account data remains unchanged.
- **Business rules:** BR-17, BR-18, BR-20.

## UC-04 — Browse Launches and Capacity

- **Actors:** Logged-in User.
- **Preconditions:** User has an active session.
- **Trigger:** User selects Launches in the navigation bar.
- **Main flow:**
  1. System verifies the user session (BR-21).
  2. System lists launches with date, status, delay, maximum mass, used mass,
     and remaining mass (BR-12, BR-21).
  3. User reviews the launch information.
- **Alternative flows:**
  - **A1: User is not logged in (step 1):** The service rejects the request
    because no authenticated user is available; launch capacity data is not
    returned (BR-21).
- **Postconditions:** Success: user sees capacity summaries. Failure: no
  protected launch list is displayed.
- **Business rules:** BR-12, BR-21.

## UC-05 — Request Booking Quote

- **Actors:** Visitor or Customer.
- **Preconditions:** Bookings page is available; user has payload mass, size,
  and target orbit details.
- **Trigger:** User enters quote details and selects Get quote.
- **Main flow:**
  1. User enters customer name, mass, size, and orbit.
  2. System validates the pricing inputs (BR-01 through BR-03).
  3. System determines completed-launch loyalty eligibility, an optional
     account's unused quiz discount, and Friday eligibility (BR-04 through
     BR-06).
  4. System calculates the quote and displays the amount (BR-07).
- **Alternative flows:**
  - **A1: Non-positive mass or size below 1U (step 2):** System rejects the
    quote and displays a validation error (BR-01, BR-02).
  - **A2: Unknown orbit (step 2):** System rejects the quote and identifies
    the invalid orbit (BR-03).
- **Postconditions:** Success: quote is shown without creating a booking.
  Failure: no quote is produced.
- **Business rules:** BR-01 through BR-07.

## UC-06 — Create Payload Booking

- **Actors:** Visitor or Customer.
- **Preconditions:** At least one launch is present and the user has booking
  details. Authentication is not enforced by the current booking endpoint.
- **Trigger:** User submits the booking form.
- **Main flow:**
  1. User provides customer name, launch, mass, size, orbit, and optional
     insurance/compliance flags.
  2. System checks launch availability and remaining capacity (BR-12, BR-13).
  3. System calculates total price using eligible discounts (BR-01 through
     BR-07).
  4. System records booking details, a 20% deposit, and balance due date
     (BR-08).
  5. If the payload is export-controlled or hazardous, system starts
     compliance review and sets a seven-day deadline (BR-15).
  6. If an account's quiz discount is used, system marks it spent after saving
     the booking (BR-05).
  7. System displays booking confirmation.
- **Alternative flows:**
  - **A1: Launch is scrubbed or no longer in the future (step 2):** System
    refuses to create the booking (BR-13).
  - **A2: Booking exceeds available mass capacity (step 2):** System refuses
    the booking and reports remaining capacity (BR-12).
  - **A3: Invalid price inputs (step 3):** System displays the validation
    error and does not save the booking (BR-01 through BR-03).
- **Postconditions:** Success: booking and deposit are recorded; compliance
  review is pending when required. Failure: no booking is created.
- **Business rules:** BR-01 through BR-08, BR-12, BR-13, BR-15.

## UC-07 — Pay Booking Balance

- **Actors:** Customer.
- **Preconditions:** A pending booking has an unpaid balance.
- **Trigger:** Customer selects Pay balance for the booking.
- **Main flow:**
  1. System loads the booking and verifies its status.
  2. System ensures required compliance review is not pending (BR-15).
  3. System checks the balance due date (BR-08, BR-09).
  4. System records full payment and marks the booking paid.
- **Alternative flows:**
  - **A1: Booking is not pending (step 1):** System refuses payment and
    reports that the booking has no payable balance.
  - **A2: Compliance review is pending (step 2):** System refuses payment
    until the review is resolved (BR-15).
  - **A3: Balance due date has passed (step 3):** System cancels the booking,
    keeps the deposit, and displays an error (BR-09).
- **Postconditions:** Success: booking is paid. Failure: payment is not
  accepted; a missed deadline cancels the booking and forfeits the deposit.
- **Business rules:** BR-08, BR-09, BR-15.

## UC-08 — Cancel Booking

- **Actors:** Customer.
- **Preconditions:** Booking exists and is neither already cancelled nor
  completed.
- **Trigger:** Customer selects Cancel for the booking.
- **Main flow:**
  1. System loads the booking and its launch.
  2. System calculates days before launch and applies the applicable
     cancellation/refund rules (BR-10, BR-11).
  3. If launch delay exceeds 14 days, system refunds all amount paid (BR-14).
  4. System records the refund and marks the booking cancelled.
  5. If compliance review was pending, system cancels that review and clears
     its deadline.
- **Alternative flows:**
  - **A1: Booking is already cancelled or completed (step 1):** System refuses
    the cancellation.
- **Postconditions:** Success: booking is cancelled and refund amount
  recorded. Failure: booking remains unchanged.
- **Business rules:** BR-10, BR-11, BR-14, BR-16.

## UC-09 — Rebook After Launch Delay

- **Actors:** Customer.
- **Preconditions:** Existing booking is associated with a launch delayed
  more than 14 days; replacement launch exists.
- **Trigger:** Customer chooses Rebook and selects a replacement launch.
- **Main flow:**
  1. System checks original launch delay (BR-14).
  2. System checks replacement launch is in the future and not scrubbed
     (BR-13).
  3. System verifies the replacement has sufficient capacity (BR-12).
  4. System moves the booking to the replacement launch without an additional
     charge.
- **Alternative flows:**
  - **A1: Original launch delay is 14 days or less (step 1):** System refuses
    free rebooking (BR-14).
  - **A2: Replacement launch is unavailable (step 2):** System refuses
    rebooking (BR-13).
  - **A3: Replacement launch lacks capacity (step 3):** System refuses
    rebooking and reports remaining capacity (BR-12).
- **Postconditions:** Success: booking references replacement launch with
  no additional charge. Failure: original booking remains on its launch.
- **Business rules:** BR-12, BR-13, BR-14.

## UC-10 — Take Apollo Timeline Quiz

- **Actors:** Logged-in User.
- **Preconditions:** User has an account and is logged in.
- **Trigger:** User selects Quiz, orders the events, and submits the answers.
- **Main flow:**
  1. System displays five Apollo-program events in mixed order.
  2. User assigns a chronological position to every event.
  3. System verifies user identity and answer count, then calculates the score.
  4. System stores the quiz result.
  5. If every event is correctly ordered, system makes one 5% discount
     available (BR-05).
  6. System displays the result and whether the user now has an unused
     discount.
- **Alternative flows:**
  - **A1: User is not logged in (step 1):** System redirects to login.
  - **A2: Not all events have a position (step 3):** System rejects the
    submission and asks for every answer.
  - **A3: Account has already spent its one-time discount (step 3):** System
    rejects another quiz submission for a discount (BR-05).
- **Postconditions:** Success: score is recorded; a perfect score creates an
  unused discount unless the user already has one. Failure: no new result is
  recorded for the invalid submission.
- **Business rules:** BR-05.

## UC-11 — Review Manifest Booking

- **Actors:** Launch Manifest Manager.
- **Preconditions:** Manager is logged in; a booking is awaiting manifest
  review.
- **Trigger:** Manager selects Confirm or Deny on the manifest dashboard.
- **Main flow:**
  1. System verifies the manager role (BR-21).
  2. System loads the selected awaiting-review booking (BR-22).
  3. Manager confirms or denies the booking.
  4. On confirmation, system verifies launch is not scrubbed and mass use is
     within capacity, then records confirmation (BR-12, BR-13, BR-22).
  5. On denial, system cancels the booking and refunds amount paid (BR-22).
- **Alternative flows:**
  - **A1: User is not a manager (step 1):** System rejects the operation
    (BR-21).
  - **A2: Booking is missing or no longer awaiting review (step 2):** System
    displays a rule error; no second decision is recorded (BR-22).
  - **A3: Launch scrubbed or over capacity during confirmation (step 4):**
    System refuses confirmation (BR-12, BR-13, BR-22).
- **Postconditions:** Success: booking is confirmed, or denied and refunded.
  Failure: its review state remains unchanged.
- **Business rules:** BR-12, BR-13, BR-21, BR-22.

## UC-12 — Inspect Manifest and Bump Booking

- **Actors:** Launch Manifest Manager.
- **Preconditions:** Manager is logged in; selected launch exists. To bump,
  launch has at least one active booking.
- **Trigger:** Manager opens a launch manifest and optionally selects Bump
  lowest-priority booking.
- **Main flow:**
  1. System verifies manager role and displays active bookings, used mass,
     remaining capacity, and launch status (BR-12, BR-21).
  2. Manager selects Bump.
  3. System selects the most recently made active booking, cancels it, and
     records a refund of amount paid plus 10% compensation (BR-23).
  4. System refreshes the manifest and capacity values.
- **Alternative flows:**
  - **A1: User is not a manager (step 1):** System rejects access (BR-21).
  - **A2: No active booking exists (step 3):** System reports that there is
    nothing to bump (BR-23).
- **Postconditions:** Success: manager sees current manifest; a bump releases
  capacity and records compensation. Failure: no booking is changed.
- **Business rules:** BR-12, BR-21, BR-23.

## UC-13 — Delay Launch

- **Actors:** Launch Manifest Manager.
- **Preconditions:** Manager is logged in; launch exists and is not scrubbed.
- **Trigger:** Manager submits a delay in days from the launch manifest page.
- **Main flow:**
  1. System verifies manager role (BR-21).
  2. Manager enters the delay increment.
  3. System validates 1-365 days, adds it to the existing delay, and marks the
     launch delayed (BR-24).
  4. System displays the updated launch status and total delay.
- **Alternative flows:**
  - **A1: User is not a manager (step 1):** System rejects the operation
    (BR-21).
  - **A2: Delay is outside 1-365 days (step 3):** System displays a rule
    violation without changing the launch (BR-24).
  - **A3: Launch is scrubbed (step 3):** System refuses the delay (BR-24).
- **Postconditions:** Success: accumulated delay and status are saved.
  Failure: launch delay and status are unchanged.
- **Business rules:** BR-21, BR-24.

## UC-14 — Scrub Launch

- **Actors:** Launch Manifest Manager.
- **Preconditions:** Manager is logged in; launch exists and is not already
  scrubbed.
- **Trigger:** Manager selects Scrub launch and confirms the action.
- **Main flow:**
  1. System verifies manager role (BR-21).
  2. Manager confirms the scrub operation.
  3. System cancels every active booking and records a refund equal to amount
     paid (BR-24).
  4. System marks the launch SCRUBBED and displays confirmation.
- **Alternative flows:**
  - **A1: User is not a manager (step 1):** System rejects the operation
    (BR-21).
  - **A2: Launch is already scrubbed (step 2):** System refuses another scrub
    (BR-24).
- **Postconditions:** Success: launch is scrubbed and active bookings have
  full recorded refunds. Failure: launch and bookings remain unchanged.
- **Business rules:** BR-21, BR-24.

## UC-15 — Review Compliance Booking

- **Actors:** Compliance Reviewer. The current endpoints do not enforce a
  compliance-officer role.
- **Preconditions:** A booking is pending compliance review.
- **Trigger:** Reviewer opens the compliance queue and selects Approve or
  Reject; alternatively, the scheduled expiry check runs.
- **Main flow:**
  1. System displays pending bookings and their compliance flags/deadlines.
  2. Reviewer selects Approve or Reject.
  3. System verifies booking is still pending and checks its deadline
     (BR-15, BR-16).
  4. On approval, system marks review approved and clears deadline.
  5. On rejection, system cancels booking, refunds amount paid, and clears the
     deadline (BR-16).
  6. Independently, the scheduler releases pending reviews whose deadlines
     have expired, cancels their bookings, and refunds amount paid (BR-16).
- **Alternative flows:**
  - **A1: Booking is not pending (step 3):** System rejects the action.
  - **A2: Deadline has expired (step 3):** System auto-releases the booking
    instead of approving/rejecting it (BR-16).
  - **A3: No reviews are pending (step 1):** System displays an empty queue.
- **Postconditions:** Success: review and booking state reflect approval,
  rejection, or timed release. Failure: no unauthorized reviewer restriction
  is currently applied; this is a documented implementation gap.
- **Business rules:** BR-15, BR-16.

## UC-16 — View and Filter Bookings

- **Actors:** Visitor or Customer.
- **Preconditions:** Bookings page is available.
- **Trigger:** User opens `/bookings`, optionally entering a customer name in
  the filter form.
- **Main flow:**
  1. System displays available launches and the booking list.
  2. User enters a customer name and submits the filter.
  3. System displays bookings matching that customer name.
- **Alternative flows:**
  - **A1: Filter is blank (step 2):** System displays all bookings.
  - **A2: No booking matches the filter (step 3):** System displays an empty
    result list.
- **Postconditions:** Success: the requested list is displayed. Failure:
  persistent data is unchanged.
- **Business rules:** None beyond current list/filter behavior.

# Data and Application Design

- **Launch:** Name, scheduled date, maximum payload mass, status, and delay in
  days.
- **Booking:** Customer and launch references, payload details, orbit,
  insurance and compliance flags, pricing and payment amounts, booking and
  balance dates, status, and refund.
- **User:** Name, unique email, and a role value (`CUSTOMER`,
  `LAUNCH_MANIFEST_MANAGER`, or `COMPLIANCE_OFFICER`), plus authentication
  data such as a password hash, failed-login count, and lock state.
- **Quiz result:** User, score, perfect-score flag, whether the earned discount
  has been used, and quiz date.
- **Manifest review state:** Booking-level review status for awaiting review,
  confirmed, denied, or bumped bookings.
- **Compliance status:** `NOT_REQUIRED`, `PENDING`, `APPROVED`, `REJECTED`,
  `CANCELLED`, or `AUTO_RELEASED`.

Spring MVC controllers serve Thymeleaf pages for accounts, profiles, launch
browsing, bookings, quiz results, compliance reviews, and manifest management.
Service-layer role guards enforce manager access to manifest operations.
Spring Data repositories use JPA entities backed by the configured in-memory
H2 database. Startup sample data includes scheduled, delayed, and scrubbed
launches, example users, a manager account, a customer's completed bookings,
and a pending compliance booking.

# Acceptance Checks

The following checks express observable behavior in the current application.
They are suggested validation scenarios, not evidence that a test suite has
already passed.

- Start the application and confirm `/` redirects to `/bookings`.
- Register a customer with valid credentials; confirm malformed email,
  duplicate email, invalid password, and invalid name are rejected.
- Confirm five failed sign-ins lock an account, a logged-in user can update
  profile details/change password, and a non-manager cannot invoke manifest
  manager service operations.
- Browse launches while logged in and verify capacity summaries reflect
  active bookings, excluding cancelled bookings.
- Confirm the seeded launch list includes scheduled, delayed, and scrubbed
  launches and that seeded bookings appear.
- Request a quote using valid mass, size, and orbit; confirm invalid mass,
  size, and orbit values are rejected.
- Create a booking on a future, non-scrubbed launch with sufficient capacity;
  confirm the deposit is 20% and the balance date follows the 90-day rule.
- Attempt to book a scrubbed or past launch, or exceed the capacity; confirm
  the booking is rejected.
- Confirm a pending compliance review cannot be paid before approval, and
  that approval, rejection, and expiry update the booking and refund state.
- Confirm a delay greater than 14 days enables the implemented cancellation
  refund and rebooking behavior; confirm a delay of exactly 14 days does not.
- Confirm a perfect quiz earns a 5% discount, it is applied on the next
  booking, and the account cannot use it again.
- Confirm a manifest manager can confirm/deny eligible bookings, bump the
  most recently booked active payload with 10% compensation, add a valid
  delay, and scrub a launch with full refunds.

# Known Product Limitations


- Registration/login and service-layer manager role checks are implemented.
  However, the compliance controller/actions do not currently enforce a
  compliance-officer role, and the compliance template itself warns that the
  screen has no sign-in or role-based access control. Navigation visibility
  alone should not be treated as authorization.
- Booking routes do not enforce authentication or ownership. The creation
  service uses the session user ID for a quiz discount but does not currently
  attach that account to the saved `Booking`; booking actions are therefore
  not restricted to the booking's customer.
- Rebooking checks launch delay, date, scrubbed status, and capacity, but does
  not currently verify the booking is still active before moving it.
- The account lockout has no documented self-service recovery or administrator
  unlock workflow.
- Passwords currently use salted SHA-256 as a course-project implementation;
  the source itself notes that a production application should use a dedicated
  password-hashing algorithm such as BCrypt.
- The newly added manifest flow manages existing launches; creation/editing
  of launches is not present in the reviewed screens.
- The original checklist marked pricing and booking/payment/cancellation/
  rebooking work outstanding even though the implementation is now present.
  The team should reconcile that historical status with its own validation.
- Booking actions do not currently verify that the signed-in user owns the
  booking identified by a request. The booking page also displays the full
  booking list unless a customer-name filter is applied.
- Insurance is recorded as a booking flag; no insurance price or claim
  behavior was found in the current implementation.
- The configured H2 database is in-memory, so data does not persist across
  application restarts.
- The documented rules reflect the delivered implementation and product
  decisions recorded for this final deliverable.

# Appendix A — Maximus Upton Detailed Contribution

My main code contributions were adding the user/role foundation and building
the booking insurance and compliance-review workflow on top of the existing
booking application. I also corrected the database mapping for the user
entity and prepared the project's run guide and this report. The feature
summary below reflects code recorded in my commits; it does not claim
ownership of the earlier booking, pricing, and cancellation foundation.

## User accounts, roles, and booking relationships

I added a JPA `User` entity with a generated identifier, required name and
email fields, and a role stored as an enum. Email is unique so a person has a
stable account key. I introduced the `UserRole` values `CUSTOMER`,
`LAUNCH_MANIFEST_MANAGER`, and `COMPLIANCE_OFFICER`, then added repository
lookups for finding users by email or role.

I linked bookings to a user with a JPA relationship while retaining the
existing customer-name field and name-based booking lookups. That let the
application begin associating a booking with a customer record without
discarding the name-based behavior the booking page already used.

I extended startup setup to seed example accounts for a customer, a launch
manifest manager, and a compliance officer. The setup checks for an existing
email before inserting each sample user, avoiding duplicate sample accounts
when startup setup runs again against an existing database. The sample
customer's completed bookings are connected to that user record.

## Insurance and compliance data on bookings

I extended the booking model to persist the insurance choice, export-control
and hazardous-material flags, a typed compliance status, and an optional
review deadline. The compliance status distinguishes bookings that do not
need review from those pending, approved, rejected, cancelled, or automatically
released. I wired the booking form and controller through to the service so
these booking flags are stored when a customer creates a booking.

When either export-controlled or hazardous-material status is selected, the
booking service marks the review pending and sets a deadline seven days ahead.
The existing deposit flow still runs, while the balance-payment service
refuses payment until the required review is no longer pending. Cancelling a
booking clears its review deadline and changes a still-pending compliance
state to cancelled.

## Reviewer workflow and automatic release

I added a compliance page and controller to show pending reviews and provide
approve and reject actions. The review service validates that a booking exists
and is still pending before applying an action. Approval clears the deadline.
Rejection cancels the booking, clears the deadline, and records a refund equal
to the amount already paid.

I added scheduled expiry handling: the application checks for overdue pending
reviews once per minute. When a review deadline has expired, the booking is
automatically released, marked cancelled with an `AUTO_RELEASED` compliance
status, and refunded for the amount paid. The approval and rejection paths
also check the deadline directly, so a reviewer cannot act on a review that
has already expired while waiting for the next scheduled check.

## User entity mapping correction

In a follow-up fix, I mapped the user entity to the explicit database table
name `orbit_users`. This makes the entity's table mapping deliberate rather
than relying on a default table name.

## Milestone 1 commit evidence

| Date | Commit | Contribution | Key files |
|---|---|---|---|
| 13 Oct 2026 | `d4021c9` | User/role foundation, booking-to-user link, seeded sample accounts | `User`, `UserRole`, `UserRepository`, `Booking`, `BookingRepository`, `InitialSetup` |
| 14 Oct 2026 | `97c35e0` | Insurance and compliance review workflow, review page, scheduled auto-release | `ComplianceStatus`, `ComplianceReviewService`, `ComplianceController`, `ComplianceReviewScheduler`, `BookingServiceImpl`, `compliance.html`, `bookings.html` |
| 14 Oct 2026 | `6d07303` | `User` entity table mapping fix (`orbit_users`) | `User` |
| 15 Oct 2026 | `8d825af` | Draft README, specification, and sprint report | `README.md`, project report |
| 19 Oct 2026 | `270721d` | Final README, specification, and sprint report | `README.md`, project report |

Totals for these commits: 3 code commits touching 20 file changes, plus 2
documentation commits.

## Documentation and handoff

I expanded the README with Java/Maven Wrapper prerequisites and commands,
application URLs, a summary of the bookings and compliance screens, H2
connection settings, the source directory layout, and a brief explanation of
the pricing and booking workflow. I also prepared this final specification
and sprint report, documenting the delivered implementation, requirements,
use cases, and sprint contributions.

## Milestone 2: automated unit tests

For Milestone 2 I set up the project's automated test suite: six JUnit 5
test classes with Mockito (provided by `spring-boot-starter-test`), 68 test
cases in total. Each test has a display name carrying a use-case or
business-rule ID so results trace back to this specification.

| Test class | Cases | Covers |
|---|---|---|
| `AuthServiceImplTest` | 12 | UC-01 registration and UC-02 login |
| `CredentialValidatorTest` | 15 | BR-14, BR-15, BR-16 field rules (UC-01, UC-03) |
| `PasswordHasherTest` | 9 | Salted hashing for UC-01, UC-02, UC-03, including the SHA-256-unavailable error path |
| `ProfileServiceImplTest` | 11 | UC-03 profile edit and password change |
| `RoleGuardTest` | 8 | BR-21 role enforcement (UC-03, UC-04, UC-11 to UC-14) |
| `ComplianceReviewServiceTest` | 13 | UC-15 compliance review, approval, rejection, and expiry |

While validating the suite I found and fixed a defect:
`PasswordHasher.matches` threw `IllegalArgumentException` when the stored hash
contained invalid Base64. It now returns `false`, as the test and BR-21-style
safe failure expect.

Supporting configuration and setup changes:

- Added the JaCoCo Maven plugin (0.8.10) to `pom.xml`; `mvnw test` now writes
  a coverage report to `target/site/jacoco`. The latest run reports about 24%
  instruction and 31% branch coverage across the whole application, since
  controllers and repositories are not yet unit tested.
- Moved the tests from a misnamed `Upton-Tests` package into
  `org.cpts422.orbitbook.services`, matching the classes under test. Stale
  compiled classes from the old package broke Surefire until `mvnw clean` was
  run.
- Set `JAVA_HOME` to JDK 17 so the Maven Wrapper runs from a plain terminal.

| Date | Commit | Contribution |
|---|---|---|
| 12 Nov 2026 | `0699c68` | Unit tests, JaCoCo plugin, `PasswordHasher` fix |
| 12 Nov 2026 | `0b4e900` | Moved tests into the `services` package |

## Milestone 3: mutation testing, CI, and typed exceptions

For Milestone 3 I added mutation testing to the build, set up continuous
integration, and replaced generic exceptions with typed ones in the services
my tests cover.

**Mutation testing.** I added the PIT Maven plugin (`pitest-maven` 1.15.8 with
`pitest-junit5-plugin` 1.2.1) to `pom.xml`, targeting the
`org.cpts422.orbitbook.services` package and writing HTML and XML reports to
`target/pit-reports`. The README now documents the command
`./mvnw test-compile org.pitest:pitest-maven:mutationCoverage`. I wrote
`MutationKillingTest`, eight tests that each kill a specific surviving mutant
found in the PIT report:

| Mutant killed | Test checks |
|---|---|
| `BookingServiceImpl:73,75,76,78,79` removed setters | A created booking keeps its customer name, mass, size units, export-controlled flag, and hazardous-material flag |
| `BookingServiceImpl:108` removed `setRefundAmount(0)` | A late balance payment cancels the booking with a zero refund |
| `QuizServiceImpl:105` `findUser` returning null | The saved quiz result belongs to the user |
| `ManifestServiceImpl:133` boundary | Mass used exactly equal to the maximum is not over capacity |
| `LaunchStatusServiceImpl:79` (`days < 1`) | A 1-day delay is valid |
| `LaunchStatusServiceImpl:79` (`days > 365`) | A 365-day delay is valid |
| `PasswordHasher:44` removed `MessageDigest.update` | The salt changes the hash |

I then ran PIT on the whole `services` package. It generated 303 mutations and
killed 302 (99%); the one survivor was a changed conditional boundary on
`if (refund < 0)` in `CancellationServiceImpl.calculateRefund` (line 38). It is
an equivalent mutant: `refund <= 0` gives the same result, because a refund of
exactly 0 is set to 0 either way, so no test can kill it. I rewrote the check
as `Math.max(0, amountPaid - amountKept)`, which behaves identically and has no
such mutant, and added a test that checks a refund of exactly 0, a negative
refund, and a refund one dollar above the deposit.

| Mutation run | Mutations | Killed | Survived | Test strength |
|---|---|---|---|---|
| Before the `CancellationServiceImpl` change | 303 | 302 (99%) | 1 | 99% |
| After the `CancellationServiceImpl` change | 301 | 301 (100%) | 0 | 100% |

Both runs had 100% line coverage of the mutated classes (484 of 484 lines in
the first run).
**Continuous integration.** I created a GitHub Actions workflow
(`.github/workflows/ci.yml`) that runs on pushes and pull requests to `main`.
It first used a Python template, so I added a `requirements.txt` documenting
that the project is Java/Maven and has no pip dependencies. A Copilot coding
agent task I started then switched the workflow to JDK 17 (Temurin) running
`./mvnw test`, and I merged it as pull request #4.

**Typed exceptions.** Following the Milestone 2 feedback on broad exception
assertions, I replaced generic `IllegalStateException` and
`IllegalArgumentException` throws with dedicated exception types in
`BookingServiceImpl` (`BalanceDeadlineMissedException`),
`ComplianceReviewService` (`ComplianceReviewExpiredException`,
`ComplianceReviewNotPendingException`, `InvalidBookingRecordException`,
`BookingNotFoundException`), and `PasswordHasher`
(`PasswordHashingUnavailableException`). I updated `AuthServiceImplTest`,
`ComplianceReviewServiceTest`, `CredentialValidatorTest`,
`MutationKillingTest`, `PasswordHasherTest`, `ProfileServiceImplTest`, and
`RoleGuardTest` to assert the exact exception type and message.

| Date | Commit | Contribution |
|---|---|---|
| 2 Dec 2026 | `504dd96` | Created the `ci.yml` GitHub Actions workflow |
| 2 Dec 2026 | `c7d3ff5` | Added `requirements.txt` |
| 2 Dec 2026 | `9d3df0c` | PIT plugin, `MutationKillingTest`, README mutation-testing command |
| 3 Dec 2026 | `c9abba6` | CI switched to JDK 17 and `./mvnw test` (merged as PR #4, `d127f0f`) |
| 3 Dec 2026 | `177027e` | Typed exceptions and exact-exception test assertions |
| 3 Dec 2026 | Uncommitted | `CancellationServiceImpl` refund clamp rewritten as `Math.max`, refund boundary test added, second PIT run |

Totals for these commits: 5 commits (plus 3 merge commits and 1 empty planning
commit from the CI pull request) touching 16 file changes.

# Appendix B — Omar Adil Contribution

The following features, files, and workflows were added to complete user account management, launch browsing, and launch manifest administrative controls:

## 1. Account Registration, Login, and Profile Management
* **Controllers & Web Session:** Added `AuthController`, `SessionUser`, and `WebAdvice` to handle sign-in, registration, logout, session persistence, and global error message handling across pages.
* **Services & Logic:** Implemented `AuthService` (and `AuthServiceImpl`), `ProfileService` (and `ProfileServiceImpl`), `CredentialValidator`, `PasswordHasher`, and `AuthException` to handle account creation rules, password hashing, and profile updates.
* **Views & Models:** Updated the `User` domain model and created `login.html`, `register.html`, and `profile.html` templates to support customer sign-up, secure login, and name/email/password edits.

## 2. Launch Browsing and Manifest Management
* **Launch Browsing:** Added `LaunchController` and `launches.html` utilizing `CapacityCalculator` and `LaunchSummary` to calculate and report used versus remaining rocket mass capacity.
* **Manifest Dashboard:** Added `ManifestController`, `ManifestService` (and `ManifestServiceImpl`), and `ManifestView` to power the Launch Manifest Manager dashboard and review queues.
* **Role Security & Business Rules:** Added `RoleGuard` to enforce manager-only access. Implemented administrative actions to delay launches (1–365 days), scrub missions with active booking refunds, and bump low-priority bookings to maintain weight limits.
* **Views:** Created `manifest.html`, `manifest-launch.html`, and `message.html` templates for manager review and system feedback messages.

## 3. System Setup & Data Seeding
* **Manager Pre-seeding:** Added `ManagerSetup` to automatically pre-seed a default Launch Manifest Manager account (`manager@test.com` / `Passw0rd1`) into the database on application startup for immediate testing.

# Appendix C — Nathaniel Gaines Detailed Contribution

My main code contributions were the booking and pricing core of OrbitBook: the
pricing rules, the booking lifecycle (quote, booking, deposit, balance
payment, cancellation and rebooking), the cancellation fee and refund rules,
and the original launch and booking data model. On 19 October I added the
Apollo timeline quiz and connected its one-time discount to the booking flow.
Maximus later extended the booking entity with insurance and compliance
fields, and Omar added manifest fields and the account and launch-operation
features; this appendix describes my own work and does not claim theirs.

## Project skeleton, data model, and sample data

I set up the Spring Boot project skeleton. I created the `Launch` entity
(name, launch date, maximum payload mass, status, and delay in days) and the
first version of the `Booking` entity (customer, launch, payload mass, size,
orbit, total price, deposit, amount paid, balance due date, status, and refund
amount), together with `LaunchRepository` and `BookingRepository`. These
repositories are the persistence layer: the services read and save data only
through them.

I wrote the first version of the startup sample data. It loads example
launches, including one that is delayed by more than 14 days and one that is
scrubbed, a past launch, and a returning customer with completed launches, so
every business rule can be demonstrated on a fresh start. Maximus later added
sample user accounts to this setup.

## Pricing rules

`PricingServiceImpl` builds the quote in small steps. The base price is the
payload mass rounded up to the next whole kilogram times $10,000. Each size
unit above 1U adds 15% of the base price. The orbit multiplier is 1.0 for LEO
and 1.5 for GTO, and any other orbit is rejected. Discounts are then applied
one after another on the running price: 15% for a customer with at least three
completed launches, 5% for the quiz discount, and 2% for a booking made on a
Friday. The final price is rounded to cents. Each rule is a small separate
method so it can be unit tested on its own in the next milestone.

## Booking lifecycle

`BookingServiceImpl` holds the booking rules. Creating a booking checks that
the launch is not scrubbed and is in the future, and that the payload fits
within the launch's remaining mass, where cancelled bookings do not count. It
prices the booking, records a 20% deposit, and sets the balance due date to 90
days before the launch, or to the booking date if that date has passed.

Paying the balance requires a pending booking and no pending compliance
review. If the balance is paid after its due date, the booking is cancelled
and the deposit is kept. Cancelling a booking calculates the refund from the
number of days before launch and the delay of the launch. Rebooking moves a
booking to another launch at no charge only when the original launch is
delayed by more than 14 days, and checks that the new launch is open and has
enough capacity.

## Cancellation fees and refunds

`CancellationServiceImpl` applies a fee of 10% at 180 or more days before
launch, 30% at 90 to 179 days, 60% at 30 to 89 days, and 90% below 30 days.
The fee is taken from the amount paid, the amount kept is never less than the
20% deposit, and the refund is never below zero. When a launch is delayed by
more than 14 days, the whole amount paid is refunded.

## Bookings page and controller

I built the bookings page: the quote and booking form, the table of bookings
with the pay, cancel and rebook buttons, and the customer filter.
`BookingController` stays thin. It reads the request, calls the service, and
shows the resulting message. All business rules stay in the services.

## Apollo timeline quiz and discount

I added the quiz on 19 October. `QuizResult` and `QuizResultRepository` store
each attempt: the account, the score, whether it was perfect, and whether its
discount has been used. `QuizServiceImpl` shows five Apollo events in a
scrambled order, scores a submission by counting events placed in the correct
position, and treats only a perfect score as earning the discount. An account
can spend the discount only once. A submission that does not give a position
for every event is rejected, and a user who is not logged in is sent to the
login page.

I changed the quote and booking flow so the discount is found by the logged-in
user and applied automatically, replacing the earlier checkbox that anyone
could tick. The discount is marked as spent only after the discounted booking
is saved. `QuizController` and the quiz and result pages are plain forms. The
quiz, pricing, booking, payment, cancellation and rebooking flows were
exercised end to end by running the application.

# Appendix D — Milestone 3 Testing: Customer Flows

This appendix covers my Milestone 3 testing of the customer flows and the pricing,
cancellation, booking and quiz services. Test IDs use the handout's three-digit form, so
UC-005 here is UC-05 in this specification.

## Feedback log: Milestone 2 (booking, pricing, cancellation and quiz tests)

| Review | Comment | What we changed | Where |
|---|---|---|---|
| Milestone 2 | "Broad AssertThrows. Please fix this" | Every error test now checks the exact exception type and its message | `PricingServiceImplTest`, `CancellationServiceImplTest`, `BookingServiceImplTest`, `BookingServiceCancelRebookTest`, `QuizServiceImplTest` |
| Milestone 2 | Test case format: "Did you even read the instructions?" | Test cases now follow the handout's sample: `UC-001-TC-001` IDs, a header table for each use case and the sample's seven columns | Unit testing section below, test method display names |
| Milestone 2 | Test case traceability (marked down, no comment) | Added a matrix from use case to unit and system tests, and a table with the business rule and JUnit method for every test case ID | Unit testing section below, traceability tables |
| Milestone 2 | Stubbing, steps and expected results: "I could not see this anywhere in the report" | Each row lists what the mocks return, numbered steps and expected results | Unit testing section below |
| Milestone 2 | Test cases needed clearer identification and traceability | Added UC and test case IDs using `@DisplayName` to connect unit tests to their corresponding use cases | `LaunchServiceImplTest`, `LaunchStatusServiceImplTest`, `ManifestServiceImplTest`, `CapacityCalculatorTest` |
| Milestone 2 | Tests needed clearer coverage of success and failure cases | Added tests for unauthenticated users, non-manager access, invalid launch delays, missing records, and other failure conditions | `LaunchServiceImplTest`, `LaunchStatusServiceImplTest`, `ManifestServiceImplTest` |
| Milestone 2 | Test assertions needed to verify actual service behavior | Added assertions for booking status changes, refunds, capacity calculations, launch delays, and manifest results | `ManifestServiceImplTest`, `LaunchStatusServiceImplTest`, `CapacityCalculatorTest` |

## Unit testing

JUnit 5 and Mockito tests for `PricingServiceImpl`, `CancellationServiceImpl`, `BookingServiceImpl` and `QuizServiceImpl`; no Spring context or real database. 85 tests, 0 failures. Common test data: today = 2026-11-12 (Thursday), Friday = 2026-11-13, Monday = 2026-11-16.

### Omar Adil — Unit Testing

JUnit 5 and Mockito tests were written for `LaunchServiceImpl`, `LaunchStatusServiceImpl`, `ManifestServiceImpl`, and `CapacityCalculator`. These tests use mocked repositories and dependencies without starting a Spring context or connecting to a real database.

| Test Class | Use Cases | Test Methods |
|---|---|---:|
| `LaunchServiceImplTest` | UC-004 | 4 |
| `LaunchStatusServiceImplTest` | UC-013, UC-014 | 7 |
| `ManifestServiceImplTest` | UC-011, UC-012 | 13 |
| `CapacityCalculatorTest` | UC-004, BR-12 | 3 |
| **Total** | | **27** |

The tests cover successful operations, invalid inputs, missing records, authorization checks, capacity calculations, booking status changes, refunds, launch delays, and scrubbed launches.
### Use Case: UC-001 - Register Customer Account

| Field | Details |
|---|---|
| Use Case ID | UC-001 |
| Use Case Name | Register Customer Account |
| Use Case Description | A visitor creates a customer account by providing registration information. The system validates the information and creates the account if it is valid. |

The test cases below are derived from `RegisterSystemTest` and use Playwright for Java to test registration through a real browser.

| ID | Test Case Name | Description | Test Steps | Expected Results | Test Data |
|---|---|---|---|---|---|
| UC-001-ST-001 | Valid registration | A visitor registers with valid information | 1. Register using valid information. | Account is created and the visitor is redirected to `/login`. | Unique customer name, unique email, password `Passw0rd1` |
| UC-001-ST-002 | Weak password rejected | A password that does not meet requirements is rejected | 1. Register using a weak password. 2. Attempt to log in with the same email and password. | A validation alert appears, registration does not redirect to login, and login does not reach the profile page. | Unique email, password `abc` |
| UC-001-ST-003 | Duplicate email rejected | An email already registered cannot be used for another account | 1. Register the first account. 2. Attempt to register a second account with the same email. 3. Log in using the first account's password. | A validation alert appears, and the original account can still log in successfully. | Same email for both accounts; passwords `Passw0rd1` and `Passw0rd2` |

### Use Case: UC-002 - Log In and Log Out

| Field | Details |
|---|---|
| Use Case ID | UC-002 |
| Use Case Name | Log In and Log Out |
| Use Case Description | A registered customer logs into their account using their email and password. The customer can also log out, ending their session and preventing access to protected pages. |

The test cases below are derived from `LoginSystemTest` and use Playwright for Java to test login and logout through a real browser. Each test creates a registered account before testing the login behavior.

| ID | Test Case Name | Description | Test Steps | Expected Results | Test Data |
|---|---|---|---|---|---|
| UC-002-ST-001 | Valid credentials | A registered customer logs in with correct credentials | 1. Register a new account. 2. Log in using its email and password. | Customer is redirected to `/profile`. | Unique email; password `Passw0rd1` |
| UC-002-ST-002 | Log out ends session | Logging out prevents access to the protected profile page | 1. Register a new account. 2. Log in. 3. Click Log out. 4. Navigate to `/profile`. | Customer cannot access the profile page after logging out. | Registered email; password `Passw0rd1` |
| UC-002-ST-003 | Wrong password rejected | An incorrect password cannot log in | 1. Register a new account. 2. Attempt to log in with the wrong password. | Customer remains on `/login` and an error alert is displayed. | Registered email; password `WrongPass1` |
| UC-002-ST-004 | Unknown email error | An unknown email produces the same error as an incorrect password | 1. Register an account. 2. Attempt login with the correct email and wrong password. 3. Record the error message. 4. Attempt login with an unknown email. | Customer remains on `/login`, and the error message matches the one shown for the wrong password. | Unknown email; password `Passw0rd1` |

### Use Case: UC-003 - Edit Profile and Change Password

| Field | Details |
|---|---|
| Use Case ID | UC-003 |
| Use Case Name | Edit Profile and Change Password |
| Use Case Description | A logged-in customer can update their name and email address and change their account password. The system validates profile information and verifies the current password before allowing a password change. |

The test cases below are derived from `ProfileSystemTest` and use Playwright for Java to test profile updates and password changes through a real browser. Each test starts with a newly registered and logged-in customer.

| ID | Test Case Name | Description | Test Steps | Expected Results | Test Data |
|---|---|---|---|---|---|
| UC-003-ST-001 | Update name and email | Customer updates their profile information | 1. Log in with a new account. 2. Enter a new name and email. 3. Click Save. | A success alert appears, and the updated name and email are displayed. | New unique name and email |
| UC-003-ST-002 | Change password | Customer changes their password | 1. Log in. 2. Enter the current and new passwords. 3. Click Change password. 4. Log out. 5. Try the old password. 6. Try the new password. | The old password is rejected, while the new password successfully opens the profile page. | Old: `Passw0rd1`; new: `Passw0rd2` |
| UC-003-ST-003 | Email already in use | Customer cannot change their email to one belonging to another account | 1. Register a second account. 2. Log in with the first account. 3. Enter the second account's email. 4. Click Save. 5. Reload the profile. | An error alert appears, and the original email remains unchanged. | Email already registered to another account |
| UC-003-ST-004 | Wrong current password | Password change is rejected when the current password is incorrect | 1. Log in. 2. Enter an incorrect current password and a new password. 3. Click Change password. 4. Log out. 5. Log in with the original password. | An error alert appears, and the original password still works. | Wrong current password: `WrongPass1` |
| UC-003-ST-005 | Weak new password | Password change is rejected when the new password is too weak | 1. Log in. 2. Enter the correct current password and a weak new password. 3. Click Change password. 4. Log out. 5. Log in with the original password. | An error alert appears, and the original password still works. | New password: `abc` |

### Use Case: UC-004 - Browse Launches and Capacity

| Field | Details |
|---|---|
| Use Case ID | UC-004 |
| Use Case Name | Browse Launches and Capacity |
| Use Case Description | A logged-in customer views available launches and their capacity information, including maximum mass, used capacity, and remaining capacity. |

The test cases below are derived from `LaunchBrowseSystemTest` and use Playwright for Java to test launch browsing through a real browser. Each test registers and logs in a customer before opening the launches page.

| ID | Test Case Name | Description | Test Steps | Expected Results | Test Data |
|---|---|---|---|---|---|
| UC-004-ST-001 | View seeded launches | A logged-in customer views the launches list and its capacity columns | 1. Register and log in. 2. Navigate to `/launches`. 3. Check the heading, column headers, and seeded launch rows. | Launches page is displayed with seven columns: Name, Date, Status, Delay (days), Max mass (kg), Used (kg), and Remaining (kg). Falcon and Electron launches are visible. | Seeded Falcon and Electron launches |
| UC-004-ST-002 | View launch capacity values | Each launch row displays all seven expected values | 1. Register and log in. 2. Navigate to `/launches`. 3. Find the Falcon launch row. 4. Check its cells and maximum mass. | Falcon row contains seven cells, and its maximum mass is 500 kg. | Falcon launch; maximum mass 500 kg |

**Unit test cases for UC-004.** Written against `LaunchServiceImpl` (mocks `LaunchRepository`, `CapacityCalculator` and `RoleGuard`: TC-001 to TC-004) and `CapacityCalculator` (mocks `BookingRepository` and `LaunchRepository`: TC-005 to TC-007). JUnit 5 and Mockito, no Spring context.

| ID | Test Case Name | Description | Preconditions (stubbing) | Test Steps | Expected Results | Test Data |
|---|---|---|---|---|---|---|
| UC-004-TC-001 | Find all launches | findAll returns the repository's launches | findAll returns a list with one Launch | 1. Call findAll<br>2. Verify the repository call | The same list is returned; findAll called once | One empty Launch |
| UC-004-TC-002 | Save launch | save returns the saved launch | save(launch) returns the launch | 1. Call save<br>2. Verify the repository call | The same Launch instance is returned; save called with it | One empty Launch |
| UC-004-TC-003 | Logged-in user gets capacity summaries (BR-12, BR-21) | A logged-in user receives the summaries | summarizeAll returns one LaunchSummary; roleGuard accepts the user | 1. Call browseLaunches<br>2. Verify requireLoggedIn and summarizeAll | List of 1 holding that summary; requireLoggedIn(1) and summarizeAll called | userId 1; LaunchSummary(launch, 100.0, 400.0) |
| UC-004-TC-004 | Not logged in (A1, BR-21) | An unauthenticated user is rejected | requireLoggedIn(null) throws IllegalStateException "User must be logged in" | 1. Call browseLaunches<br>2. Verify summarizeAll is never called | IllegalStateException; capacityCalculator has no interactions | userId null |
| UC-004-TC-005 | Mass used ignores cancelled (BR-12) | Cancelled bookings do not count toward used mass | findByLaunchId(10) returns ACTIVE 300 kg, CANCELLED 500 kg, CONFIRMED 250 kg | 1. Call activeBookings<br>2. Call massUsedKg<br>3. Verify findByLaunchId called twice | 2 active bookings; mass used 550.0 | Launch id 10 |
| UC-004-TC-006 | Remaining capacity (BR-12) | Remaining is max minus used and never below zero | Launch max 1000; findByLaunchId(10) returns one ACTIVE 400 kg booking | 1. Call remainingKg<br>2. Change the booking to 1200 kg<br>3. Call remainingKg again | 600.0, then 0.0 | Max 1000; booking 400, then 1200 |
| UC-004-TC-007 | Summarize all launches (BR-12) | Each summary holds used and remaining mass | findAll returns the launch (max 1000); findByLaunchId(10) returns one ACTIVE 200 kg booking | 1. Call summarizeAll | 1 summary for that launch; used 200.0; remaining 800.0 | Max 1000; booking 200 |

### Use Case: UC-005 - Request Booking Quote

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

### Use Case: UC-006 - Create Payload Booking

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
| UC-006-TC-009 | Over capacity | Active mass + new mass > max (BR-12); cancelled bookings ignored | Max 500; existing 300 PAID, 150 PENDING, 400 CANCELLED | 1. Call createBooking<br>2. Verify save never called | IllegalStateException "Booking declined: only 50.0 kg of capacity left on Falcon Test" | new mass 100 |
| UC-006-TC-010 | Exactly fills capacity | Boundary: total equals max is allowed | Max 500; existing 400 PAID | 1. Call createBooking | Booking saved, status PENDING | new mass 100 |

### Use Case: UC-007 - Pay Booking Balance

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
| UC-007-TC-003 | Pay after due date | Booking cancelled, deposit kept (BR-09) | Booking PENDING, due yesterday | 1. Call payBalance<br>2. Verify save | BalanceDeadlineMissedException "Balance was due 2026-11-11. The booking was cancelled and the deposit is kept."; status CANCELLED; refund 0; saved | – |
| UC-007-TC-004 | Compliance pending | Cannot pay before review is approved | Booking PENDING, compliance PENDING | 1. Call payBalance<br>2. Verify save never called | IllegalStateException "Compliance review must be approved before the balance can be paid" | – |
| UC-007-TC-005 | Not pending | Only PENDING bookings have a balance | Booking status PAID | 1. Call payBalance | IllegalStateException "Only pending bookings have a balance to pay" | – |
| UC-007-TC-006 | Unknown booking | Booking id not found | findById returns empty | 1. Call payBalance | IllegalArgumentException "Booking not found" | – |

### Use Case: UC-008 - Cancel Booking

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

### Use Case: UC-009 - Rebook After Launch Delay

| Field | Details |
|---|---|
| Use Case ID | UC-009 |
| Use Case Name | Rebook After Launch Delay |
| Use Case Description | A customer moves a booking to another launch at no charge when the original launch is delayed more than 14 days. |

The test cases below are derived from the use case and written against `BookingServiceImpl.rebook`, with the same five mocks as UC-006. Booking total 500,000, paid 100,000, mass 100 kg.

| ID | Test Case Name | Description | Preconditions (stubbing) | Test Steps | Expected Results | Test Data |
|---|---|---|---|---|---|---|
| UC-009-TC-001 | Free rebook | Delay > 14 days allows moving to a new launch (BR-14) | Old launch delay 15; new launch open with room | 1. Call rebook | Booking now points at the new launch; saved | – |
| UC-009-TC-002 | Delay exactly 14 | Boundary: not eligible | Old launch delay 14 | 1. Call rebook<br>2. Verify save never called | IllegalStateException "Free rebooking is only allowed when the launch is delayed more than 14 days" | – |
| UC-009-TC-003 | Unknown new launch | New launch id not found | Old delay 20; findById empty | 1. Call rebook | IllegalArgumentException "Launch not found" | – |
| UC-009-TC-004 | Scrubbed new launch | Replacement must not be scrubbed (BR-13) | Old delay 20; new launch SCRUBBED | 1. Call rebook | IllegalStateException "This launch has been scrubbed" | – |
| UC-009-TC-005 | Past new launch | Replacement date must be in the future | Old delay 20; new launch date = today | 1. Call rebook | IllegalStateException "This launch is no longer taking bookings" | – |
| UC-009-TC-006 | New launch full | Replacement needs capacity (BR-12) | Old delay 20; new launch max 150 with 100 kg booked | 1. Call rebook<br>2. Verify save never called | IllegalStateException "Booking declined: only 50.0 kg of capacity left on Falcon Test" | booking mass 100 |

### Use Case: UC-010 - Take Apollo Timeline Quiz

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
| UC-010-TC-008 | Discount already spent | Once per account (BR-05) | User found; existsByUserIdAndDiscountUsedTrue true | 1. Call submitAnswers<br>2. Verify save never called | RuleViolationException "You already used your quiz discount. It can be used once per account." | – |
| UC-010-TC-009 | Null answer list | Answers required | User found; discount not spent | 1. Call submitAnswers | RuleViolationException "Please give a position for every event." | null |
| UC-010-TC-010 | Wrong number of answers | Every event needs a position | User found; discount not spent | 1. Call submitAnswers | RuleViolationException "Please give a position for every event." | [1,2,3,4] |
| UC-010-TC-011 | hasUnusedDiscount, null user | No discount; repository untouched | None | 1. Call hasUnusedDiscount | false | null |
| UC-010-TC-012 | hasUnusedDiscount, found | Unused perfect result exists | findFirst... returns a result | 1. Call hasUnusedDiscount | true | userId 7 |
| UC-010-TC-013 | hasUnusedDiscount, none | No unused perfect result | findFirst... returns empty | 1. Call hasUnusedDiscount | false | userId 7 |
| UC-010-TC-014 | markDiscountUsed, null user | Does nothing | None | 1. Call markDiscountUsed | Repository untouched | null |
| UC-010-TC-015 | markDiscountUsed, found | Flags result and saves it | findFirst... returns a result | 1. Call markDiscountUsed<br>2. Verify save | discountUsed true; save(result) called | userId 7 |
| UC-010-TC-016 | markDiscountUsed, none | Nothing to mark | findFirst... returns empty | 1. Call markDiscountUsed<br>2. Verify save never called | Nothing saved | userId 7 |

### Use Case: UC-011 - Review Manifest Booking

| Field | Details |
|---|---|
| Use Case ID | UC-011 |
| Use Case Name | Review Manifest Booking |
| Use Case Description | A manager reviews bookings awaiting compliance review and can confirm or deny them. |

The test cases below are derived from `ManagerSystemTest.ReviewBooking` and use Playwright for Java to test manager booking decisions through a real browser.

| ID | Test Case Name | Description | Test Steps | Expected Results | Test Data |
|---|---|---|---|---|---|
| UC-011-ST-001 | Confirm booking | A manager confirms a booking awaiting review | 1. Create a booking. 2. Log in as manager. 3. Find the booking. 4. Click Confirm. | A success alert appears, and the booking is removed from the awaiting-review list. | Unique customer; Falcon launch |
| UC-011-ST-002 | Deny booking | A manager denies a booking awaiting review | 1. Create a booking. 2. Log in as manager. 3. Find the booking. 4. Click Deny. | A success alert appears, and the booking is removed from the awaiting-review list. | Unique customer; Falcon launch |

**Unit test cases for UC-011.** Written against `ManifestServiceImpl`. Mocks: `BookingRepository`, `LaunchRepository`, `CapacityCalculator`, `RoleGuard`. Default setup: launch id 10, max mass 1000, SCHEDULED; booking id 100 on that launch, manifest status awaiting review, status ACTIVE, amount paid 2000. A rule violation is `RuleViolationException`, and these tests check that it is thrown with a non-null message.

| ID | Test Case Name | Description | Preconditions (stubbing) | Test Steps | Expected Results | Test Data |
|---|---|---|---|---|---|---|
| UC-011-TC-001 | Pending bookings | Cancelled bookings are left out of the review list (BR-22) | findByManifestStatus(awaiting) returns the booking and a CANCELLED booking | 1. Call findPendingBookings | 1 booking, the active one | Manager id 1 |
| UC-011-TC-002 | Confirm booking | A booking within capacity is confirmed (BR-12, BR-13, BR-22) | findById(100) returns the booking; massUsedKg(10) returns 800.0 | 1. Call confirmBooking<br>2. Verify save | Manifest status CONFIRMED; booking saved | Used 800 of 1000 kg |
| UC-011-TC-003 | Confirm, booking not found (A2) | A missing booking is refused | findById(999) returns empty | 1. Call confirmBooking | RuleViolationException with a message | Booking id 999 |
| UC-011-TC-004 | Confirm, already reviewed (A2) | A second decision is refused (BR-22) | Booking manifest status is CONFIRMED | 1. Call confirmBooking | RuleViolationException with a message | – |
| UC-011-TC-005 | Confirm, launch scrubbed (A3) | A scrubbed launch cannot confirm (BR-13) | Launch status SCRUBBED | 1. Call confirmBooking | RuleViolationException with a message | – |
| UC-011-TC-006 | Confirm, over capacity (A3) | Confirmation cannot exceed capacity (BR-12) | massUsedKg(10) returns 1050.0 | 1. Call confirmBooking | RuleViolationException with a message | Used 1050 of 1000 kg |
| UC-011-TC-007 | Deny booking | Denial cancels and refunds amount paid (BR-22) | findById(100) returns the booking | 1. Call denyBooking<br>2. Verify save | Manifest status DENIED; status CANCELLED; refund 2000.0; saved | Paid 2000.0 |
| UC-011-TC-008 | Non-manager (A1) | A non-manager cannot confirm (BR-21) | requireManager(2) throws RuleViolationException "Manager required" | 1. Call confirmBooking as user 2 | RuleViolationException | userId 2 |

### Use Case: UC-012 - Inspect Manifest and Bump Booking

| Field | Details |
|---|---|
| Use Case ID | UC-012 |
| Use Case Name | Inspect Manifest and Bump Booking |
| Use Case Description | A manager views the manifest for a launch and can bump the lowest-priority booking when necessary. |

The test cases below are derived from `ManagerSystemTest.InspectAndBump` and use Playwright for Java to test manifest operations through a real browser.

| ID | Test Case Name | Description | Test Steps | Expected Results | Test Data |
|---|---|---|---|---|---|
| UC-012-ST-001 | View manifest | A manager views the active bookings for a launch | 1. Create a booking. 2. Log in as manager. 3. Open the Electron manifest. | The manifest heading is displayed, and the customer's booking appears. | Unique customer; Electron launch |
| UC-012-ST-002 | Bump booking | A manager bumps the most recent booking from the manifest | 1. Create a booking. 2. Log in as manager. 3. Open the Falcon manifest. 4. Click Bump lowest-priority booking. | A success alert appears, and the customer's booking is removed from the manifest. | Unique customer; Falcon launch |

**Unit test cases for UC-012.** Written against `ManifestServiceImpl`, with the same mocks and default setup as UC-011.

| ID | Test Case Name | Description | Preconditions (stubbing) | Test Steps | Expected Results | Test Data |
|---|---|---|---|---|---|---|
| UC-012-TC-001 | List launches for manager | A manager receives the launch summaries (BR-21) | summarizeAll returns one LaunchSummary | 1. Call listLaunches<br>2. Verify requireManager | List of 1; requireManager(1) called | LaunchSummary(launch, 200.0, 800.0) |
| UC-012-TC-002 | Get manifest | The manifest shows the launch, mass used, remaining mass and active bookings (BR-12) | findById(10) returns the launch; massUsedKg 400.0; remainingKg 600.0; activeBookings returns one booking | 1. Call getManifest | View holds that launch, used 400.0, remaining 600.0 and 1 active booking | Launch id 10 |
| UC-012-TC-003 | Manifest, launch not found | A missing launch is refused | findById(99) returns empty | 1. Call getManifest | RuleViolationException with a message | Launch id 99 |
| UC-012-TC-004 | Bump latest booking | The most recent booking is bumped and paid 10% compensation (BR-23) | Launch found; activeBookings returns booking 1 (2026-01-01, paid 1000) and booking 2 (2026-05-01, paid 1000) | 1. Call bumpLowestPriority<br>2. Verify save | Booking 2 returned; manifest status BUMPED; status CANCELLED; refund 1100.0; saved | Two bookings paid 1000.0 each |
| UC-012-TC-005 | Bump with nothing to bump (A2) | No active booking means nothing to bump (BR-23) | Launch found; activeBookings returns an empty list | 1. Call bumpLowestPriority | RuleViolationException with a message | Launch id 10 |

### Use Case: UC-013 - Delay Launch

| Field | Details |
|---|---|
| Use Case ID | UC-013 |
| Use Case Name | Delay Launch |
| Use Case Description | A manager adds a delay to a launch. The system validates the delay and updates the launch status. |

The test cases below are derived from `ManagerSystemTest.DelayLaunch` and use Playwright for Java to test launch delays through a real browser.

| ID | Test Case Name | Description | Test Steps | Expected Results | Test Data |
|---|---|---|---|---|---|
| UC-013-ST-001 | Apply valid delay | A manager adds a valid delay to a launch | 1. Log in as manager. 2. Open the Electron manifest. 3. Enter 5 days. 4. Click Delay launch. | A success alert appears, and the launch is marked DELAYED. | Electron launch; 5 days |
| UC-013-ST-002 | Reject excessive delay | A delay above the maximum allowed value is rejected | 1. Log in as manager. 2. Open the Falcon manifest. 3. Remove the browser's maximum input restriction. 4. Enter 366 days. 5. Submit the delay. | The system displays the error "A delay must be between 1 and 365 days." | Falcon launch; 366 days |

**Unit test cases for UC-013.** Written against `LaunchStatusServiceImpl.delayLaunch`. Mocks: `LaunchRepository`, `BookingRepository`, `CapacityCalculator`, `RoleGuard`. Default setup: launch id 10, SCHEDULED, delay 5 days.

| ID | Test Case Name | Description | Preconditions (stubbing) | Test Steps | Expected Results | Test Data |
|---|---|---|---|---|---|---|
| UC-013-TC-001 | Delay launch | A valid delay is added to the existing delay (BR-24) | findById(10) returns the launch; save returns it | 1. Call delayLaunch<br>2. Verify requireManager and save | Delay days 19 (5 + 14); status DELAYED; requireManager(1) called; launch saved | Manager 1; launch 10; 14 days |
| UC-013-TC-002 | Delay, launch not found | A missing launch is refused | findById(99) returns empty | 1. Call delayLaunch | RuleViolationException with a message | Launch 99; 10 days |
| UC-013-TC-003 | Delay, already scrubbed (A3) | A scrubbed launch cannot be delayed (BR-24) | Launch status SCRUBBED | 1. Call delayLaunch | RuleViolationException with a message | 10 days |
| UC-013-TC-004 | Delay out of bounds (A2) | A delay outside 1 to 365 days is refused (BR-24) | Launch found | 1. Call delayLaunch with 0<br>2. Call delayLaunch with 366 | RuleViolationException with a message both times | 0 and 366 days |
| UC-013-TC-005 | Non-manager (A1) | A non-manager cannot delay (BR-21) | requireManager(2) throws RuleViolationException "Manager required" | 1. Call delayLaunch as user 2 | RuleViolationException | userId 2; 5 days |

### Use Case: UC-014 - Scrub Launch

| Field | Details |
|---|---|
| Use Case ID | UC-014 |
| Use Case Name | Scrub Launch |
| Use Case Description | A manager scrubs a delayed launch after confirming the action. |

The test case below is derived from `ManagerSystemTest.ScrubLaunch` and uses Playwright for Java to test launch scrubbing through a real browser.

| ID | Test Case Name | Description | Test Steps | Expected Results | Test Data |
|---|---|---|---|---|---|
| UC-014-ST-001 | Confirm launch scrubbing | A manager confirms the scrub-launch dialog | 1. Log in as manager. 2. Open the delayed launch manifest. 3. Accept the confirmation dialog. 4. Click Scrub launch. | A success alert appears, and the launch status changes to SCRUBBED. | Delayed launch |

**Unit test cases for UC-014.** Written against `LaunchStatusServiceImpl.scrubLaunch`, with the same mocks and default setup as UC-013.

| ID | Test Case Name | Description | Preconditions (stubbing) | Test Steps | Expected Results | Test Data |
|---|---|---|---|---|---|---|
| UC-014-TC-001 | Scrub launch | Scrubbing cancels every active booking and refunds amount paid (BR-24) | findById(10) returns the launch; activeBookings returns bookings paid 500.0 and 1200.0; save returns the launch | 1. Call scrubLaunch<br>2. Verify the saves | Launch SCRUBBED; both bookings CANCELLED with refunds 500.0 and 1200.0; both bookings and the launch saved | Two bookings |
| UC-014-TC-002 | Scrub, already scrubbed (A2) | A scrubbed launch cannot be scrubbed again (BR-24) | Launch status SCRUBBED | 1. Call scrubLaunch | RuleViolationException with a message | Launch 10 |

### Use Case: UC-016 - View and Filter Bookings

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

### Coverage and complexity (JaCoCo 0.8.10, `./mvnw test`)

| Class | Tests | Branches covered | Lines missed | Highest method Cxty |
|---|---|---|---|---|
| PricingServiceImpl | 21 | 18/18 | 0 | 5 (applyDiscounts) |
| CancellationServiceImpl | 17 | 10/10 | 0 | 5 (getCancellationFeeRate) |
| BookingServiceImpl | 31 (20 + 11) | 32/32 | 0 | 4 (createBooking, checkCapacity, payBalance, cancelBooking) |
| QuizServiceImpl | 16 | 22/22 | 0 | 4 (countCorrect) |

### Coverage and Complexity — Omar Adil

| Class | Tests | Branches covered | Lines missed | Highest method Cxty |
|---|---:|---:|---:|---:|
| LaunchServiceImpl | 4 | N/A | 0 | 1 |
| LaunchStatusServiceImpl | 7 | 8/8 | 0 | 3 |
| ManifestServiceImpl | 13 | 8/8 | 0 | 2 |
| CapacityCalculator | 3 | 4/4 | 0 | 2 |

All four classes achieved 100% line coverage. LaunchStatusServiceImpl, ManifestServiceImpl, and CapacityCalculator also achieved 100% branch coverage. LaunchServiceImpl had no branches to measure. None of the four classes had missed lines.

### Traceability matrix (use case → unit tests → system tests)

| Use case | Business rules | Unit tests (Mockito) | System tests (Playwright) |
|---|---|---|---|
| UC-001 Register Customer Account | BR-17, BR-18 | `AuthServiceImplTest`, `CredentialValidatorTest`, `PasswordHasherTest` (listed by class; shared with UC-002 and UC-003) | 3 tests: UC-001-ST-001 … ST-003 |
| UC-002 Log In and Log Out | BR-19 | `AuthServiceImplTest`, `PasswordHasherTest` (listed by class; shared with UC-001) | 4 tests: UC-002-ST-001 … ST-004 |
| UC-003 Edit Profile and Change Password | BR-17, BR-18, BR-20 | `ProfileServiceImplTest`, `CredentialValidatorTest`, `PasswordHasherTest` (listed by class; shared with UC-001) | 5 tests: UC-003-ST-001 … ST-005 |
| UC-004 Browse Launches and Capacity | BR-12, BR-21 | 7 tests: UC-004-TC-001 … TC-007 (`LaunchServiceImplTest` 4, `CapacityCalculatorTest` 3) | 2 tests: UC-004-ST-001 … ST-002 |
| UC-005 Request Booking Quote | BR-01 to BR-07 | 23 tests: UC-005-TC-001 … TC-023 | 8 tests: UC-005-ST-001 … ST-008 |
| UC-006 Create Payload Booking | BR-08, BR-12, BR-13, BR-15 | 10 tests: UC-006-TC-001 … TC-010 | 8 tests: UC-006-ST-001 … ST-008 |
| UC-007 Pay Booking Balance | BR-08, BR-09, BR-15 | 6 tests: UC-007-TC-001 … TC-006 | 5 tests: UC-007-ST-001 … ST-005 |
| UC-008 Cancel Booking | BR-10, BR-11, BR-14 | 15 tests: UC-008-TC-001 … TC-015 | 6 tests: UC-008-ST-001 … ST-006 |
| UC-009 Rebook After Launch Delay | BR-12, BR-13, BR-14 | 6 tests: UC-009-TC-001 … TC-006 | 4 tests: UC-009-ST-001 … ST-004 |
| UC-010 Take Apollo Timeline Quiz | BR-05 | 16 tests: UC-010-TC-001 … TC-016 | 7 tests: UC-010-ST-001 … ST-007 |
| UC-011 Review Manifest Booking | BR-12, BR-13, BR-21, BR-22 | 8 tests: UC-011-TC-001 … TC-008 (`ManifestServiceImplTest`) | 2 tests: UC-011-ST-001 … ST-002 |
| UC-012 Inspect Manifest and Bump Booking | BR-12, BR-21, BR-23 | 5 tests: UC-012-TC-001 … TC-005 (`ManifestServiceImplTest`) | 2 tests: UC-012-ST-001 … ST-002 |
| UC-013 Delay Launch | BR-21, BR-24 | 5 tests: UC-013-TC-001 … TC-005 (`LaunchStatusServiceImplTest`) | 2 tests: UC-013-ST-001 … ST-002 |
| UC-014 Scrub Launch | BR-21, BR-24 | 2 tests: UC-014-TC-001 … TC-002 (`LaunchStatusServiceImplTest`) | 1 test: UC-014-ST-001 |
| UC-016 View and Filter Bookings | – | 2 tests: UC-016-TC-001 … TC-002 | 3 tests: UC-016-ST-001 … ST-003 |

Unit tests for UC-016 (list/filter) are `BookingServiceImplTest` UC-016-TC-001/002 and appear above under UC-016.

#### Unit test traceability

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
| UC-004-TC-001 | – | `LaunchServiceImplTest.findAllReturnsLaunches` |
| UC-004-TC-002 | – | `LaunchServiceImplTest.savePersistsLaunch` |
| UC-004-TC-003 | BR-12, BR-21 | `LaunchServiceImplTest.browseLaunchesReturnsSummariesForAuthenticatedUser` |
| UC-004-TC-004 | BR-21 | `LaunchServiceImplTest.browseLaunchesRejectsUnauthenticatedUser` |
| UC-004-TC-005 | BR-12 | `CapacityCalculatorTest.testActiveBookingsAndMassUsedIgnoresCancelled` |
| UC-004-TC-006 | BR-12 | `CapacityCalculatorTest.testRemainingKgWithinAndOverCapacity` |
| UC-004-TC-007 | BR-12 | `CapacityCalculatorTest.testSummarizeAll` |
| UC-011-TC-001 | BR-22 | `ManifestServiceImplTest.testFindPendingBookingsFiltersCancelled` |
| UC-011-TC-002 | BR-12, BR-13, BR-22 | `ManifestServiceImplTest.testConfirmBookingSuccess` |
| UC-011-TC-003 | BR-22 | `ManifestServiceImplTest.testConfirmBookingNotFound` |
| UC-011-TC-004 | BR-22 | `ManifestServiceImplTest.testConfirmBookingAlreadyReviewed` |
| UC-011-TC-005 | BR-13, BR-22 | `ManifestServiceImplTest.testConfirmBookingLaunchScrubbed` |
| UC-011-TC-006 | BR-12, BR-22 | `ManifestServiceImplTest.testConfirmBookingOverCapacity` |
| UC-011-TC-007 | BR-22 | `ManifestServiceImplTest.testDenyBookingSuccess` |
| UC-011-TC-008 | BR-21 | `ManifestServiceImplTest.testConfirmBookingNonManagerRejected` |
| UC-012-TC-001 | BR-21 | `ManifestServiceImplTest.testListLaunches` |
| UC-012-TC-002 | BR-12 | `ManifestServiceImplTest.testGetManifestSuccess` |
| UC-012-TC-003 | – | `ManifestServiceImplTest.testGetManifestLaunchNotFound` |
| UC-012-TC-004 | BR-23 | `ManifestServiceImplTest.testBumpLowestPrioritySelectsLatestAndPaysCompensation` |
| UC-012-TC-005 | BR-23 | `ManifestServiceImplTest.testBumpLowestPriorityNoActiveBookingsThrowsException` |
| UC-013-TC-001 | BR-24 | `LaunchStatusServiceImplTest.testDelayLaunchSuccess` |
| UC-013-TC-002 | – | `LaunchStatusServiceImplTest.testDelayLaunchNotFound` |
| UC-013-TC-003 | BR-24 | `LaunchStatusServiceImplTest.testDelayLaunchAlreadyScrubbed` |
| UC-013-TC-004 | BR-24 | `LaunchStatusServiceImplTest.testDelayLaunchInvalidDaysOutOfBounds` |
| UC-013-TC-005 | BR-21 | `LaunchStatusServiceImplTest.testDelayLaunchNonManagerRejected` |
| UC-014-TC-001 | BR-24 | `LaunchStatusServiceImplTest.testScrubLaunchSuccessRefundsActiveBookings` |
| UC-014-TC-002 | BR-24 | `LaunchStatusServiceImplTest.testScrubLaunchAlreadyScrubbed` |

## Mutation testing: pricing, cancellation, booking and quiz services

PIT 1.15.8 with the team's setup in `pom.xml`, run on 3 December 2026 on `main`. Killed: `PricingServiceImpl` 30 of 30, `CancellationServiceImpl` 21 of 21, `BookingServiceImpl` 65 of 65, `QuizServiceImpl` 27 of 27.

- Without the team's `MutationKillingTest`, 7 mutants survive in these classes. That file kills all 7 (`BookingServiceImpl` lines 73, 75, 76, 78, 79 and 108, `QuizServiceImpl` line 105).
- An earlier run also had one equivalent mutant: `CancellationServiceImpl` line 38 changed `refund < 0` to `refund <= 0`. They differ only when the refund is exactly 0, and then the line set it to 0, which it already was. Rewriting the check as `Math.max(0, amountPaid - amountKept)` removed that mutant.

### Mutation Testing — Account and Launch Services (Omar Adil)

PIT 1.15.8 was used to test the account and launch-related services. The following three services achieved 100% mutation coverage:

| Service | Mutants killed | Mutation result |
|---|---:|---:|
| AuthServiceImpl | 23 of 23 | 100% |
| ManifestServiceImpl | 25 of 25 | 100% |
| LaunchStatusServiceImpl | 19 of 19 | 100% |

Run on 3 December 2026 on `main` after merging my branch. All mutants in these three services were killed by the existing tests, so no new mutation-killing tests were needed for them. The mutation score for the whole `services` package, the surviving mutants and how each was killed or explained are in the Mutation testing section above and in Appendix A (Milestone 3).

## System testing

**What I tested.** The customer flows: request a quote (UC-005), create a booking (UC-006), pay the balance (UC-007), cancel (UC-008), rebook after a delay (UC-009), the timeline quiz (UC-010), and viewing and filtering bookings (UC-016).

**How.** Playwright for Java drives a real Chromium browser against the whole application. `@SpringBootTest` starts the app on a random port with the in-memory H2 database and the normal startup data. There is one test class per use case, nested classes per flow, a `@DisplayName` with the test ID on every test, and `@Tag("system")` on the classes so they can be run (`./mvnw test -Dgroups=system`) or skipped (`-DexcludedGroups=system`).

**Locators.** I find elements by ARIA role and accessible name first, then by label or text. The booking form and the quiz did not give their fields accessible names, so I added `<label>` elements to `bookings.html` and an `aria-label` to the quiz selects instead of falling back to CSS selectors.

**Waiting and isolation.** There is no `Thread.sleep`; Playwright's assertions wait until the condition is true. Each test gets a fresh browser context, so no cookies are shared. Each test class starts with a freshly started application. Tests inside a class share its database, so each test that books something uses its own unique customer name (and its own account for the quiz) and only looks at its own row. Payloads are small so launch capacity never fails a test by accident. The full set passed twice in a row, once with class and method order shuffled.

**Result.** 41 system tests, 41 passing.

**Thread coverage.** 41 of 41 threads (100%) have a passing Playwright test, covering all 24 flows of these use cases.

**Business rule coverage.** 9 of the 10 Milestone 0.2 rules (90%) have a passing system test; the missing one is the Friday discount. In this specification's numbering the Milestone 0.2 rules are: BR1 = BR-01, BR2 = BR-08 and BR-09, BR3 = BR-10 and BR-11, BR4 = BR-02, BR5 = BR-03, BR6 = BR-14, BR7 = BR-04, BR8 = BR-12, BR9 = BR-05, BR10 = BR-06. Of the specification's 15 booking rules, 14 are covered (all except BR-06).

**What these tests do not cover.**
- BR-06 (Friday discount) depends on the day the test runs, because the server uses today's date. The tests adjust the expected price on Fridays, but no test can force that day. It is covered by unit tests.
- BR-10: the startup data only allows the 10% and 30% fee tiers to be reached in a browser. The 60% and 90% tiers are covered by unit tests.

## System testing — account and launch management (Omar Adil)

**What I tested.** I tested account registration (UC-01), login and logout (UC-02), profile management (UC-03), launch browsing (UC-04), and manager operations (UC-11 to UC-14).

| Test class | Use cases covered |
|---|---|
| `RegisterSystemTest` | UC-01 — Register account |
| `LoginSystemTest` | UC-02 — Login and logout |
| `ProfileSystemTest` | UC-03 — Update profile and password |
| `LaunchBrowseSystemTest` | UC-04 — Browse launches |
| `ManagerSystemTest` | UC-11 to UC-14 — Confirm/deny bookings, manifest operations, delays, and scrubbing |

**Result.** 21 system tests in five classes, 21 passing in the latest run.

**How.** Playwright for Java drives a real Chromium browser against the whole application, using the same `SystemTestBase` as the other system tests: `@SpringBootTest` on a random port, the in-memory H2 database and the normal startup data, with `@Tag("system")` so the tests can be run (`./mvnw test -Dgroups=system`) or skipped (`-DexcludedGroups=system`). Each use case has its own class (the manager use cases UC-011 to UC-014 share `ManagerSystemTest`, with one nested class per use case). Each test's display name starts with its number inside the use case, so UC-013-ST-002 is `T2` of the "UC-13 Delay Launch" group.

**Locators.** I find elements by ARIA role and accessible name first (alert, heading, column header, row, cell, button, link), then by label or text. Two things in the pages blocked this, and I fixed them: the success and error messages were plain paragraphs with no role, and the launches table headers were not column headers (see Bugs found and fixed). The status words (DELAYED, SCRUBBED) and the server's rule-violation message are found by text, because those pages give no role to target.

**Assertions.** A test checks the outcome and not only the message: after Confirm, Deny or Bump the booking has left the list, after a password change only the new password logs in, after a refused change the old value still works, and the unknown-email error text equals the wrong-password error text (BR-19, so the login does not reveal which part was wrong).

**Waiting and isolation.** There is no `Thread.sleep`; Playwright's assertions wait until the condition is true. Each test registers its own account with a unique email, and tests that need a booking create their own under a unique customer name. The database is shared between classes in one run, and two manager tests change seeded launches (the delay test delays Electron Mission 7 by 5 days and the scrub test scrubs the seeded delayed launch). A different test order could therefore affect other tests that book on those launches. The UC-013-ST-002 test removes the field's `max="365"` in the browser first, because the browser would otherwise block 366 before the server sees it; the test then proves that the server enforces the rule.

**Thread coverage.** 21 of 21 threads (100%) have a passing Playwright test. The specification lists 26 flows (main and alternative) for these eight use cases, and 15 of them have a thread (58%):

| Use case | Flows in the specification | Flows with a passing system test | Not covered |
|---|---:|---:|---|
| UC-001 | 3 | 3 | none (A1 covers only a weak password, not a bad name or email) |
| UC-002 | 3 | 2 | A2 locked account |
| UC-003 | 4 | 4 | none (A1 covers only an email owned by another account) |
| UC-004 | 2 | 1 | A1 not logged in |
| UC-011 | 4 | 1 | A1 non-manager, A2 booking no longer awaiting review, A3 scrubbed or over capacity |
| UC-012 | 3 | 1 | A1 non-manager, A2 nothing to bump |
| UC-013 | 4 | 2 | A1 non-manager, A3 launch already scrubbed |
| UC-014 | 3 | 1 | A1 non-manager, A2 already scrubbed |
| **Total** | **26** | **15** | |

**Business rule coverage.** My use cases refer to 10 rules (BR-12, BR-13, BR-17 to BR-24). 7 of them (70%) have a passing system test: BR-12, BR-17, BR-18, BR-20, BR-22, BR-23 and BR-24. BR-13 is covered by the booking system tests (UC-006-ST-005 and UC-006-ST-006). BR-19 and BR-21 are covered only in part.

**What these tests do not cover.**
- BR-19: the lockout after five failed attempts and the locked-account error (UC-002 A2).
- BR-21: no system test logs out and opens `/launches`, or logs in as a customer and opens a manager page. The role checks are covered by unit tests (`RoleGuardTest`).
- BR-23 with nothing to bump, BR-24 on a launch that is already scrubbed, and BR-22 for a booking that was already decided.
- BR-18: invalid names and email formats; only weak passwords are tested.

### Threads

A path is a flow of the use case in this specification. Every thread assumes the app has just started with its sample data. Prices are before the Friday discount; on a Friday the expected price is 2% lower.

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
| UC-007-ST-005 | A3 | Pending booking; the test sets its due date to yesterday in the database | Pay balance | Booking cancelled, deposit kept, refund 0.00, error shown |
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
| UC-001-ST-001 | Main | Email is not already registered | Register with a valid name, email, and password | Registration succeeds and redirects to the login page |
| UC-001-ST-002 | A1 | Registration page is open | Register using a weak password (`abc`) | Validation error is displayed; account is not created |
| UC-001-ST-003 | A2 | An account already exists with the email | Register another account using the same email | Duplicate email error is displayed; original account can still log in |
| UC-002-ST-001 | Main | Registered account exists | Log in using the correct email and password | User is redirected to the profile page |
| UC-002-ST-002 | Main | User is logged in | Select Log out, then try to open the profile page | User is no longer able to access the profile page |
| UC-002-ST-003 | A1 | Registered account exists | Log in using the correct email and an incorrect password | User stays on the login page and sees an error |
| UC-002-ST-004 | A1 | Registered account exists | Compare the error for an incorrect password with the error for an unknown email | Both login attempts display the same error message |
| UC-003-ST-001 | Main | User is logged in | Change the profile name and email to valid values | Updated name and email are displayed; success message appears |
| UC-003-ST-002 | Main | User is logged in | Change password, log out, and try both the old and new passwords | Old password fails; new password successfully logs in |
| UC-003-ST-003 | A1 | Another account already uses the requested email | Change profile email to the email used by the other account | Error is displayed; original profile email remains unchanged |
| UC-003-ST-004 | A2 | User is logged in | Enter an incorrect current password when changing the password | Error is displayed; original password still works |
| UC-003-ST-005 | A3 | User is logged in | Enter a weak new password (`abc`) | Error is displayed; original password still works |
| UC-004-ST-001 | Main | User is logged in; seeded launches exist | Open `/launches` | Launches page displays the seeded launches and seven capacity columns |
| UC-004-ST-002 | Main | User is logged in; Falcon launch is listed | Inspect the Falcon launch row | Row contains seven cells, including a maximum mass of 500 kg |
| UC-011-ST-001 | Main | A booking has been created for Falcon; manager account exists | Manager selects Confirm for the booking | Success alert appears; booking is removed from the awaiting-review list |
| UC-011-ST-002 | Main | A booking has been created for Falcon; manager account exists | Manager selects Deny for the booking | Success alert appears; booking is removed from the awaiting-review list |
| UC-012-ST-001 | Main | A booking has been created for Electron; manager account exists | Manager opens the Electron manifest | Manifest heading and the created booking are displayed |
| UC-012-ST-002 | Main | A new booking has been created for Falcon; manager account exists | Manager selects Bump lowest-priority booking | Success alert appears; the newest booking is removed from the manifest |
| UC-013-ST-001 | Main | Manager account exists; Electron launch is available | Enter a delay of 5 days | Success alert appears; launch is marked DELAYED |
| UC-013-ST-002 | A2 | Manager account exists; Falcon launch is available | Remove the browser's maximum input limit and submit a delay of 366 days | Error states that a delay must be between 1 and 365 days |
| UC-014-ST-001 | Main | Manager account exists; a delayed launch is available | Open the delayed launch, select Scrub launch, and accept the confirmation dialog | Success alert appears; launch is marked SCRUBBED |

### Traceability

| Business rule | Use case | Thread | Playwright test | Result |
|---|---|---|---|---|
| BR-01, BR-02, BR-03 | UC-005 | UC-005-ST-001 | `QuoteSystemTest.plainLeoQuote` | Pass |
| BR-02, BR-03 | UC-005 | UC-005-ST-002 | `QuoteSystemTest.sizeSurchargeAndGtoMultiplier` | Pass |
| BR-01 | UC-005 | UC-005-ST-003 | `QuoteSystemTest.massIsRoundedUp` | Pass |
| BR-06 | UC-005 | – | Not automated: the server uses today's date (unit test UC-005-TC-015) | Not run |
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
| BR-09 | UC-007 | UC-007-ST-005 | `PayBalanceSystemTest.paymentAfterDueDate` | Pass |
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
| None | UC-016 | UC-016-ST-001 | `ViewBookingsSystemTest.filterShowsOnlyThatCustomer` | Pass |
| None | UC-016 | UC-016-ST-002 | `ViewBookingsSystemTest.blankFilterShowsEverything` | Pass |
| None | UC-016 | UC-016-ST-003 | `ViewBookingsSystemTest.filterWithNoMatchShowsNothing` | Pass |
| BR-17, BR-18 | UC-001 | UC-001-ST-001 | `RegisterSystemTest.validRegistrationRedirectsToLogin` | Pass |
| BR-18 | UC-001 | UC-001-ST-002 | `RegisterSystemTest.weakPasswordIsRejected` | Pass |
| BR-17 | UC-001 | UC-001-ST-003 | `RegisterSystemTest.duplicateEmailIsRejected` | Pass |
| BR-19 | UC-002 | UC-002-ST-001 | `LoginSystemTest.validCredentialsOpenProfile` | Pass |
| BR-19 | UC-002 | UC-002-ST-002 | `LoginSystemTest.logoutEndsSession` | Pass |
| BR-19 | UC-002 | UC-002-ST-003 | `LoginSystemTest.wrongPasswordShowsError` | Pass |
| BR-19 | UC-002 | UC-002-ST-004 | `LoginSystemTest.unknownEmailShowsSameErrorAsWrongPassword` | Pass |
| BR-18, BR-20 | UC-003 | UC-003-ST-001 | `ProfileSystemTest.updateNameAndEmail` | Pass |
| BR-20 | UC-003 | UC-003-ST-002 | `ProfileSystemTest.changePasswordThenLoginWithNewOnly` | Pass |
| BR-17 | UC-003 | UC-003-ST-003 | `ProfileSystemTest.emailOfAnotherAccountIsRefused` | Pass |
| BR-20 | UC-003 | UC-003-ST-004 | `ProfileSystemTest.wrongCurrentPasswordIsRefused` | Pass |
| BR-18, BR-20 | UC-003 | UC-003-ST-005 | `ProfileSystemTest.weakNewPasswordIsRefused` | Pass |
| BR-12, BR-21 | UC-004 | UC-004-ST-001 | `LaunchBrowseSystemTest.launchTableShowsSeededLaunches` | Pass |
| BR-12 | UC-004 | UC-004-ST-002 | `LaunchBrowseSystemTest.launchRowHasAllSevenColumns` | Pass |
| BR-22 | UC-011 | UC-011-ST-001 | `ManagerSystemTest.confirmRemovesFromAwaitingReview` | Pass |
| BR-22 | UC-011 | UC-011-ST-002 | `ManagerSystemTest.denyRemovesFromAwaitingReview` | Pass |
| BR-12, BR-21 | UC-012 | UC-012-ST-001 | `ManagerSystemTest.manifestShowsActiveBooking` | Pass |
| BR-23 | UC-012 | UC-012-ST-002 | `ManagerSystemTest.bumpRemovesMostRecentBooking` | Pass |
| BR-24 | UC-013 | UC-013-ST-001 | `ManagerSystemTest.validDelayIsApplied` | Pass |
| BR-24 | UC-013 | UC-013-ST-002 | `ManagerSystemTest.delayAboveLimitIsRejected` | Pass |
| BR-24 | UC-014 | UC-014-ST-001 | `ManagerSystemTest.scrubMarksLaunchScrubbed` | Pass |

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

**Second machine (Omar, browse flow).** I ran `k6/browse-flow.js` on a MacBook Pro 13-inch (2022) with an Apple M2 chip, 8 GB RAM and macOS Sequoia 15.1, on 3 December 2026. CPU use was not recorded. Result: p50 2.85 ms, p95 5.91 ms (pass), error rate 0.00% (pass), 44.9 requests per second, all checks passed.

**What the results show.** All thresholds passed. In the money flow the 95th percentile (221 ms) is about 20 times the median (10 ms). The likely cause is the bookings page: every action redirects to `/bookings`, which lists every booking, including cancelled ones, so it grows during the run (611 bookings by the end). That is also why the money flow received 983 MB and the browse flow 22 MB. Showing bookings in pages, or only the current customer's, would fix it; that change was not made.

**How to run.** Start the app with `./mvnw spring-boot:run`, then in a second terminal run `k6 run k6/money-flow.js`. Restart the app before running `k6 run k6/browse-flow.js`.

## Lessons learned

- Writing browser tests showed that the forms had no accessible names. Adding labels made the tests simpler and also helps screen reader users.
- Unit tests can pass in any date, but the running app always uses today's. A browser test of a date rule has to change the stored data (late payment) or cannot be forced at all (Friday discount).
- Checking the exact exception message is stricter than only checking that something was thrown: the test now fails if the wrong rule rejects the input.
- The app shows errors on a normal page with status 200, so both the browser tests and the k6 checks have to read the page text.
- Load testing found something the other tests could not: a page that works fine with a few bookings gets heavier as bookings pile up.
- The browser can hide a server rule. The delay field's `max="365"` stops the form before the server sees 366, so the test removes the attribute to prove that the server also refuses the value.
- A test that only checks for a success message does not show the change happened. The manager tests also check that the booking leaves the list or that the status changes.

## Bugs found and fixed

**Fixed**

| Bug | Found by | Symptom | Fix |
|---|---|---|---|
| Booking form and quiz fields had no accessible names | Writing the Playwright tests | Screen readers, and role-based locators, could not tell the fields apart | Added `<label>` elements in `bookings.html` and an `aria-label` on each quiz list in `quiz.html` |
| Success and error messages had no role | System tests for UC-001 to UC-003 and UC-011 to UC-014 | The messages were plain paragraphs, so a screen reader would not announce them and the tests could not find them by role | Added `role="alert"` to the message paragraphs in `login.html`, `register.html`, `profile.html`, `bookings.html`, `manifest.html` and `manifest-launch.html` |
| Launches table headers were not column headers | System test UC-004-ST-001 | The test found no column headers on the launches page | Added `scope="col"` to each header cell in `launches.html` |

**Found, not fixed**

| Bug | Found by | Symptom | Fix |
|---|---|---|---|
| Session id appears in the URL | System test UC-010-ST-003 | A visitor opening `/quiz` is redirected to `/login;jsessionid=...`, so the session id can end up in browser history or logs | Not fixed. A likely fix is to track sessions by cookie only (not tried) |
| The page shown for a rejected rule (for example a delay of 366 days) has no alert role | System test UC-013-ST-002 | The error is shown on its own page and is not marked as an alert, so the test checks its text instead of its role | Not fixed. A likely fix is to add `role="alert"` to that message (not tried) |
| The bookings page lists every booking | k6 money flow | The page grows with each booking: p95 221 ms against a 10 ms median, and 983 MB sent in two minutes | Not fixed. A likely fix is to show bookings in pages or only the current customer's (not tried) |

# Glossary

- **Balance due date:** The date by which the unpaid portion of a booking is
  due; currently set to 90 days before launch, or the booking date if later.
- **Compliance review:** A review required for an export-controlled or
  hazardous-material payload.
- **Deposit:** The amount charged when a booking is created; currently 20% of
  the total price.
- **GTO:** Geostationary Transfer Orbit, represented in the application by the
  `GTO` orbit option.
- **H2:** The relational database used by the application in this project;
  the configured instance is in memory.
- **Launch manifest:** The active set of payload bookings assigned to a
  particular launch.
- **Manifest manager:** A user with the `LAUNCH_MANIFEST_MANAGER` role who may
  review bookings and perform launch operations.
- **LEO:** Low Earth Orbit, represented in the application by the `LEO` orbit
  option.
- **Payload bump:** Removal of the lowest-priority active booking from a
  launch, with the current implementation recording a refund plus 10%
  compensation.
- **Payload:** The satellite or other customer cargo whose mass, size, orbit,
  and compliance attributes are recorded on a booking.
- **Quiz discount:** A one-time 5% discount associated with a perfect Apollo
  timeline quiz result.
- **Scrubbed launch:** A launch marked `SCRUBBED`; the current booking logic
  rejects new bookings for it.
- **Sprint:** A time-boxed project period for delivering and validating
  planned work.
- **U (unit):** The size unit entered for a payload; the current price
  calculation charges a surcharge for each unit above the first.
# Sprint Report

Commit history is evidence of committed work, not a complete measure of
individual effort. Sprint 1 corresponds to Milestone 1, Sprint 2 to
Milestone 2, and Sprint 3 to Milestone 3.

## Sprint 1 (Milestone 1)

**Reporting date:** 19 October 2026
**Evidence:** Team checklist and repository commit history through 19 October
2026.

### Sprint 1 role and task assignments

- **Maximus Upton — data/setup and compliance:** Start from the course skeleton;
  create entities, repositories, and sample data; implement insurance and
  compliance workflow; prepare README and project report.
- **Omar Adil — accounts and launch operations:** Implement login, roles, and
  navigation; add launch browsing and manifest-manager screens/actions.
- **Nathaniel Gaines — booking and pricing:** Implement pricing and booking,
  deposit/balance, cancellation, and rebooking logic.

### Sprint 1 contributions and status

The repository records Maximus's user/role foundation and booking-to-user link
(13 Oct), seeded sample accounts, insurance/compliance workflow with scheduled
auto-release (14 Oct), user table mapping fix (14 Oct), and README,
specification, and sprint report (15 and 19 Oct); see Appendix A for the
commit table. Omar's registration/login/profile, validation/lockout,
launch-capacity, and manager-guarded manifest operations; and Nate's
pricing/booking/cancellation foundation, sample data, and later quiz/discount
workflow.

The repository now contains implementations for most scheduled feature tasks;
the team should validate them against the approved Milestone 0.2 specification
and reconcile the original checkbox list. This report cannot verify final
business-rule sign-off, video completion, final merge, zip cleanup, Canvas
upload, GitHub access confirmation, or the live demonstration. Those remain
team-owned submission/review actions.

## Sprint 2 (Milestone 2)

**Reporting date:** 12 November 2026
**Evidence:** Repository commit history and a passing `mvnw clean test` run
(68 tests, 0 failures) on 12 November 2026.

### Sprint 2 role and task assignments

- **Maximus Upton — testing and quality:** Set up the automated unit-test
  suite for the service layer, configure coverage reporting, and fix defects
  the tests uncover.
- **Omar Adil — launch, manifest, and capacity services:** Write the unit tests for `LaunchServiceImpl`, `LaunchStatusServiceImpl`, `ManifestServiceImpl`, and `CapacityCalculator`, and verify whole-suite coverage and build reporting.
- **Nathaniel Gaines — pricing, cancellation, booking, and quiz services:** Write the
  unit tests for `PricingServiceImpl`, `CancellationServiceImpl`,
  `BookingServiceImpl`, and `QuizServiceImpl`, and document each test case.

### Sprint 2 contributions and status — Maximus Upton

| Task | Status | Evidence |
|---|---|---|
| Write JUnit 5/Mockito tests for registration and login (UC-01, UC-02) | Done | `AuthServiceImplTest` (12 cases) |
| Test field validation rules (BR-14, BR-15, BR-16) | Done | `CredentialValidatorTest` (15 cases) |
| Test password hashing, including corrupted-hash and SHA-256-unavailable paths | Done | `PasswordHasherTest` (9 cases) |
| Test profile edit and password change (UC-03) | Done | `ProfileServiceImplTest` (11 cases) |
| Test role enforcement (BR-21) | Done | `RoleGuardTest` (8 cases) |
| Test compliance review, rejection, and expiry (UC-15) | Done | `ComplianceReviewServiceTest` (13 cases) |
| Fix defect found by tests: `PasswordHasher.matches` threw on invalid Base64 | Done | Commit `0699c68` |
| Add JaCoCo coverage reporting | Done | `pom.xml`; report in `target/site/jacoco` |
| Reorganize tests into the `services` package and resolve stale build output | Done | Commit `0b4e900`, `mvnw clean` |
| Set `JAVA_HOME` so the Maven Wrapper runs from a plain terminal | Done | Local environment configuration |
| Update specification and sprint report for Milestone 2 | Done | Appendix A, revision 1.2 |

**Result:** 68 of 68 tests pass. Whole-application coverage is about 24%
instruction and 31% branch, because controllers, repositories, and the
booking, pricing, launch, manifest, and quiz services do not yet have unit
tests.

**Remaining work for the team:** Unit tests for the booking, pricing,
cancellation, launch, manifest, and quiz services, and controller-level tests,
would raise coverage; these are not yet assigned.

### Sprint 2 contributions and status — Nathaniel Gaines

| Task | Status | Evidence |
|---|---|---|
| Test pricing: mass rounding, size surcharge, orbit multiplier, successive discounts, rounding to cents (UC-05, BR-01 to BR-07) | Done | `PricingServiceImplTest` (21 cases, UC-05-TC-01 to TC-21) |
| Test cancellation fee schedule and refund rules, including the 14-day delay rule and the deposit floor (UC-08, BR-10, BR-11, BR-14) | Done | `CancellationServiceImplTest` (17 cases, UC-08-TC-01 to TC-10) |
| Test booking quotes, creating bookings, capacity and open-launch checks, paying the balance, and listing/filtering (UC-05, UC-06, UC-07, UC-16) | Done | `BookingServiceImplTest` (20 cases) |
| Test booking cancellation and free rebooking after a launch delay (UC-08, UC-09) | Done | `BookingServiceCancelRebookTest` (11 cases) |
| Test the Apollo timeline quiz: scoring, one-use discount, login and answer checks (UC-10, BR-05) | Done | `QuizServiceImplTest` (16 cases, UC-10-TC-01 to TC-16) |
| Document every test case with ID, description, stubbing, steps, expected results, and test data | Done | `docs/M2_TestCases_Nate.md` |

All tests use JUnit 5 and Mockito (`@Mock`, `@InjectMocks`). The repositories and
the collaborating services are mocked, and there is no `@SpringBootTest`.
Each test ID traces to its use case.

**Result:** 85 of 85 tests pass. JaCoCo reports 100% branch and line coverage for
all four classes (Pricing 18 of 18 branches, Cancellation 12 of 12, Booking 32 of
32, Quiz 22 of 22). The highest cyclomatic complexity of any method in these
classes is 5 (limit 10). With the other members' tests the full suite runs 153
tests with no failures.

**Observations from writing the tests (no test failed):**

- `createBooking` checks the quiz discount twice (once directly and once inside
  `getQuote`).
- `createBooking` sets the compliance review deadline from the system clock
  instead of the `today` argument, so its exact value cannot be tested.
- `rebook` does not stop a booking from being rebooked onto its current launch,
  where its own mass would count against capacity, and does not recompute the
  balance due date.
- `cancelBooking` for a launch whose date has passed (with a delay of 14 days or
  less) surfaces an `IllegalArgumentException` from the fee-rate method instead of
  a booking-level `IllegalStateException`.
- `payBalance` would throw a `NullPointerException` for a booking with no balance
  due date; the normal flow always sets one.
- Code comments in the services use older rule numbers (BR2, BR6, BR8, BR9) that
  do not match the BR-01 to BR-24 numbering in this specification.

### Sprint 2 contributions and status — Omar Adil

| Task | Status | Evidence |
|---|---|---|
| Test launch creation, schedule updates, and launch status transitions (UC-04, UC-13, UC-14) | Done | `LaunchServiceImplTest`, `LaunchStatusServiceImplTest` |
| Test manifest generation, payload assembly, and validation rules (UC-11, UC-12) | Done | `ManifestServiceImplTest` |
| Test payload capacity calculations and boundary limits | Done | `CapacityCalculatorTest` |
| Verify full-suite JUnit 5/Mockito execution and JaCoCo coverage reporting | Done | `./mvnw clean test jacoco:report` (177 tests, 0 failures) |
| Merge Milestone 2 test branch into `main` | Done | Commit merging `test/omar-milestone-2` |

All tests use JUnit 5 and Mockito (`@Mock`, `@InjectMocks`) without `@SpringBootTest`, and each test ID traces to its corresponding use case.

**Result:** All unit tests across the launch, manifest, and capacity modules pass (contributing to the full 177-test suite with 0 failures). JaCoCo reports 100% branch and line coverage for all four classes, with every method maintaining a cyclomatic complexity of 10 or less.

**Observations from writing the tests (no test failed):**
- Isolated all service and utility logic from persistence dependencies using Mockito stubs so tests execute deterministically without a live database.
- Verified full-package coverage metrics via `./mvnw clean test jacoco:report` to ensure accurate branch and cyclomatic complexity reporting across all service classes.

## Sprint 3 (Milestone 3)

**Reporting date:** 3 December 2026
**Evidence:** Repository commit history from 28 November 2026 through 3
December 2026.

### Sprint 3 role and task assignments

- **Maximus Upton — mutation testing, CI, and exceptions:** Add mutation
  testing to the service layer, set up continuous integration, and replace
  generic exceptions with typed ones in the services covered by my tests.
- **Omar Adil — system testing and report:** Write the Playwright system tests
  for accounts, launch browsing and the manager operations; document the unit
  test cases and traceability for the launch, manifest and capacity services;
  collect the feedback log, traceability table and coverage numbers.

### Sprint 3 contributions and status — Maximus Upton

| Task | Status | Evidence |
|---|---|---|
| Add PIT mutation testing to the Maven build and document the command | Done | `pom.xml`, `README.md`, commit `9d3df0c` |
| Write tests that kill surviving mutants in booking, quiz, manifest, launch status, and password hashing | Done | `MutationKillingTest` (7 cases), commit `9d3df0c` |
| Run PIT on the service layer and address the surviving mutant (`CancellationServiceImpl:38`, equivalent mutant) | Done | `Math.max` rewrite, refund boundary test in `MutationKillingTest` (8 cases) |
| Create the CI workflow | Done | `.github/workflows/ci.yml`, commit `504dd96` |
| Document that the project has no pip dependencies | Done | `requirements.txt`, commit `c7d3ff5` |
| Switch CI to JDK 17 and `./mvnw test` | Done | Commit `c9abba6`, merged as PR #4 (`d127f0f`) |
| Replace generic exceptions with typed exceptions and assert exact types and messages in tests | Done | Commit `177027e` |
| Update specification and sprint report for Milestone 3 | Done | Appendix A, revision 1.4 |

### Sprint 3 contributions and status — Omar Adil

| Task | Status | Evidence |
|---|---|---|
| Write Playwright system tests for registration, login and logout, profile, launch browsing and the manager operations (UC-001 to UC-004, UC-011 to UC-014) | Done | `RegisterSystemTest`, `LoginSystemTest`, `ProfileSystemTest`, `LaunchBrowseSystemTest`, `ManagerSystemTest` (21 tests) |
| Add `role="alert"` and `scope="col"` to the templates so the tests can use role-based locators | Done | `login.html`, `register.html`, `profile.html`, `bookings.html`, `manifest.html`, `manifest-launch.html`, `launches.html` |
| Document the unit test cases (stubbing, steps, expected results) and their traceability for the launch, manifest and capacity services | Done | Appendix D, unit test traceability table |
| Run PIT on the account and launch services | Done | `AuthServiceImpl`, `ManifestServiceImpl` and `LaunchStatusServiceImpl`: all mutants killed |
| Run the k6 browse flow on a second machine | Done | `k6/browse-flow.js`, Performance testing |
| Collect the feedback log, traceability table and coverage numbers | Done | Appendix D |

**Result:** PIT reports 301 mutations generated and 301 killed (100% mutation
score, 100% test strength, 100% line coverage of the mutated classes) after
the final run; the first run killed 302 of 303 (99%). The report is generated at `target/pit-reports` with
`./mvnw test-compile org.pitest:pitest-maven:mutationCoverage`, and CI runs
`./mvnw test` on every push and pull request to `main`. This report does not
record a passing CI run.