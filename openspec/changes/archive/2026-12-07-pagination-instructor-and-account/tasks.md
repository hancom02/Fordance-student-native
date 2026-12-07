# Tasks: Standardized Pagination, Instructor Profile, and Student Account Management

## 1. Dependencies & Backend Pagination Foundation

- [x] 1.1 Install `multer` and `@types/multer` in `backend/package.json` and verify `npm run build` succeeds cleanly.
- [x] 1.2 Add AndroidX Paging 3 dependencies (`androidx.paging:paging-runtime` and `androidx.paging:paging-compose`) to `gradle/libs.versions.toml` and `app/build.gradle.kts`, and verify Gradle configuration resolves cleanly.
- [x] 1.3 Create `backend/src/utils/pagination.ts` implementing `parsePaginationParams` (default `page=1`, `limit=10`, max `50`), `parseCsvParam`, and `buildPaginationMeta`, and verify boundary cases (`page=0`, `limit=999`, `total=0`, exact page boundary) via backend unit/smoke script.
- [x] 1.4 Update `backend/src/routes/catalog.ts` (`/sessions`, `/classes`, `/instructors`) to apply server-side `page`/`limit` pagination, deterministic ordering, server-side `q` search on instructors, and comma-separated multi-value `.in(...)` filtering for `level`, `genre`, and `instructor_id`, returning `{ success, data, pagination }`; verify via `GET /api/v1/catalog/*?page=1&limit=2` returning accurate `total` and `hasMore`.
- [x] 1.5 Update `backend/src/routes/discover.ts` to accept an optional `limit` query param (default `10`, clamped `1..20`) for carousel previews and verify `GET /api/v1/discover/feeds?limit=3` caps each section to at most 3 items.

## 2. Backend Instructor, Profile, Avatar Upload & Saved Sessions Endpoints

- [x] 2.1 Create `backend/src/routes/instructors.ts` implementing `GET /api/v1/instructors/:id` (with `sessions_count` and `classes_count`), `GET /api/v1/instructors/:id/sessions`, and `GET /api/v1/instructors/:id/classes` (both paginated), mount at `/api/v1/instructors` in `backend/src/server.ts`, and verify valid ID returns profile + paginated lists while unknown ID returns `404`.
- [x] 2.2 Create `backend/src/routes/users.ts` implementing `GET /api/v1/users/me` and `PATCH /api/v1/users/me` (protected by `requireAuth`, whitelisting `name`, `phone`, `prize`, `introduce`, `avatar_url`, rejecting empty `name` with `400`, using `getSupabaseClient(req.token)` + `.select().single()`), mount at `/api/v1/users` in `backend/src/server.ts`, and verify GET/PATCH persistence against Supabase.
- [x] 2.3 Add `POST /api/v1/users/me/avatar` in `backend/src/routes/users.ts` using `multer` memory storage (5 MB limit, `image/jpeg|png|webp` validation) uploading to Supabase Storage bucket `images` (`SUPABASE_IMAGE_BUCKET`) at `avatars/<userId>/avatar_<timestamp>.<ext>` and updating `public.users.avatar_url`, document the required `images` bucket RLS SQL in `backend/README.md` or `docs/`, and verify valid image upload returns a working public URL while invalid MIME/oversized payload returns `400`/`413`.
- [x] 2.4 Add paginated `GET /api/v1/users/me/joined-sessions` and `GET /api/v1/users/me/favourite-sessions` in `backend/src/routes/users.ts` using PostgREST inner joins with exact count and deterministic ordering, and update `backend/scripts/test-endpoints.js` to verify all new & paginated endpoints pass end-to-end.

## 3. Android Core Paging 3 & Network Layer

- [x] 3.1 Add `PaginationMeta` and `PaginatedApiResponse<T>` to `core/network/ApiResponse.kt`, update `ForDanceApiService.kt` with paginated catalog signatures and new instructor, user profile, multipart avatar upload, joined-sessions, and favourite-sessions endpoints, and verify compilation.
- [x] 3.2 Extend `UserDto`, `StudentUser`, `InstructorDto`, `Instructor`, and `ModelMappers.kt` with profile fields (`name`, `phone`, `prize`, `introduce`, `avatarUrl`) and `InstructorDetailDto` / `InstructorDetail` models, and extend `UserPreferencesDataStore` (`CachedUserSession`) to persist `name` and `avatarUrl`; verify existing auth tests still compile and pass.
- [x] 3.3 Create `core/paging/PagePagingSource.kt` implementing generic 1-indexed Paging 3 `PagingSource<Int, T>` with unit tests verifying page 1 load (`prevKey=null`, `nextKey=2`), last page (`nextKey=null`), and error wrapping into `LoadResult.Error`.
- [x] 3.4 Create reusable Compose pagination UI components in `core/components/PagingComponents.kt` (`PagingFooterItem`, `PagingErrorState`, `PagingEmptyState`) handling initial load, append loading, append error retry, and empty state cleanly.

## 4. Android Catalog Migration to Paging 3

