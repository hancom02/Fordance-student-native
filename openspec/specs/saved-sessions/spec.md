# saved-sessions Specification

## Purpose

Provides dedicated, paginated views for authenticated students to browse and manage their Joined Sessions and Favourite Sessions with pull-to-refresh and real-time cross-screen synchronization.

## Requirements

### Requirement: Paginated Joined Sessions Screen
The system SHALL provide a dedicated Joined Sessions screen that retrieves and displays the authenticated student's enrolled dance sessions page by page, ordered by most recently joined.

#### Scenario: Load joined sessions with pagination
- **WHEN** an authenticated student opens the Joined Sessions screen
- **THEN** the system fetches the first page of joined sessions and loads subsequent pages incrementally as the student scrolls toward the bottom

#### Scenario: Empty joined sessions list
- **WHEN** the student has not joined any sessions
- **THEN** the system displays an informative empty state explaining that no sessions have been joined yet

#### Scenario: Open session detail from joined list
- **WHEN** the student taps a session card on the Joined Sessions screen
- **THEN** the system navigates to that session's detail screen

### Requirement: Paginated Favourite Sessions Screen
The system SHALL provide a dedicated Favourite Sessions screen that retrieves and displays the authenticated student's bookmarked dance sessions page by page.

#### Scenario: Load favourite sessions with pagination
- **WHEN** an authenticated student opens the Favourite Sessions screen
- **THEN** the system fetches the first page of favourite sessions and loads subsequent pages incrementally as the student scrolls toward the bottom

#### Scenario: Empty favourite sessions list
- **WHEN** the student has no bookmarked sessions
- **THEN** the system displays an informative empty state explaining that no favourite sessions have been saved yet

### Requirement: Pull-to-Refresh, Pagination Error Recovery, and State Synchronization
The system SHALL support pull-to-refresh, inline retry on initial or append load failures, and automatic list refresh whenever join or favourite status changes on another screen.

#### Scenario: Pull to refresh saved sessions
- **WHEN** the student performs a pull-to-refresh gesture on Joined Sessions or Favourite Sessions
- **THEN** the system reloads the list from page 1 and displays fresh data from the backend

#### Scenario: Retry failed page append
- **WHEN** loading a subsequent page fails due to a network error
- **THEN** the system retains already loaded items and displays a footer error banner with a Retry action that re-requests the failed page

#### Scenario: Synchronize after mutation on Session Detail
- **WHEN** the student opens a session from Joined Sessions or Favourite Sessions, toggles its join or favourite status, and navigates back
- **THEN** the corresponding saved sessions list automatically refreshes to reflect the updated membership
