# Proposal: Standardized Pagination, Instructor Profile, and Student Account Management

## Why

Following the RESTful API migration and Session/Class Detail screens completed in Change 3, the FOR DANCE Android app still loads fixed unpaginated batches of up to 50 items, routes Instructor cards to a temporary placeholder screen, redirects Discover's "See All" actions for Joined and Favourite sessions back to the generic Catalog tab, and exposes only a minimal sign-out screen on the Profile tab. To deliver a complete, scalable student experience and prepare the data layer for Room + `room-paging` in Change 7, we need standardized backend pagination paired with **AndroidX Paging 3**, a full **Instructor Profile** screen, a complete **Account & Edit Profile** experience with real device photo upload, and dedicated paginated **Joined Sessions** and **Favourite Sessions** screens.

## What Changes

- **Standardized Backend & AndroidX Paging 3 Pagination**:
  - **BREAKING (API response shape extension)**: Standardize paginated list endpoints in `backend/` to accept `page` (1-indexed, default `1`) and `limit` (default `10`, max `50`) query parameters and return a consistent `pagination` metadata object (`{ page, limit, total, hasMore }`) alongside `data`.
  - Upgrade `/api/v1/catalog/sessions`, `/api/v1/catalog/classes`, and `/api/v1/catalog/instructors` to support server-side pagination, search (`q`), and comma-separated multi-value filtering (`level`, `genre`, `instructor_id`) so multi-criteria filters paginate accurately without client-side truncation.
  - Support optional `limit` query parameter on `/api/v1/discover/feeds` for carousel preview sizing.
  - Integrate **AndroidX Paging 3** (`paging-runtime`, `paging-compose`) with reusable `PagingSource` implementations, `cachedIn(viewModelScope)`, and Compose `LazyPagingItems` handling initial load, append loading footer, append error retry, and pull-to-refresh.
- **Instructor Profile Screen**:
  - Add backend endpoints `GET /api/v1/instructors/:id`, `GET /api/v1/instructors/:id/sessions` (paginated), and `GET /api/v1/instructors/:id/classes` (paginated).
  - Replace `PlaceholderDetailScreen` at `Screen.InstructorDetail` in `ForDanceNavGraph.kt` with a full `InstructorProfileScreen` displaying avatar, name, bio (`introduce`), prizes (`prize`), and tabbed paginated lists of the instructor's Sessions and Classes.
  - Make `InstructorOverviewCard` in `SessionDetailScreen` and `ClassDetailScreen` clickable to navigate directly to `InstructorProfileScreen`.
- **Student Account Menu & Edit Profile with Device Photo Upload**:
  - Add backend endpoints `GET /api/v1/users/me`, `PATCH /api/v1/users/me` (update `name`, `phone`, `prize`, `introduce`, `avatar_url`), and `POST /api/v1/users/me/avatar` (multipart image upload via `multer` to Supabase Storage public `images` bucket under `avatars/<userId>/` with MIME/size validation).
  - Upgrade the Profile bottom tab (`ProfileScreen.kt`) into a full **Account Menu** showing student avatar, display name, email, and menu entries for **Edit Profile**, **Joined Sessions**, **Favourite Sessions**, and **Sign Out**.
  - Build `EditProfileScreen` allowing students to pick a real image from their device using the native **Android Photo Picker** (`ActivityResultContracts.PickVisualMedia`), preview and upload it via Retrofit `@Multipart`, edit profile fields (`name`, `phone`, `prize`, `introduce`) while keeping `email` read-only, persist updated user info to `UserPreferencesDataStore`, and emit `ContentSyncEvent.ProfileUpdated`.
- **Dedicated Joined Sessions & Favourite Sessions Screens**:
  - Add backend paginated endpoints `GET /api/v1/users/me/joined-sessions` and `GET /api/v1/users/me/favourite-sessions`.
  - Build dedicated `JoinedSessionsScreen` and `FavouriteSessionsScreen` powered by AndroidX Paging 3, supporting pull-to-refresh, empty/error states, navigation to `SessionDetailScreen`, and reactive refresh via `ContentSyncBus` when a student joins/unjoins or bookmarks/unbookmarks a session.
  - Wire Discover's **"See All"** buttons for Joined Sessions and Favourite Sessions (as well as Account Menu entries) directly to these dedicated screens instead of redirecting to the Catalog tab.

## Capabilities

### New Capabilities
- `instructor-profile`: Public instructor profile view presenting instructor identity, bio, awards/prizes, and paginated tabs of sessions and classes taught by the instructor, reachable from Catalog, Session Detail, and Class Detail.
- `student-account`: Student account hub and profile management enabling navigation to saved collections, viewing and editing student profile attributes (`name`, `phone`, `prize`, `introduce`), picking and uploading a real device avatar image to remote storage, and signing out.
- `saved-sessions`: Dedicated paginated screens for browsing and managing the authenticated student's Joined Sessions and Favourite Sessions with pull-to-refresh, empty/error states, and cross-screen state synchronization.

### Modified Capabilities
- `course-catalog`: Adds server-side paginated querying (including multi-value filter params) and AndroidX Paging 3 infinite scrolling with initial, append-loading, and append-error retry states across `SESSIONS`, `CLASSES`, and `INSTRUCTORS` tabs.
- `discover`: Routes "See All" actions for Joined Sessions and Favourite Sessions to their dedicated paginated screens rather than switching to the Catalog tab, and supports configurable preview limits on the Discover feed endpoint.

## Impact

- **Backend (`D:\Job\Project\FORDANCE-NATIVE\backend`)**:
  - Adds `multer` + `@types/multer` dependency for multipart avatar uploads.
  - Adds new route modules `src/routes/instructors.ts` and `src/routes/users.ts`, shared pagination helper `src/utils/pagination.ts`, and updates `src/routes/catalog.ts`, `src/routes/discover.ts`, and `src/server.ts`.
  - Uses the existing public Supabase Storage bucket `images` (folder prefix `avatars/<userId>/`) with authenticated folder-scoped upload / public read policies (no PostgreSQL schema changes; uses existing `public.users`, `sessions`, `classes`, `users_sessions_joined`, `users_sessions_favourite` tables).
- **Android App (`D:\Job\Project\FORDANCE-NATIVE\app`)**:
  - Adds `androidx.paging:paging-runtime` and `androidx.paging:paging-compose` in `gradle/libs.versions.toml` and `app/build.gradle.kts`.
  - Extends `ApiResponse<T>` / introduces `PaginationMeta` and `PaginatedApiResponse<T>` in `core/network/`.
  - Extends `ForDanceApiService`, `UserDto`, `StudentUser`, `InstructorDto`, `Instructor`, and `UserPreferencesDataStore` (to cache `name` and `avatarUrl`).
  - Adds new feature packages `features/instructor/` and `features/saved_sessions/`, expands `features/profile/` (data/domain/presentation + Hilt module), and updates `features/catalog/`, `navigation/Screen.kt`, `MainScaffold.kt`, `ForDanceNavGraph.kt`, `SessionDetailScreen.kt`, and `ClassDetailScreen.kt`.
