# Product Backlog: Daftari

## Backlog Summary
- Total User Stories: 20
- Must-Have: 16
- Should-Have: 2
- Nice-to-Have: 2
- Total Story Points: 83

| Sprint | Stories | Points |
|---|---|---|
| Sprint 1 | #1 – #5 | 15 |
| Sprint 2 | #6 – #10 | 21 |
| Sprint 3 | #11 – #13 | 13 |
| Sprint 4 | #14 – #16 | 13 |
| Sprint 5 | #17 – #20 | 21 |
| Sprint 6 | Final testing and presentation prep | – |

The sprints follow the timeline in the Project Proposal (section 8). Sprint 1 stays within the first-sprint capacity (10–15 points). Sprint 2 is above it because the proposal groups all customer management in it; if the team's velocity is lower, Story #10 moves to Sprint 3. Sprint 5 contains only Should-Have and Nice-to-Have stories, done if time permits.


## Must-Have Stories (Priority 1)

### Story #1: Project Setup & Configuration 
**Priority:** Must-Have · **Estimated Points:** 2 · **Sprint:** Sprint 1

**As a** development team
**I want to** set up the Android project, Firebase, the repository and the build pipeline
**So that** every team member can build, test and deliver features from day one

**Acceptance Criteria:**
1. **Given** a team member clones the repository
   **When** they open it in Android Studio and run the app
   **Then** it builds and runs on an emulator or phone without extra setup
2. **Given** the Firebase project is created
   **When** the app starts
   **Then** it connects to Firebase Authentication and Cloud Firestore
   **And** the Firestore security rules allow each user to access only their own data
3. **Given** a pull request is opened on GitHub
   **When** GitHub Actions runs
   **Then** the project is built and the unit tests run automatically

**Technical Notes:** Java + MVVM package structure, app theme and fonts from the approved design, `.gitignore`, README, `develop` branch with pull requests.

---

### Story #2: Registration with Email Verification 
**Priority:** Must-Have · **Estimated Points:** 5 · **Sprint:** Sprint 1

**As a** new shop owner
**I want to** create an account with my email and a password
**So that** my debt records are saved in a secure account that I can recover

**Acceptance Criteria:**
1. **Given** I am on the registration screen
   **When** I enter my shop name, a valid email and a password of 6+ characters
   **Then** my account is created
   **And** a verification link is sent to my email
   **And** I am taken to the "Verify your email" screen
2. **Given** I am on the registration screen
   **When** I enter a password shorter than 6 characters, or the two passwords do not match
   **Then** I see an error under the password field
   **And** the account is not created
3. **Given** I enter an email that is already registered
   **When** I tap "Create account"
   **Then** I see "An account with this email already exists"
4. **Given** I registered but did not open the verification link
   **When** I try to log in
   **Then** I am asked to verify my email first
   **And** I can resend the verification email

**Dependencies:** Story #1 (project setup).

---

### Story #3: Login 
**Priority:** Must-Have · **Estimated Points:** 3 · **Sprint:** Sprint 1

**As a** registered shop owner
**I want to** log in with my email and password
**So that** I can access my customers' records from my phone

**Acceptance Criteria:**
1. **Given** I have a verified account
   **When** I enter the correct email and password
   **Then** I am taken to the home screen with my customers
2. **Given** I am on the login screen
   **When** I enter a wrong password
   **Then** I see "Wrong email or password"
   **And** I stay on the login screen
3. **Given** I checked "Remember me" and closed the app
   **When** I open the app again
   **Then** I do not need to type my email and password again

**Dependencies:** Story #2.

---

### Story #4: Password Reset 
**Priority:** Must-Have · **Estimated Points:** 2 · **Sprint:** Sprint 1

**As a** shop owner who forgot my password
**I want to** receive a password reset link by email
**So that** I can get back into my account without losing my data

**Acceptance Criteria:**
1. **Given** I am on the "Forgot password" screen
   **When** I enter my registered email and tap "Send"
   **Then** a reset link is sent to my email
   **And** I see "If this email is registered, you'll get a link"
2. **Given** I enter an email with an invalid format
   **When** I tap "Send"
   **Then** I see an error and no email is sent
3. **Given** I enter an email that is not registered
   **When** I tap "Send"
   **Then** I see the same message "If this email is registered, you'll get a link"
   **And** the app does not reveal whether the email has an account
4. **Given** I received a reset link
   **When** I open it after it has expired or after it was already used
   **Then** I see that the link is no longer valid
   **And** I can request a new link from the app

**Dependencies:** Story #2.

---

### Story #5: Guest Mode 
**Priority:** Must-Have · **Estimated Points:** 3 · **Sprint:** Sprint 1

