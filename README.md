# Daftari

An Android application built with Java, MVVM (ViewModel + LiveData), and Firebase (Authentication & Cloud Firestore) that replaces the paper debt notebook for supermarket and small business owners. It tracks credit purchases and payments, calculates balances automatically, archives and restores transactions, and exports customer statements to PDF.

> **Course:** Practical Software Engineering — Team Project, UCAS
> **Methodology:** Agile / Scrum — 6 Sprints

## Key Features (MVP)
- **Accounts, Email Verification & Guest Mode:** Sign up with email verification before login, login, password reset, and guest mode with upgrade support without losing data.
- **Biometric (Fingerprint) Login:** Fast unlock via fingerprint after initial login.
- **Customer Management:** Add, edit, search, and archive customers with payment due dates and balance status.
- **Debt & Payment Transactions:** Record credit purchases and payments with automatic balance updates and edit history.
- **Transaction Archive & Restore:** Move deleted transactions to an archive for recovery or permanent deletion with balance recalculation.
- **Export Customer Statement to PDF:** Generate and share/print customer transaction statements using Android's `PdfDocument` API.

## Tech Stack
- **Language & IDE:** Java, Android Studio
- **Architecture & UI:** MVVM (ViewModel + LiveData), XML Layouts, Material Components
- **Backend & Database:** Firebase Authentication, Cloud Firestore
- **Device & Reporting:** AndroidX Biometric, WorkManager, Android `PdfDocument` API
- **Dev Tools & Testing:** Git/GitHub, GitHub Projects, GitHub Actions, JUnit, Espresso

## Team Members
| # | Full Name | Scrum Role | GitHub |
| :--- | :--- | :--- | :--- |
| 1 | Maram Zaida | Product Owner & Developer (Data & Logic) | [@mzayda2-collab](https://github.com/mzayda2-collab) |
| 2 | Sondos Abu Skhail | Scrum Master & Developer (Auth & Quality) | [@abuskhailsondos-crypto](https://github.com/abuskhailsondos-crypto) |
| 3 | Marwa Zaida | Developer (UI & Features) | [@mzaida-sys](https://github.com/mzaida-sys) |

## Workflow
- Every user story has a GitHub Issue, tracked on the GitHub Projects board.
- Each story is developed on its own branch (`feature/<name>`).
- Changes reach `main` only through a Pull Request, after a teammate's code review and a green CI build.
- Commit messages follow Conventional Commits (`feat:`, `fix:`, `docs:`, `chore:`, `test:`).

## Documentation
- [Project Proposal](docs/project-proposal.md)
- [Product Backlog](docs/product-backlog.md)
- [Sprint 1 Plan](docs/sprint-1-plan.md)
- [Sprint 1 Daily Standups](docs/sprint-1-standups.md)

## Repository
- **Repository:** https://github.com/mzayda2-collab/Daftari-app
- **Project Documentation:** Stored under `/docs`
