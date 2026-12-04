# Why I Chose This

**Technologies and Tools used:** Kotlin, Jetpack Compose, Room (SQLite), Git/GitHub. Deliveries can be added by importing a CSV file or by typing them in manually through a form. Either way, they are saved into Room.

## (a) Why I picked Room (SQLite) for storage

Payout statements must still be there after the app restarts, and every calculation must be saved so there is a record to check later. Room keeps the data in a SQLite database on the phone, so nothing is lost when the app closes.

It also fits this problem well:
- **No duplicates:** The delivery ID is the primary key, so the same delivery cannot be saved twice.
- **Same rules for both inputs:** CSV rows and manual entries go into the same table, so the duplicate check and totals work the same way.
- **Easy totals:** One query adds up each vendor's payout, penalties and net payable.
- **Safe saving:** A record is either fully saved or not saved at all.

I have used Room, Kotlin and Jetpack Compose in my earlier apps, so i am familiar with it.

## (b) One alternative I considered and skipped

Storing everything in a plain CSV or JSON file instead of a database. It would work for saving data, but a file is like a notebook: it does no checking. I would have to write my own code to spot repeated delivery IDs and to add up each vendor's totals. Also, if the app closed in the middle of saving, the file could be left half-written and broken. Room already does these jobs for me, so I chose it.

## (c) What breaks if daily data grows 10x

- **Long lists get slow.** Showing every delivery in one list would lag. *Fix: load the list in pages.*
- **Searches take longer.** Finding a delivery or vendor would be slower. *Fix: add an index on those columns (the vendor column already has one).*
- **Big CSV imports can freeze the screen.** Reading and saving a very large file in one go would hang the app. *Fix: import in smaller batches in the background.*
- **Vendor totals take longer.** They are recalculated over many more rows. *Fix: keep running totals, or calculate only for a chosen date range.*

I have not tested with 10x data. These are the problems I expect and how I would fix them.
