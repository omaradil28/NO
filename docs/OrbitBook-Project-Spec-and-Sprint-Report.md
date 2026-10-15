# OrbitBook
## Project Specification and Sprint Report

**Draft for team review**  
**Course:** CptS 422  
**Team:** NO  
**Team members:** Omar Adil, Nathaniel Gaines, Maximus Upton  
**Prepared:** 15 October 2026

> This draft was assembled from the current repository, its commit history, and
> the team checklist shared for this task. It is not a substitute for the
> team's shared specification or approval of business-rule decisions. Rules
> below describe observed implementation behavior unless explicitly marked
> otherwise.

[[PAGEBREAK]]

# Revision History

- **0.1 — 15 October 2026 — Maximus Upton:** Initial repository-based draft;
  added implementation-observed specification, sprint status, and glossary.

# Table of Contents

- Project Overview
- Specification Status and Sources
- Stakeholders and Roles
- Scope
- Functional Requirements
- Implemented Business Rules
- Data and Application Design
- Acceptance Checks
- Known Gaps and Decisions Requiring Confirmation
- Sprint Report
- Glossary

# Project Overview

OrbitBook is a Spring MVC web application for reserving satellite payload space
on rideshare launches. A customer can request a price quote, create a booking,
pay its balance, cancel it, or rebook it after a sufficiently long launch
delay. Bookings involving export-controlled or hazardous payloads enter a
compliance review queue.

The application uses Spring Boot 3.1.3, Java 17, Spring MVC, Thymeleaf, Spring
Data JPA, and an in-memory H2 database. The current UI is served at
`http://localhost:8080`.

# Specification Status and Sources

This is a **draft derived from the implementation**, not the missing shared
team specification. The repository contains no separate specification,
decisions log, or sprint-report source at the time of writing. Accordingly:

- Business rules in this document are descriptions of the current Java
  implementation, not confirmation that the team approved those values.
- The project checklist is used as the source for planned ownership and
  outstanding tasks.
- Git history is used as evidence of recorded project activity. It does not
  prove the full scope of a person's contribution.
- The team still needs to review and settle any open business-rule questions
  before treating this draft as final.

# Stakeholders and Roles

- **Customer / payload operator:** Requests quotes and manages bookings.
- **Launch manifest manager:** A sample user role exists, but a dedicated
  manifest-management screen and role-enforced access are not present in the
  current application.
- **Compliance officer:** A sample user role exists, and the application
  provides a pending-review screen with approve and reject actions. The screen
  is not protected by sign-in or role-based access control.

# Scope

## Included in the current implementation

- View seeded launch and booking records and filter bookings by customer name.
- Calculate booking quotes using mass, payload size, destination orbit, and
  eligible discounts.
- Create bookings subject to launch-date, scrubbed-status, and payload-mass
  capacity checks.
- Collect a deposit, track the balance due date, and accept balance payment.
- Calculate cancellation refunds and allow rebooking for launches delayed
  more than 14 days.
- Route export-controlled or hazardous-material bookings to compliance review.
- Approve or reject pending compliance reviews and automatically release
  expired reviews.
- Seed sample users, launches, and bookings at application startup.

## Not included in the current implementation

- User sign-in, authentication, or role-based authorization.
- A launch manifest manager screen for creating or editing launches.
- Persistent production storage; the configured H2 database is in memory.
- An insurance pricing, policy, or claims workflow; the current booking form
  records an insured flag.

# Functional Requirements

These requirements restate behavior that can be observed in the current
application. They are not a replacement for the team's original requirements
or use cases.

1. **Launch and booking views:** The bookings page shall show launch details
   and bookings, and allow filtering bookings by customer name.
2. **Price quotes:** The application shall validate positive payload mass,
   payload size of at least one unit, and a supported orbit before returning a
   quote.
3. **Booking creation:** The application shall reject a scrubbed launch, a
   launch whose date is not in the future, and a booking that exceeds the
   launch's remaining mass capacity. Cancelled bookings do not count toward
   the capacity total.
