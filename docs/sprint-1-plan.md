# Sprint 1 Plan — Daftari

| | |
|---|---|
| **Sprint** | 1 |
| **Dates** | Thursday, 17 Dec 2026 – Tuesday, 22 Dec 2026 |
| **Product Owner** | Maram Zaida |
| **Scrum Master** | Sondos Abu Skhail |
| **Developers** | Maram Zaida, Sondos Abu Skhail, Marwa Zaida |

## Sprint Goal
> Establish the project foundation (Java + MVVM structure, Firebase, repository configuration and CI) and deliver the user's entry into the app: a shop owner can register with email verification, log in, reset a forgotten password, or try the app as a guest.

## Selected Stories

| # | Story | Points | Priority | Assignee |
|---|---|---|---|---|
| #1 | Project Setup | 2 | Must-Have | Maram Zaida |
| #2 | User Registration with Email Verification | 5 | Must-Have | Sondos Abu Skhail |
| #3 | User Login | 3 | Must-Have | Marwa Zaida |
| #4 | Password Reset | 2 | Must-Have | Maram Zaida |
| #5 | Guest Mode | 3 | Must-Have | Marwa Zaida |
| | **Total** | **15** | | |

## Task Plan

| Task | Story | Assignee | Planned Start | Planned End |
|---|---|---|---|---|
| Add README, root `.gitignore` and Sprint 1 documents | #1 | Maram | 17 Dec | 17 Dec |
| Create the Java + MVVM project structure | #1 | Maram | 17 Dec | 17 Dec |
| Connect Firebase (Authentication & Firestore) | #1 | Maram | 17 Dec | 17 Dec |
| Add the GitHub Actions CI workflow (build + tests) | #1 | Maram | 17 Dec | 17 Dec |
| Registration screen, ViewModel and Firebase sign-up | #2 | Sondos | 18 Dec | 18 Dec |
| Send verification email and block unverified login | #2 | Sondos | 18 Dec | 19 Dec |
| Login screen, ViewModel and "Remember me" | #3 | Marwa | 18 Dec | 18 Dec |
| Password reset screen with a generic message | #4 | Maram | 19 Dec | 19 Dec |
| Guest login (anonymous auth) and guest banner | #5 | Marwa | 19 Dec | 19 Dec |
| Code review of each other's Pull Requests | All | All | 18 Dec | 20 Dec |
| Sprint 1 report and board screenshot | — | Sondos | 21 Dec | 21 Dec |

> Actual start and end dates are recorded in the Sprint 1 report.

## Dependencies & Coordination
- `#2`–`#5` rely on `#1 Project Setup` being merged into `main` first, so everyone builds on a clean, verified base with passing CI.
- `#5 Guest Mode` starts after the `#3 Login` Pull Request is open.
- All team members must accept their GitHub invitations so everyone appears in Assignees and PR Reviewers.
- **Code review rotation:** Sondos reviews Maram, Maram reviews Marwa, Marwa reviews Sondos.

## Daily Standups
Held on **17, 19 and 20 Dec** on Google Meet (max 15 minutes), facilitated by the Scrum Master.
Minutes are kept in [sprint-1-standups.md](sprint-1-standups.md).

## Definition of Done (DoD)
A story is **Done** when:
- [ ] All acceptance criteria in the Product Backlog are met
- [ ] Code builds cleanly (Java + MVVM) and GitHub Actions CI is green
- [ ] Unit tests are written for the logic, with coverage ≥ 70%
- [ ] The app was run and tested on a real device or emulator
- [ ] Changes are submitted from a feature branch via a Pull Request with `Closes #<issue-number>`
- [ ] The Pull Request was reviewed and approved by a teammate before merge
- [ ] The Issue is moved to **Done** on the project board

## Risks
| Risk | Plan |
|---|---|
| Stories `#2`–`#5` are blocked until `#1` is merged | `#1` is completed and merged on day 1 |
| Midterm exams in the same week | Small daily tasks, and standups to catch delays early |
