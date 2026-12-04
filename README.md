# Delay Penalty Portal

A client contract and delivery-delay penalty app for **Vanguard MedLogix**.

## The problem
Vanguard MedLogix is a healthcare logistics company that manages 40+
hospital supply contracts. Late deliveries and vendor penalty deductions
are tracked by hand in spreadsheets and emails. This causes billing
disputes with hospitals and an estimated 15% revenue loss.

## What this app does
1. **Adds delivery records in two ways.**
   - **CSV import:** reads scheduled vs. actual delivery records from a
     CSV file and saves them.
   - **Manual entry:** lets you type a single delivery into a form.
2. **Calculates delays and penalties.** A delivery that arrives after its
   promised SLA window is marked Late, and a flat 5% penalty is deducted
   from that delivery's vendor payout.
3. **Produces vendor payout statements.** Shows total payout, total
   penalties and net payable for each vendor. Every calculation is saved,
   so the data is still there after the app restarts.
4. **Handles bad data without crashing:**
   - Duplicate delivery IDs are skipped and counted.
   - Missing timestamps are marked "Needs Review" and no penalty is applied.
   - Negative payouts are rejected and flagged.

## Assumptions
- A delivery is late if its actual time is after the scheduled time plus
  its SLA window.
- The penalty is a flat 5% of the delivery's vendor payout, whatever the
  length of the delay.
- Money is stored in paise (whole numbers), so the 5% calculation has no
  rounding errors.

## Tech stack
- Kotlin
- Jetpack Compose
- Room (SQLite)

## Project structure
```
data/    Delivery entity, DAO, database
logic/   Delay and penalty calculation
ui/      Compose screens and ViewModel
```

## How to run
1. Open the project in Android Studio.
2. Let Gradle finish syncing.
3. Run the app on an emulator or a connected phone.

## Testing
The delay and penalty calculation (`logic/`) has unit tests. Run them from
Android Studio, or with `./gradlew test`.

## Status
Version 1.0 is complete. See `TECH_CHOICES.md` for the reasons behind the
technology choices.