4. **Deposits and balances:** A new booking shall record a 20% deposit and set
   its balance due date to 90 days before launch, or to the booking date if
   that deadline has already passed. A pending booking may be paid only after
   any required compliance review is no longer pending.
5. **Cancellations:** The application shall reject cancellation of completed
   or already cancelled bookings and record the refund amount for an eligible
   cancellation.
6. **Rebooking:** The application shall permit a no-charge rebooking only
   when the original launch's recorded delay is greater than 14 days, and
   shall validate that the replacement launch is open and has capacity.
7. **Compliance review:** A booking flagged as export-controlled or containing
   hazardous material shall enter pending review with a deadline seven days
   after booking. A reviewer may approve or reject it. Pending reviews past
   their deadline shall be auto-released by a scheduled check.
8. **Sample data:** On startup, the application shall seed example launches
   and users for a customer, launch manifest manager, and compliance officer.

# Implemented Business Rules

The following values and behavior are read from `PricingServiceImpl`,
`BookingServiceImpl`, `CancellationServiceImpl`, and the compliance-review
service. They must be checked against the team's agreed BR1-BR10 decisions.

## Pricing

- Base price is the payload mass rounded up to the next whole kilogram,
  multiplied by **$10,000 per kg**.
- Each size unit above the first adds a surcharge equal to **15% of the base
  price**.
- LEO uses a **1.0** multiplier; GTO uses a **1.5** multiplier.
- Discounts are applied successively: **15% loyalty** for at least three
  completed launches, **5% quiz** when eligible, and **2% Friday** when the
  booking date is Friday.
- The final quote is rounded to cents.

## Payments, cancellation, and rebooking

- The deposit is **20%** of the quoted total, rounded to cents.
- The balance due date is **90 days before launch**, but never earlier than
  the booking date.
- If balance payment is attempted after its due date, the booking is cancelled
  and the deposit is retained.
- The cancellation fee rate is based on days before launch:
  - 180 days or more: **10%**
  - 90-179 days: **30%**
  - 30-89 days: **60%**
  - 0-29 days: **90%**
- The cancellation fee is applied to the amount paid. The amount retained is
  at least the original 20% deposit. The refund is the amount paid minus the
  retained amount, with a floor of zero.
- When the recorded launch delay is **more than 14 days**, cancellation
  returns the amount paid, and no-charge rebooking is permitted. Exactly 14
  days does not meet the implemented threshold.

## Compliance

- Export-controlled or hazardous-material bookings are assigned a review
  deadline seven days after creation.
- A rejection or an expired review cancels the booking and sets its refund to
  the amount paid.
- A scheduler checks for expired reviews every 60 seconds.

# Data and Application Design

- **Launch:** Name, scheduled date, maximum payload mass, status, and delay in
  days.
- **Booking:** Customer and launch references, payload details, orbit,
  insurance and compliance flags, pricing and payment amounts, booking and
  balance dates, status, and refund.
- **User:** Name, unique email, and a role value (`CUSTOMER`,
  `LAUNCH_MANIFEST_MANAGER`, or `COMPLIANCE_OFFICER`).
- **Compliance status:** `NOT_REQUIRED`, `PENDING`, `APPROVED`, `REJECTED`,
  `CANCELLED`, or `AUTO_RELEASED`.

Spring MVC controllers serve Thymeleaf pages. Spring Data repositories use
JPA entities backed by the configured in-memory H2 database. Startup sample
data includes scheduled, delayed, and scrubbed launches, example users, a
customer's completed bookings, and a pending compliance booking.

# Acceptance Checks

The following checks express observable behavior in the current application.
They are suggested validation scenarios, not evidence that a test suite has
already passed.

- Start the application and confirm `/` redirects to `/bookings`.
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

# Known Gaps and Decisions Requiring Confirmation

