# Why I Chose This

**Technologies and Tools used:** Kotlin, Jetpack Compose, Room (SQLite), Git/GitHub. Deliveries can be added by importing a CSV file or by typing them in manually through a form. Either way, they are saved into Room.

## (a) Why I picked Room (SQLite) for storage

Payout statements must still be there after the app restarts, and every calculation must be saved so there is a record to check later. Room keeps the data in a SQLite database on the phone, so nothing is lost when the app closes.

It also fits this problem well:
- **No duplicates:** The delivery ID is the primary key, so the same delivery cannot be saved twice.
- **Same rules for both inputs:** CSV rows and manual entries go into the same table, so the duplicate check and totals work the same way.
- **Easy totals:** One query adds up each vendor's payout, penalties and net payable.
- **Safe saving:** A record is either fully saved or not saved at all.

I have used Room in my earlier apps (FridgeMate and Grama Kalyana Sports), and Kotlin and Jetpack Compose at MindMatrix, so I can build and explain every part of this app myself.

## (b) One alternative I considered and skipped

Using a plain CSV or JSON file as the place to keep the data, instead of only reading CSV files for import. It would work, but I would have to write my own code to catch duplicate delivery IDs and to work out vendor totals. Also, if the app closed while writing, the file could be left broken. Room handles these problems for me.

## (c) What breaks if daily data grows 10x

- **Long lists get slow.** Showing every delivery in one list would lag. *Fix: load the list in pages.*
- **Searches take longer.** Finding a delivery or vendor would be slower. *Fix: add an index on those columns (the vendor column already has one).*
- **Big CSV imports can freeze the screen.** Reading and saving a very large file in one go would hang the app. *Fix: import in smaller batches in the background.*
- **Vendor totals take longer.** They are recalculated over many more rows. *Fix: keep running totals, or calculate only for a chosen date range.*

I have not tested with 10x data. These are the problems I expect and how I would fix them.