**As a** new owner who is not ready to register
**I want to** try the app as a guest without an email
**So that** I can test it before creating an account

**Acceptance Criteria:**
1. **Given** I am on the login screen
   **When** I tap "Continue as guest"
   **Then** I enter the app without an email
   **And** I see a banner showing how many days are left in the 7-day trial
2. **Given** I am a guest
   **When** I tap "Log out"
   **Then** I see a warning that guest data will be lost, with an option to create an account instead
3. **Given** my 7-day guest trial has ended
   **When** I open the app
   **Then** I am asked to create an account to keep using it
   **And** my data is not deleted

**Dependencies:** Story #1 (Firebase Anonymous sign-in enabled).

---

### Story #6: Upgrade a Guest to an Account 
**Priority:** Must-Have · **Estimated Points:** 5 · **Sprint:** Sprint 2

**As a** guest who decided to keep using the app
**I want to** turn my guest session into a real account
**So that** I keep all the customers and transactions I already added

**Acceptance Criteria:**
1. **Given** I am a guest with customers and transactions
   **When** I tap "Create account" on the guest banner and verify my email
   **Then** all my customers and transactions are still there
2. **Given** I started the upgrade but chose "Change email" before verifying
   **When** I go back
   **Then** I am still a guest and my data is not lost
3. **Given** I am a guest
   **When** I try to create an account with an email that is already registered
   **Then** I see "An account with this email already exists"
   **And** I stay a guest with all my data intact

**Technical Notes:** The guest account is upgraded with Firebase `linkWithCredential`, so the user ID (and the data under it) stays the same.

**Dependencies:** Story #2, Story #5.

---

### Story #7: PIN and Fingerprint App Lock 
**Priority:** Must-Have · **Estimated Points:** 5 · **Sprint:** Sprint 2

**As a** shop owner
**I want to** protect the app with a 4-digit PIN and optionally my fingerprint
**So that** no one who picks up my phone can see or change my customers' debts

**Acceptance Criteria:**
1. **Given** I logged in for the first time
   **When** I create a 4-digit PIN and confirm it
   **Then** the PIN is required every time I open the app
2. **Given** I enabled fingerprint in my profile
   **When** I open the app
   **Then** I can unlock it with my fingerprint instead of the PIN
3. **Given** I am on the lock screen
   **When** I enter a wrong PIN 5 times
   **Then** the PIN is locked for 30 seconds
   **And** the lock time increases if I keep entering wrong PINs
4. **Given** I am in my profile
   **When** I choose "Change PIN"
   **Then** I can enter and confirm a new 4-digit PIN
   **And** the old PIN no longer unlocks the app

**Dependencies:** Story #3 or Story #5 (a signed-in user or a guest).

---

### Story #8: Add a Customer 
**Priority:** Must-Have · **Estimated Points:** 3 · **Sprint:** Sprint 2

**As a** shop owner
**I want to** add a customer with a name, phone number, due date and first debt
**So that** I can start tracking what they owe

**Acceptance Criteria:**
1. **Given** I am on the "New customer" screen
   **When** I enter a name (up to 50 characters), a phone number, a due date and a first debt amount
   **Then** the customer appears in my customers list with that balance
2. **Given** I leave the name empty
   **When** I tap "Save"
   **Then** I see "Enter the customer's name" and nothing is saved
3. **Given** a customer with the same phone number already exists
   **When** I tap "Save"
   **Then** I see a message that this phone number already exists

**Dependencies:** Story #3 or Story #5 (a signed-in user or a guest).

---

### Story #9: Customers List, Search and Status 
**Priority:** Must-Have · **Estimated Points:** 5 · **Sprint:** Sprint 2

**As a** shop owner
**I want to** see all my customers with their balance and status, and search by name or phone
**So that** I can find any customer in seconds and know who to follow up with

**Acceptance Criteria:**
1. **Given** I am on the home screen
   **When** the list loads
   **Then** each customer shows the name, the current balance and a status: on time, due soon (3 days or less) or overdue
   **And** the top of the screen shows the total amount owed by all customers
2. **Given** I have many customers
   **When** I type part of a name or phone number in the search box
   **Then** only matching customers are shown

**Dependencies:** Story #8.

---

### Story #10: Edit Customer Details 
**Priority:** Must-Have · **Estimated Points:** 3 · **Sprint:** Sprint 2

**As a** shop owner
**I want to** edit a customer's name, phone number and payment due date
**So that** the customer's details stay correct and reminders follow the latest agreement

**Acceptance Criteria:**
1. **Given** I open a customer's account
   **When** I tap "Edit" and change the name or the phone number, then tap "Save"
   **Then** the new details appear on the account and in the customers list
