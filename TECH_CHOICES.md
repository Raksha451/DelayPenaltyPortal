# Technology Choices - Delay Penalty Portal

## Language: Kotlin
- **Conciseness and Safety**: Kotlin reduces boilerplate code and provides null-safety, which is critical for handling delivery logs where data might be missing or malformed.
- **Coroutines**: Essential for asynchronous database operations with Room, ensuring the UI remains responsive during data imports and calculations.

## UI Framework: Jetpack Compose
- **Declarative UI**: Simplifies the creation of dynamic lists (like vendor payout statements) and handles state changes more efficiently than the traditional View system.
- **Speed of Development**: Allows for rapid prototyping of the MindMatrix Industry Simulation requirements.

## Database: Room (SQLite)
- **Local Persistence**: Ensures that delivery records and penalty calculations are saved across app restarts.
- **Type Safety**: Room provides compile-time checks for SQL queries, reducing runtime errors.
- **Integration**: Works seamlessly with Kotlin Coroutines and Flow for real-time UI updates when data changes.

## Architecture: MVVM (Model-View-ViewModel)
- **Separation of Concerns**:
    - `data/`: Handles Room entities, DAOs, and the database instance.
    - `logic/`: Contains pure Kotlin logic for penalty calculations (5% flat rate) and SLA validation, making it easy to unit test.
    - `ui/`: Compose-based screens driven by ViewModels that manage UI state and interact with the data layer.

## Financial Representation: Long (Paise)
- **Precision**: To avoid the known rounding issues with `Float` or `Double` in financial applications, all monetary values are stored as `Long` representing paise (1/100th of a rupee). This ensures that the 5% penalty calculation remains mathematically accurate.
