# Tech Choices

## Tools used
Kotlin, Jetpack Compose, Room (SQLite). Git/GitHub for version control.

### (a) Why I picked Room (SQLite) for storage
Payout statements must still be there after the app restarts, and every calculation must be saved as an audit trail. Room saves data in SQLite on the phone, so nothing is lost when the app closes.

It also fits the problem well:
- **Primary Key Safety**: The delivery ID is the primary key, so the same delivery cannot be saved twice.
- **Efficient Aggregation**: One query adds up each vendor's payout, penalties and net payable.
- **Transaction Safety**: Saving is safe: a record is either fully saved or not saved at all.

I used Room in my earlier Android apps (FridgeMate and Grama Kalyana Sports), so I know how tables and queries work. Kotlin and Jetpack Compose are the same tools I used at MindMatrix, so I can build and explain every part of the app myself.

### (b) Alternative I considered and skipped
Saving the results in a plain CSV or JSON file. It would work, but I would have to write my own code to catch duplicate delivery IDs and to calculate vendor totals. Also, if the app closed while writing, the file could be left broken. Room handles these problems for me.

### (c) What breaks if daily data grows 10x
- **List Performance**: Showing every delivery in one long list would become slow. *Fix: load the list in pages.*
- **Search Latency**: Looking up a delivery or a vendor would take longer. *Fix: add an index on those columns (the vendor column already has one).*
- **Import Blocking**: Importing a very large file could freeze the screen. *Fix: import in smaller batches in the background.*
- **Calculation Overhead**: The vendor summary would be recalculated over many more rows. *Fix: keep running totals, or calculate only for the selected date range.*

I have not tested with 10x data. These are the problems I expect and how I would fix them.