2. **Given** I am editing a customer
   **When** I clear the name, or enter a phone number that belongs to another customer
   **Then** I see an error and nothing is saved
3. **Given** I open a customer's account
   **When** I tap the due date and pick a new date
   **Then** the new date is saved
   **And** the status (on time / due soon / overdue) is recalculated from the new date

**Dependencies:** Story #8.

---

### Story #11: Record a Debt 
**Priority:** Must-Have · **Estimated Points:** 5 · **Sprint:** Sprint 3

**As a** shop owner
**I want to** record a new purchase on credit with an amount, date and note
**So that** the customer's balance increases automatically without manual calculation

**Acceptance Criteria:**
1. **Given** a customer with a balance of ₪50
   **When** I add a debt of ₪20 with the note "Bread and milk"
   **Then** the transaction appears at the top of the customer's history
   **And** the balance becomes ₪70
2. **Given** I am adding a debt
   **When** I type the amount with Arabic digits (e.g., ٢٠)
   **Then** it is accepted as 20
3. **Given** I enter 0, a negative amount, or a note longer than 200 characters
   **When** I tap "Save"
   **Then** I see an error and nothing is saved

**Technical Notes:** Amounts are stored as whole agorot (long). The balance is updated with `FieldValue.increment` in the same batch as the transaction.

**Dependencies:** Story #8.

---

### Story #12: Record a Payment 
**Priority:** Must-Have · **Estimated Points:** 3 · **Sprint:** Sprint 3

**As a** shop owner
**I want to** record a payment from a customer
**So that** it is deducted from what they owe

**Acceptance Criteria:**
1. **Given** a customer with a balance of ₪70
   **When** I record a payment of ₪30
   **Then** the balance becomes ₪40
   **And** the payment appears in the history in a different color from debts
2. **Given** a customer with a balance of ₪40
   **When** I enter a payment of ₪100
   **Then** I see a warning that the payment is larger than the balance
   **And** the payment is saved only if I confirm
3. **Given** I am recording a payment
   **When** I enter 0 or a negative amount and tap "Save"
   **Then** I see an error and nothing is saved
   **And** the balance does not change

**Dependencies:** Story #11.

---

### Story #13: Edit a Transaction with Edit History 
**Priority:** Must-Have · **Estimated Points:** 5 · **Sprint:** Sprint 3

**As a** shop owner
**I want to** correct the amount or note of a transaction
**So that** mistakes can be fixed while keeping a record of what was changed

**Acceptance Criteria:**
1. **Given** a debt of ₪20 and a balance of ₪40
   **When** I tap the transaction and change the amount to ₪25
   **Then** the balance becomes ₪45
   **And** the edit history shows the old value, the new value and the date of the edit
2. **Given** I am editing a transaction
   **When** I tap "Cancel"
   **Then** nothing changes
3. **Given** I am editing a transaction
   **When** I change the amount to 0 or a negative number, or the note to more than 200 characters, and tap "Save"
   **Then** I see an error and nothing is saved
   **And** the balance and the edit history stay the same

**Dependencies:** Story #11, Story #12.

---

### Story #14: Archive and Restore a Transaction 
**Priority:** Must-Have · **Estimated Points:** 5 · **Sprint:** Sprint 4

**As a** shop owner
**I want to** delete a transaction into an archive instead of erasing it
**So that** I can restore it if I deleted it by mistake

**Acceptance Criteria:**
1. **Given** a debt of ₪25 and a balance of ₪45
   **When** I delete the transaction and confirm
   **Then** it disappears from the customer's history and appears in the archive
   **And** the balance becomes ₪20
2. **Given** the transaction is in the archive
   **When** I tap "Restore"
   **Then** it returns to the customer's history and the balance becomes ₪45 again
3. **Given** the transaction is in the archive
   **When** I choose "Delete permanently" and confirm
   **Then** it is removed for good

**Dependencies:** Story #11.

---

### Story #15: Archive and Restore a Customer 
**Priority:** Must-Have · **Estimated Points:** 3 · **Sprint:** Sprint 4

**As a** shop owner
**I want to** archive a customer who no longer buys from me
**So that** my list stays clean without losing their history

**Acceptance Criteria:**
1. **Given** a customer in my list
   **When** I archive them
   **Then** they disappear from the home screen and appear in the archive with their balance
2. **Given** an archived customer
   **When** I restore them
   **Then** they return to the home screen with the same balance and transactions
3. **Given** a customer who still owes money
   **When** I tap "Archive"
   **Then** I see a warning that this customer still has a balance
   **And** the customer is archived only if I confirm

**Dependencies:** Story #8.

---

### Story #16: Share a Customer Statement as PDF 
**Priority:** Must-Have · **Estimated Points:** 5 · **Sprint:** Sprint 4