- The shared team specification and its Decisions section were not present in
  the repository. This draft cannot certify that all business-rule questions
  are settled.
- No login or role enforcement is implemented; the compliance page itself
  notes that it has no sign-in or role-based access control.
- The project checklist assigns login, roles/navigation, and launch/manifest
  screens to Omar as outstanding work.
- The checklist assigns standalone pricing logic and booking/payment/
  cancellation/rebooking completion to Nate as outstanding work, even though
  pricing and some booking logic are already present in the repository. The
  checklist status should be reconciled by the team rather than silently
  changed based on code inspection.
- Insurance is recorded as a booking flag; no insurance price or claim
  behavior was found in the current implementation.
- The configured H2 database is in-memory, so data does not persist across
  application restarts.
- Final BR1-BR10 values, edge cases, use cases, and acceptance criteria need
  approval against the shared spec.

# Sprint Report

**Reporting date:** 15 October 2026  
**Evidence:** Team checklist supplied for this task and repository commit
history through 14 October 2026.

## Progress observed

- **Project setup and data model:** The Spring Boot skeleton, launch/booking
  entities, repositories, and startup sample data are present.
- **Booking foundation:** Existing commits record pricing, cancellation,
  booking, deposit/balance, capacity checks, and the bookings screen.
- **User and compliance foundation:** Existing commits record sample user
  roles/accounts, insurance/compliance workflow work, and a later user-class
  bug fix. The repository includes the compliance queue, approval/rejection,
  and scheduled deadline release.
- **Maximus documentation objective:** The README has been expanded with
  setup, run/test commands, screen overview, database settings, project
  structure, and implementation notes. This draft provides the title page,
  revision history, contents, glossary, and sprint report intended for the
  combined PDF.

Git history records activity by MaxUpton on 13-14 October for sample users,
roles, insurance/compliance, and a user-class bug fix; activity by
NathanielGaines records earlier setup, pricing, booking, cancellation, sample
data, and booking-screen work. These are commit records only, not a complete
measure of team contribution.

## Checklist status from the supplied plan

- **Maximus — README (install/run):** Completed in this documentation update.
- **Maximus — title page, revision history, contents, glossary, sprint report:**
  Drafted in this combined document.
- **Maximus — combine spec and sprint report into one PDF:** This document is
  the source for the generated combined PDF; its specification remains a
  repository-based draft pending team review.
- **Omar — GitHub access confirmation, login/roles/navigation, launch list and
  manifest-manager features:** Marked unchecked in the supplied checklist.
- **Nate — pricing logic and booking/deposit/balance/cancellation/rebooking
  work:** Marked unchecked in the supplied checklist; reconcile this status
  against the existing implementation and team validation.
- **All — settle business rules, watch assigned videos, write use cases, commit
  and push work, and run/click through each part:** Marked unchecked in the
  supplied checklist.
- **Final submission work:** Final merge and full-app run, video recording,
  PDF finalization, project zip cleanup, and Canvas upload/check were marked
  unchecked in the supplied checklist.

## Risks and next actions

1. Compare this implementation-based draft with the shared spec and replace
   or correct any inferred requirement before submission.
2. Record the team's final Decisions-section answers and author-approved use
   cases.
3. Reconcile checklist status with completed and validated work, especially
   pricing and booking logic.
4. Complete the remaining integration, merge, demo, packaging, and submission
   tasks in the team checklist.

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
- **LEO:** Low Earth Orbit, represented in the application by the `LEO` orbit
  option.
- **Payload:** The satellite or other customer cargo whose mass, size, orbit,
  and compliance attributes are recorded on a booking.
- **Scrubbed launch:** A launch marked `SCRUBBED`; the current booking logic
  rejects new bookings for it.
- **Sprint:** A time-boxed project period for delivering and validating
  planned work.
- **U (unit):** The size unit entered for a payload; the current price
  calculation charges a surcharge for each unit above the first.
