# instructor-profile Specification

## Purpose

Enables students to view a public instructor profile displaying the instructor's avatar, biography, awards/prizes, and paginated catalogs of dance sessions and classes taught by that instructor.

## Requirements

### Requirement: Instructor Profile Display
The system SHALL retrieve and display an instructor's public profile including display name, avatar image, biography (`introduce`), and awards or prizes (`prize`), gracefully hiding empty optional fields.

#### Scenario: Successful instructor profile load
- **WHEN** a student opens an instructor profile with a valid instructor ID
- **THEN** the system displays the instructor's avatar, display name, biography, and awards sections alongside tabs for their sessions and classes

#### Scenario: Instructor has empty bio or prizes
- **WHEN** an instructor profile has no biography or no prizes recorded
- **THEN** the system renders the profile without displaying blank placeholder blocks for missing fields

#### Scenario: Instructor not found or network failure
- **WHEN** the requested instructor ID does not exist or a network error occurs
- **THEN** the system displays an informative error state with a retry button

### Requirement: Paginated Instructor Sessions and Classes
The system SHALL display the instructor's published dance sessions and dance classes in separate switchable tabs with incremental pagination and navigation to item details.

#### Scenario: Browse instructor sessions and classes
- **WHEN** the student views the instructor's Sessions or Classes tab
- **THEN** the system loads items page by page and navigates to the corresponding Session Detail or Class Detail screen when an item is tapped

#### Scenario: Load additional pages on scroll
- **WHEN** the student scrolls near the end of an instructor's session or class list and more pages are available
- **THEN** the system fetches and appends the next page while showing a footer loading indicator

#### Scenario: Instructor has no published content in a tab
- **WHEN** the instructor has zero sessions or zero classes in the active tab
- **THEN** the system displays a clear empty-state message for that tab

### Requirement: Entry Points to Instructor Profile
The system SHALL allow students to navigate to an instructor's profile from the Catalog instructors tab, from a Session Detail screen's instructor card, and from a Class Detail screen's instructor card.

#### Scenario: Navigate from catalog or detail screen
- **WHEN** a student taps an instructor card in the Catalog, Session Detail, or Class Detail screen
- **THEN** the system opens the Instructor Profile screen for that instructor's ID
