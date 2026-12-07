# student-account Specification

## Purpose

Provides authenticated students with an account management hub to access saved session collections, view and edit their profile information, upload a profile avatar image from their device, and sign out.

## Requirements

### Requirement: Student Account Menu Hub
The system SHALL present the Profile tab as an Account Hub showing the authenticated student's avatar, display name, and email, along with navigation options for Edit Profile, Joined Sessions, Favourite Sessions, and Sign Out.

#### Scenario: Render authenticated account hub
- **WHEN** an authenticated student opens the Profile tab
- **THEN** the system displays their current avatar (or initials/icon fallback), display name, email, and actionable menu rows for Edit Profile, Joined Sessions, Favourite Sessions, and Sign Out

#### Scenario: Navigate from account hub menu
- **WHEN** the student taps Edit Profile, Joined Sessions, or Favourite Sessions
- **THEN** the system navigates to the corresponding dedicated screen

#### Scenario: Sign out from account hub
- **WHEN** the student taps Sign Out
- **THEN** the system clears the persisted session and navigates to the Login screen

### Requirement: View and Edit Student Profile
The system SHALL allow authenticated students to view and update their display name (`name`), phone number (`phone`), prizes (`prize`), and bio (`introduce`) while keeping their email address read-only.

#### Scenario: Load current student profile
- **WHEN** the student opens the Edit Profile screen
- **THEN** the system loads the latest student profile from the server and populates editable inputs for name, phone, prize, and introduce alongside a read-only email field

#### Scenario: Save valid profile updates
- **WHEN** the student edits one or more profile fields and submits the Save action
- **THEN** the system persists the changes via the backend API, updates cached local session info, shows a confirmation message, and reflects the updated name and avatar in the Account Hub immediately

#### Scenario: Validation error on empty display name
- **WHEN** the student clears their display name and attempts to save
- **THEN** the system blocks submission and displays an inline validation message

#### Scenario: Save failure due to network or server error
- **WHEN** the profile update request fails
- **THEN** the system preserves the student's unsaved form inputs and displays an actionable error message

### Requirement: Device Image Selection and Avatar Upload
The system SHALL allow students to pick an image from their device photo library, preview the selected photo, and upload it as their profile avatar with file type and size validation.

#### Scenario: Pick and upload a valid avatar image
- **WHEN** the student taps the avatar edit button, selects a supported image (JPEG, PNG, or WebP within the maximum allowed file size) from their device, and confirms
- **THEN** the system uploads the image to remote storage, updates the student's `avatar_url`, displays the new avatar in Edit Profile and the Account Hub, and persists the new avatar across app restarts

#### Scenario: Cancel photo picker
- **WHEN** the student opens the device photo picker and dismisses it without choosing an image
- **THEN** the system keeps the existing avatar unchanged without showing an error

#### Scenario: Reject invalid or oversized avatar file
- **WHEN** the student uploads an unsupported file type or a file exceeding the size limit (5 MB)
- **THEN** the backend rejects the upload with a client error (`400` or `413`) and the app displays a clear error message while retaining the previous avatar