- [x] 4.1 Update `CatalogRepository` and `CatalogRepositoryImpl` to expose `Flow<PagingData<Session>>`, `Flow<PagingData<DanceClass>>`, and `Flow<PagingData<Instructor>>` backed by `PagePagingSource` passing comma-separated filter query params (`level`, `genre`, `instructor_id`), keeping `getInstructors()` for filter sheet options; add unit tests for comma-separated filter serialization.
- [x] 4.2 Refactor `CatalogViewModel` and `CatalogScreen` to collect `LazyPagingItems` per tab (`cachedIn(viewModelScope)`), resetting to page 1 on debounced query/filter changes and rendering `PagingFooterItem` / error retry / empty state; verify `./gradlew testDebugUnitTest` passes.

## 5. Android Instructor Profile Feature

- [x] 5.1 Implement `features/instructor/` data & domain layers (`InstructorRepository`, `InstructorRepositoryImpl`, `InstructorModule`, `GetInstructorDetailUseCase`, `GetInstructorSessionsPagingUseCase`, `GetInstructorClassesPagingUseCase`) and verify Hilt binding compiles cleanly.
- [x] 5.2 Implement `InstructorProfileViewModel`, `InstructorProfileUiState`, and `InstructorProfileScreen` displaying avatar, display name, optional bio (`introduce`), optional prizes (`prize`), and switchable Sessions / Classes tabs backed by `LazyPagingItems` with unit tests for ViewModel loading and error states.
- [x] 5.3 Replace `PlaceholderDetailScreen` at `Screen.InstructorDetail` in `ForDanceNavGraph.kt` with `InstructorProfileScreen`, and make `InstructorOverviewCard` in `SessionDetailScreen` and `ClassDetailScreen` clickable to navigate to `Screen.InstructorDetail`; verify navigation from Catalog, Session Detail, and Class Detail.

## 6. Android Student Account Hub & Edit Profile with Photo Picker

- [x] 6.1 Implement `features/profile/` data & domain layers (`ProfileRepository`, `ProfileRepositoryImpl`, `ProfileModule`, `ImageUploadHelper`, `GetMyProfileUseCase`, `UpdateMyProfileUseCase`, `UploadAvatarUseCase`) that read & compress picked device images (`ContentResolver` → max 1024px JPEG), upload via Retrofit `@Multipart`, update `UserPreferencesDataStore`, and emit `ContentSyncEvent.ProfileUpdated`; add unit tests for profile update validation and `ContentSyncBus` emission.
- [x] 6.2 Upgrade `ProfileScreen.kt` (with `ProfileViewModel`) into the full **Account Hub** displaying current student avatar (via Coil with fallback), display name, email, and menu entries for **Edit Profile**, **Joined Sessions**, **Favourite Sessions**, and **Sign Out**, reacting to `ContentSyncEvent.ProfileUpdated` and `UserPreferencesDataStore`.
- [x] 6.3 Implement `EditProfileViewModel` and `EditProfileScreen` featuring editable fields (`name`, `phone`, `prize`, `introduce`), read-only `email`, native Android Photo Picker (`ActivityResultContracts.PickVisualMedia`) with live preview and upload spinner, inline validation for empty `name`, and save/error snackbar feedback; add unit tests for `EditProfileViewModel` validation and save flows.

## 7. Android Dedicated Joined Sessions & Favourite Sessions Screens

- [x] 7.1 Implement `features/saved_sessions/` data & domain layers (`SavedSessionsRepository`, `SavedSessionsRepositoryImpl`, `SavedSessionsModule`, `GetJoinedSessionsPagingUseCase`, `GetFavouriteSessionsPagingUseCase`) backed by `PagePagingSource`.
- [x] 7.2 Implement `JoinedSessionsViewModel`, `JoinedSessionsScreen`, `FavouriteSessionsViewModel`, and `FavouriteSessionsScreen` using Paging 3 `LazyPagingItems`, `PullToRefreshBox`, `PagingFooterItem` / empty / error states, and `ContentSyncBus` observation (`SessionJoinChanged` / `SessionFavoriteChanged`) triggering `pagingItems.refresh()`; add unit tests verifying sync event refresh emission.
- [x] 7.3 Register `Screen.EditProfile`, `Screen.JoinedSessions`, and `Screen.FavouriteSessions` in `Screen.kt` and `ForDanceNavGraph.kt`, and update `MainScaffold.kt` so Discover's "See All" buttons (Joined & Favourites) and Account Hub menu items navigate directly to their dedicated screens.

## 8. End-to-End Verification & Build Check

- [x] 8.1 Run backend build (`npm run build`) and endpoint verification script (`npm run test:endpoints`) in `backend/` and confirm all paginated and new endpoints pass.
- [x] 8.2 Run Android unit test suite (`./gradlew testDebugUnitTest`) and debug build (`./gradlew assembleDebug`) in `D:\Job\Project\FORDANCE-NATIVE` and confirm zero compile or test failures.
- [x] 8.3 Perform manual walkthrough on emulator/device: infinite scroll & multi-filter pagination in Catalog, Instructor Profile from Catalog/Detail screens, Discover "See All" → Joined/Favourite Sessions with sync after unjoin/unbookmark, and Edit Profile + real Photo Picker avatar upload persisting across app restart.

## Workflow follow-up

- Archive the `pagination-instructor-and-account` change in `D:\Job\Project\FORDANCE-NATIVE` after implementation and verification are complete.
- Update `docs/ROADMAP.md` to mark Change 4 as completed.
