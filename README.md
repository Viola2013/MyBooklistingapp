# My Book Listing App

A simple Android application that allows users to search for books using the Google Books API.

## Recent Updates (Phase 3: Persistence & Robust Testing)

Implemented the following features to significantly improve UX, offline capabilities, and test reliability:

### 1. Visual & UI Improvements
*   **Glide Integration**: Added the Glide library to asynchronously load and cache book cover thumbnails from the Google Books API.
*   **Material Design**: Replaced legacy UI components with `MaterialCardView` and `LinearProgressIndicator` for a modern look and better feedback.
*   **RecyclerView Migration**: Migrated to `RecyclerView` for smooth scrolling and efficient list management.
*   **Search Interactivity**: Clicking on any book card opens the detailed Google Books info page in a browser.

### 2. Persistence & Architecture
*   **Room Database**: Implemented a local SQLite database using Room to manage "Favorite" books.
*   **Favorites Flow**: Users can now toggle books as favorites, and these selections persist across app restarts and orientation changes.
*   **View Binding**: Full adoption of View Binding for type-safe UI interactions.
*   **HTTPS Enforcement**: Improved security by automatically upgrading API image links to HTTPS.

### 3. Logic & Stability
*   **Orientation Handling**: Added support for device rotation, ensuring search results and favorite states are preserved when switching between Portrait and Landscape modes.
*   **Error Resilience**: Enhanced JSON parsing and API error handling to provide descriptive feedback during rate limiting or network failures.

## Testing

### Automated Test Infrastructure (Robot Framework)
The project now features a comprehensive automated testing suite using **Robot Framework** and **Appium**.

*   **Organized Test Suites**:
    1.  `01__smoke`: Basic launch and navigation verification.
    2.  `02__integration`: Deep verification of search API interactions and edge cases.
    3.  `03__system`: End-to-end user flows including Favorites management and Refresh.
    4.  `04__regression`: Verification of state persistence during device rotation.
    5.  `05__accessibility`: Content description and reachability checks.
    6.  `06__ui_verifications`: Detailed layout and component structure audits.

*   **Robust Keyword Library**:
    *   Enhanced `app_keywords.resource` with multi-stage search triggers (Button click, Enter key, and Keyboard hiding backups).
    *   Explicit UI transition checks (`Search Transition Started`) to ensure tests wait for network operations without brittle "Sleep" commands.
    *   Conditional logic to handle welcome screens and differing device orientations.

### How to Run Tests
1.  Ensure an **Appium Server** is running at `http://127.0.0.1:4723`.
2.  Connect an Android device or emulator (matching `DEVICE_NAME` in `app_keywords.resource`).
3.  Execute all suites in order using the provided PowerShell script:
    ```powershell
    ./tests/robot/run_suites.ps1
    ```
    *Alternatively, run a specific suite:*
    ```bash
    robot --outputdir reports/integration tests/robot/suites/02__integration
    ```

## How to Run App
1.  Open the project in Android Studio (Koala or newer).
2.  Add your Google Books API key to `local.properties` as `BOOKS_API_KEY`.
3.  Sync Gradle and run on a device with API 24 or higher.
