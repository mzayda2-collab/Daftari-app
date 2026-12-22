# Sprint 2 Plan — Daftari

## Sprint Information
| | |
|---|---|
| **Sprint Number** | 2 |
| **Duration** | 4 days |
| **Start Date** | Tuesday, 22 Dec 2026 |
| **End Date** | Friday, 25 Dec 2026 |
| **Team Velocity (Sprint 1)** | 15 story points |
| **Committed / Stretch** | 18 points / 3 points |
| **Product Owner** | Maram Zaida |
| **Scrum Master** | Sondos Abu Skhail |
| **Developers** | Maram Zaida, Sondos Abu Skhail, Marwa Zaida |

## Sprint Goal
> A shop owner can add customers and find any of them with their balance and status, the app is protected by a PIN or fingerprint, and a guest can become a registered user without losing data.

## Selected User Stories

| # | Story | Points | Priority | Assigned to | Reviewer | Commitment |
|---|---|---|---|---|---|---|
| #8 | Add a Customer | 3 | Must-Have | Maram | Sondos | Committed |
| #7 | PIN and Fingerprint App Lock | 5 | Must-Have | Sondos | Marwa | Committed |
| #9 | Customers List, Search and Status | 5 | Must-Have | Marwa | Maram | Committed |
| #6 | Upgrade a Guest to an Account | 5 | Must-Have | Maram | Sondos | Committed |
| #10 | Edit Customer Details | 3 | Must-Have | Marwa | Maram | Stretch |
| | **Total** | **21** | | | | |

The committed scope is above the Sprint 1 velocity, so #10 is a stretch story. If it is not in review by the Thursday standup, it moves to Sprint 3, as the Product Backlog allows.

The full acceptance criteria are in [product-backlog.md](product-backlog.md).

### Story #8: Add a Customer
**Points:** 3 · **Assigned to:** Maram · **Depends on:** nothing open

**Tasks:**
- [ ] Money and phone validation, with unit tests
- [ ] Firestore data layer for customers, with the first debt saved in the same batch
- [ ] "New customer" sheet: name, phone, due date, first debt
- [ ] Simple customers list on the home screen

### Story #7: PIN and Fingerprint App Lock
**Points:** 5 · **Assigned to:** Sondos · **Depends on:** nothing open

**Tasks:**
- [ ] PIN hashing and wrong-attempt lockout, with unit tests
- [ ] Create PIN screen (enter and confirm)
- [ ] Lock screen with PIN and fingerprint
- [ ] Small profile screen: fingerprint switch, Change PIN, Log out
- [ ] Open the lock screen on every app start

### Story #9: Customers List, Search and Status
**Points:** 5 · **Assigned to:** Marwa · **Depends on:** #8

**Tasks:**
- [ ] Customer status logic (on time, due soon, overdue), with unit tests
- [ ] Status label on each customer
- [ ] Total amount owed at the top of the home screen
- [ ] Search by part of the name or phone number

### Story #6: Upgrade a Guest to an Account
**Points:** 5 · **Assigned to:** Maram · **Depends on:** #7 (both change the sign-in flow)

**Tasks:**
- [ ] Link the guest to an email account with `linkWithCredential`
- [ ] Upgrade screen, opened from the guest banner and from the trial-ended dialog
- [ ] "Change email" before verifying returns the user to guest mode
- [ ] Error for an email that is already registered

### Story #10: Edit Customer Details (stretch)
**Points:** 3 · **Assigned to:** Marwa · **Depends on:** #9

**Tasks:**
- [ ] Customer account screen, opened from the list
- [ ] Edit name and phone, with the same validation as #8
- [ ] Change the due date and recalculate the status

## Definition of Done
A story is **Done** when:
- [ ] All acceptance criteria in the Product Backlog are met
- [ ] Code builds cleanly (Java + MVVM) and GitHub Actions CI is green
- [ ] Unit tests are written for the logic, with coverage ≥ 70%
- [ ] The app was run and tested on a real device or emulator
- [ ] Changes are submitted from a feature branch via a Pull Request with `Closes #<issue-number>`
- [ ] The Pull Request was reviewed and approved by a teammate before merge
- [ ] The Product Owner checked the result
- [ ] The Issue is moved to **Done** on the project board

## Sprint Schedule

| Day | Plan |
|---|---|
| **Tuesday, 22 Dec** | Sprint planning and standup. Start #8 and #7 |
| **Wednesday, 23 Dec** | Standup. Merge #8 and #7. Start #9 |
| **Thursday, 24 Dec** | Standup. Merge #9 and #6. Work on #10, or move it to Sprint 3 |
| **Friday, 25 Dec** | Final check, board screenshot, sprint review and retrospective, report submission |

> This is the plan. Actual start and end dates are recorded in the Sprint 2 report.

## Daily Standup
**Place:** WhatsApp voice call · **Duration:** 15 minutes maximum · **Facilitator:** Scrum Master

Each member answers:
1. What did I complete since the last standup?
2. What will I work on next?
3. Are there any blockers, or do I need help?

Each member also writes her answers in the WhatsApp group right after the call. Minutes are kept in `sprint-2-standups.md`.

## Risks and Mitigation

| Risk | Mitigation |
|---|---|
| 21 points in 4 days is more than Sprint 1 velocity | #10 is a stretch story and moves to Sprint 3 if needed |
| #9 and #10 wait for #8, and #6 waits for #7 | #8 and #7 start first; their Pull Requests are reviewed the same day |
| Merge conflicts in `MainActivity` and the sign-in flow | One story at a time in each area; pull `main` before starting a branch |
| Fingerprint does not work on some devices | The PIN always works as a fallback |
