# Spec Delta

## MODIFIED Requirements

### Requirement: Joined Sessions Section
The system SHALL display a bounded preview carousel of sessions that the authenticated student has previously joined, ordered by recent activity, with a "See All" button that navigates to the dedicated Joined Sessions screen.

#### Scenario: Student with joined sessions
- **GIVEN** the student is logged in and has joined dance sessions
- **WHEN** the Discover feed is loaded
- **THEN** the system displays a horizontal carousel of joined sessions with thumbnail, session title, and level badge

#### Scenario: Student with no joined sessions
- **GIVEN** the student has not joined any sessions
- **WHEN** the Discover feed is loaded
- **THEN** the system displays a placeholder message indicating no sessions have been joined yet

#### Scenario: Navigate to dedicated Joined Sessions screen
- **WHEN** the student taps "See All" on the Joined Sessions section in Discover
- **THEN** the system navigates directly to the dedicated paginated Joined Sessions screen

### Requirement: Favourite Sessions Section
The system SHALL display a bounded preview carousel of sessions that the authenticated student has marked as favorites, with a "See All" button that navigates to the dedicated Favourite Sessions screen.

#### Scenario: View favorite sessions
- **GIVEN** the student is logged in and has favorited sessions
- **WHEN** the Discover feed is loaded
- **THEN** the system displays a horizontal list of favorite session cards

#### Scenario: Navigate to dedicated Favourite Sessions screen
- **WHEN** the student taps "See All" on the Favourite Sessions section in Discover
- **THEN** the system navigates directly to the dedicated paginated Favourite Sessions screen
