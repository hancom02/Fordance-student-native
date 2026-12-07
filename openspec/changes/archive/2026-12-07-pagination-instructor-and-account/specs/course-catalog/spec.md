# Spec Delta

## ADDED Requirements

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
