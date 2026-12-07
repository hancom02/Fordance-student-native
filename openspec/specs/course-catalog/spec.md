# course-catalog Specification

## Purpose
Enables dance students to search, filter, and browse sessions, classes, and instructors with multi-criteria filtering across levels, genres, and teachers.

## Requirements

### Requirement: Tabbed Catalog Navigation
The system SHALL provide three distinct catalog tabs: SESSIONS, CLASSES, and INSTRUCTORS to categorize browsable content.

#### Scenario: Switching tabs
- **WHEN** the student selects a catalog tab (e.g., CLASSES)
- **THEN** the system switches the active view to display items corresponding to that category

### Requirement: Search Query Input
The system SHALL support keyword search filtering by session name on SESSIONS, class name on CLASSES, and instructor name on INSTRUCTORS.

#### Scenario: Search query entered
- **WHEN** the student enters text into the catalog search bar
- **THEN** the system filters items in the active tab matching the entered text query

### Requirement: Multi-Criteria Filter Sheet
The system SHALL provide a modal filter bottom sheet allowing multi-selection of dance levels, genres, and instructors to filter sessions and classes.

#### Scenario: Applying level and genre filters
- **WHEN** the student selects specific levels and genres in the filter sheet and applies them
- **THEN** the catalog list updates to only show sessions or classes that match the selected filter criteria

#### Scenario: Resetting filters
- **WHEN** the student clears all applied filter criteria
- **THEN** the catalog list displays all available items without filter constraints

### Requirement: Empty and Error Catalog States
The system SHALL display an informative empty state when no items match search or filter criteria, and an error state with retry on network failure.

#### Scenario: No matching results
- **WHEN** a search or filter yields zero results
- **THEN** the system displays a clear message informing the student that no matching items were found

#### Scenario: Network error during catalog fetch
- **WHEN** a network error occurs while fetching catalog items
- **THEN** the system displays an error banner with a retry button

### Requirement: Paginated Catalog Browsing
The system SHALL paginate catalog queries for SESSIONS, CLASSES, and INSTRUCTORS using 1-indexed `page` and `limit` parameters with standardized pagination metadata (`page`, `limit`, `total`, `hasMore`), loading additional pages incrementally as the student scrolls.

#### Scenario: Load initial page and append next page
- **WHEN** the student opens any catalog tab and scrolls near the end of the loaded items while `hasMore` is true
- **THEN** the system requests the next page from the backend, displays a bottom loading indicator while fetching, and appends the new items without resetting scroll position

#### Scenario: Reach end of paginated list
- **WHEN** the backend returns `hasMore: false`
- **THEN** the system stops requesting further pages for the current query and filter state

#### Scenario: Append page fails due to network error
- **WHEN** fetching a subsequent page fails after page 1 has already loaded
- **THEN** the system keeps the loaded items visible and displays an inline footer error with a Retry button

### Requirement: Server-Side Multi-Criteria Filtering with Pagination
The system SHALL apply text search (`q`) and multi-selection filter parameters (`level`, `genre`, `instructor_id`) on the server before computing pagination slices and totals, and reset pagination to page 1 whenever the active tab, search query, or filter changes.

#### Scenario: Apply multi-select filters across paginated results
- **WHEN** the student selects multiple dance levels, genres, or instructors in the filter sheet and applies them
- **THEN** the backend filters the full dataset matching all active criteria, returns page 1 with accurate `total` and `hasMore` metadata, and subsequent pages continue matching the same criteria

#### Scenario: Search query resets pagination
- **WHEN** the student changes the search input text after scrolling to page 2 or beyond
- **THEN** the system resets the list to page 1 for the new query