**As a** shop owner
**I want to** share a clear PDF statement with a customer
**So that** the customer can check what they owe and disputes are reduced

**Acceptance Criteria:**
1. **Given** I open a customer's account
   **When** I tap "Statement"
   **Then** a preview shows all transactions with dates, amounts and the current balance
2. **Given** the statement preview is open
   **When** I tap "Share PDF"
   **Then** a PDF file is created and I can send it (e.g., via WhatsApp) or print it
3. **Given** a customer who has no transactions yet
   **When** I tap "Statement"
   **Then** the preview shows a balance of ₪0 and the message "No transactions yet"

**Dependencies:** Story #11, Story #12.

---

## Should-Have Stories (Priority 2)

### Story #17: Due-Date Notifications and WhatsApp Reminders 
**Priority:** Should-Have · **Estimated Points:** 8 · **Sprint:** Sprint 5

**As a** shop owner
**I want to** get a notification when a customer's due date is near or has passed
**So that** I remember to ask for the payment on time

**Acceptance Criteria:**
1. **Given** a customer with a balance whose due date is in 3 days or less, or has passed
   **When** the daily check runs (even if the app is closed)
   **Then** I receive a phone notification with the customer's name and amount
2. **Given** I open the notifications screen
   **When** I have read a notification
   **Then** it is no longer shown as new
3. **Given** I see a notification about a customer
   **When** I tap "WhatsApp reminder"
   **Then** WhatsApp opens with a ready message that includes the customer's name and the amount owed
4. **Given** I turned off notifications in my profile
   **When** the daily check time comes
   **Then** no notification is shown

**Dependencies:** Story #9 (customer status), Story #10 (due date).

---

### Story #18: Reports Dashboard 
**Priority:** Should-Have · **Estimated Points:** 8 · **Sprint:** Sprint 5

**As a** shop owner
**I want to** see reports on my debts and collections
**So that** I understand how well my shop is collecting its money

**Acceptance Criteria:**
1. **Given** I open the reports screen
   **When** I choose "This month", "Last 3 months" or "This year"
   **Then** I see the new debts, the collected amount and the collection rate for that period
2. **Given** I have overdue customers
   **When** I open the reports screen
   **Then** I see the number of overdue customers and the total they owe
3. **Given** I have transactions over the last 6 months
   **When** I look at the chart
   **Then** I see debts and payments for each month

**Dependencies:** Story #11, Story #12.

---

## Nice-to-Have Stories (Priority 3)

### Story #19: Dark Mode 
**Priority:** Nice-to-Have · **Estimated Points:** 2 · **Sprint:** Sprint 5

**As a** shop owner who works at night
**I want to** switch the app to a dark theme
**So that** the screen is easier on my eyes

**Acceptance Criteria:**
1. **Given** I am in my profile
   **When** I turn on "Dark mode"
   **Then** all screens switch to the dark theme
   **And** the choice is kept after I close and reopen the app
2. **Given** I selected "Follow system" in my profile
   **When** my phone switches between light and dark mode
   **Then** the app switches with it
3. **Given** dark mode is on
   **When** I share a customer's PDF statement
   **Then** the PDF is still created on a white background so it prints clearly

---

### Story #20: Arabic and English Language 
**Priority:** Nice-to-Have · **Estimated Points:** 3 · **Sprint:** Sprint 5

**As a** shop owner
**I want to** use the app in Arabic or English
**So that** I can use the language I'm most comfortable with

**Acceptance Criteria:**
1. **Given** I am in my profile
   **When** I change the language to English
   **Then** all screens, dates and messages appear in English with left-to-right layout
2. **Given** I changed the language
   **When** I reopen the app
   **Then** it opens in the language I chose
3. **Given** the app is in English
   **When** I type an amount with Arabic digits (e.g., ٢٠)
   **Then** it is still accepted as 20

---

## Icebox (Future Considerations)
- Export a PDF report of all customers and their balances
- Customer-facing link where the customer can see their own balance
- SMS reminders for customers without WhatsApp
- Multiple shop workers on one account with different permissions
- Export data to Excel / CSV

## Story Dependencies (summary)
- #1 Project setup → #2 Registration → #3 Login → #4 Password reset
- #1 Project setup → #5 Guest mode → #6 Upgrade to account
- #3 Login or #5 Guest → #7 PIN lock, #8 Add customer
- #8 Add customer → #9 List & status, #10 Edit customer, #11 Debt, #15 Archive customer
- #11 Debt → #12 Payment → #13 Edit transaction, #14 Archive transaction, #16 PDF statement
- #9 Customer status + #10 Due date → #17 Notifications; #11 + #12 → #18 Reports
