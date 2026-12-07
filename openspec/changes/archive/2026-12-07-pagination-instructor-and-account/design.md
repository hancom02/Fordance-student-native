# Design: Standardized Pagination, Instructor Profile, and Student Account Management

## Context

See [proposal.md](./proposal.md) for motivation and scope. Currently in `D:\Job\Project\FORDANCE-NATIVE`:
- **Backend (`backend/`)**: Express + TypeScript service using `@supabase/supabase-js` with `requireAuth` / `optionalAuth` middleware and `getSupabaseClient(req.token)` to pass the student's JWT for Supabase RLS. Catalog endpoints (`catalog.ts`) return unpaginated arrays capped at `.limit(50)`, and only support single-value `level`, `genre`, and `instructor_id` query parameters.
- **Android (`app/`)**: Kotlin 2.0 + Jetpack Compose + Hilt + Retrofit 2 + OkHttp 3 (`AuthInterceptor`) + Coil 2 + DataStore Preferences + `ContentSyncBus` (already defining `SessionJoinChanged`, `SessionFavoriteChanged`, and `ProfileUpdated`).
  - `CatalogRepositoryImpl` currently applies multi-selection filters in memory after receiving up to 50 rows.
  - `Screen.InstructorDetail` renders `PlaceholderDetailScreen` in `ForDanceNavGraph.kt`.
  - `ProfileScreen.kt` only displays a static icon, cached username/email, and a Sign Out button.
  - `MainScaffold.kt` routes all three Discover "See All" callbacks to `BottomTabDestination.CATALOG`.

## Goals / Non-Goals

**Goals:**
- Define a single, backward-clear pagination contract (`page`, `limit`, `pagination: { page, limit, total, hasMore }`) across all list endpoints in `backend/`.
- Integrate **AndroidX Paging 3** (`paging-runtime`, `paging-compose`) with reusable `PagingSource` and Compose footer/retry components so Change 7 (`room-paging` / `RemoteMediator`) can plug in cleanly later.
- Deliver end-to-end **Instructor Profile**, **Student Account Hub + Edit Profile with real Photo Picker & multipart avatar upload**, and dedicated paginated **Joined Sessions** & **Favourite Sessions** screens.
- Keep `UserPreferencesDataStore`, `AuthViewModel`, `DiscoverViewModel`, and saved session lists reactive and synchronized via `ContentSyncBus`.

**Non-Goals:**
- Local Room caching or `RemoteMediator` offline-first pagination (deferred to Change 7).
- Changing user email, password, or role from Edit Profile.
- Comments, replies, ratings, or payment flows (Changes 5 & 6).
- Cover photo upload (only profile avatar upload is in scope).

## Decisions

### 1. Standardized Backend Pagination Envelope & Server-Side Multi-Filter
- **Decision**: Introduce `backend/src/utils/pagination.ts` providing `parsePaginationParams(query, defaultLimit = 10, maxLimit = 50)` and `buildPaginationMeta(page, limit, total)`. All paginated endpoints return:
  ```json
  {
    "success": true,
    "data": [ ... ],
    "pagination": {
      "page": 1,
      "limit": 10,
      "total": 42,
      "hasMore": true
    }
  }
  ```
  Queries use Supabase `.select(..., { count: 'exact' }).range(from, to)` with deterministic ordering (e.g., `.order('created_at', { ascending: false }).order('id', { ascending: false })` on `sessions` and `users_sessions_joined`; `.order('id', { ascending: false })` on `classes`; `.order('name', { ascending: true }).order('id', { ascending: true })` on instructors; `.order('session_id', { ascending: false })` on `users_sessions_favourite`) so items never drift or duplicate between pages.
- **Multi-value filter support**: Update `/api/v1/catalog/sessions` and `/api/v1/catalog/classes` to split comma-separated `level`, `genre`, and `instructor_id` query parameters and apply `.in(...)` in PostgreSQL before slicing with `.range(from, to)`. Add `q` search to `/api/v1/catalog/instructors` via `.or('name.ilike.%q%,username.ilike.%q%')`.
- **Rationale**: In-memory filtering on Android breaks pagination totals and can produce empty pages while `hasMore` is true. Moving multi-select filtering to the server guarantees accurate `total` and `hasMore`.
- **Alternatives Considered**: Cursor-based pagination was considered, but 1-indexed `page`/`limit` matches PostgreSQL `range(from, to)`, keeps `total` count available for UI badges, and maps directly to `Int` keys in Paging 3 `PagingSource<Int, T>`.

### 2. Backend Route Design (Instructors & Users)
- **New `backend/src/routes/instructors.ts`** mounted at `/api/v1/instructors`:
  - `GET /:id`: Fetch instructor from `public.users` (`role = 'instructor'`) selecting `id, name, username, avatar_url, prize, introduce`, plus `sessions_count` and `classes_count` (via head count queries) so the UI can show counts on tabs. Return `404` if not found.
  - `GET /:id/sessions`: Paginated active sessions where `instructor_id = :id`.
  - `GET /:id/classes`: Paginated classes where `instructor_id = :id`.
- **New `backend/src/routes/users.ts`** mounted at `/api/v1/users` (all routes protected by `requireAuth`):
  - `GET /me`: Fetch full student record (`id, email, username, name, phone, avatar_url, prize, introduce, role`) from `public.users` via `getSupabaseClient(req.token)`.
  - `PATCH /me`: Whitelist-update `{ name, phone, prize, introduce, avatar_url }` (reject empty `name` with `400`; never accept `role`, `email`, or `id`) using `getSupabaseClient(req.token)` so Supabase RLS enforces `auth.uid() = id`. Return updated profile row.
  - `POST /me/avatar`: Accept `multipart/form-data` field `avatar` via `multer` (`memoryStorage()`, max `5MB`, MIME whitelist `image/jpeg`, `image/png`, `image/webp`). Upload buffer to Supabase Storage bucket `process.env.SUPABASE_IMAGE_BUCKET || 'images'` at `avatars/${userId}/avatar_${Date.now()}.${ext}`, obtain public URL via `storage.from(bucket).getPublicUrl(path)`, persist `avatar_url` to `public.users`, and return `{ success: true, data: { avatar_url } }`.
  - `GET /me/joined-sessions`: Paginated query on `users_sessions_joined` using PostgREST embedded inner join `select('created_at, session:sessions!inner(*)', { count: 'exact' }).eq('user_id', userId).order('created_at', { ascending: false }).range(from, to)` and flatten `row.session` into `data`.
  - `GET /me/favourite-sessions`: Paginated query on `users_sessions_favourite` using `select('session_id, session:sessions!inner(*)', { count: 'exact' }).eq('user_id', userId).neq('is_favourite', false).order('session_id', { ascending: false }).range(from, to)` and flatten `row.session` into `data`.
- **Discover feed update (`backend/src/routes/discover.ts`)**: Accept optional `limit` query param (default `10`, clamped `1..20`) and cap all 4 carousel arrays (`featured`, `joined`, `classes`, `favourites`) to `limit`.
- **Rationale**: PostgREST inner joins (`sessions!inner(*)`) keep filtering, ordering, `count: 'exact'`, and `.range()` atomic in one query, preventing short pages if an orphaned pivot row exists.

### 3. AndroidX Paging 3 Architecture
- **Dependencies**: Add `paging = "3.3.5"` with `androidx.paging:paging-runtime` and `androidx.paging:paging-compose` in `gradle/libs.versions.toml` and `app/build.gradle.kts`.
- **Network Models (`core/network/ApiResponse.kt`)**:
  - Add `@Serializable data class PaginationMeta(val page: Int, val limit: Int, val total: Int, val hasMore: Boolean)` and `@Serializable data class PaginatedApiResponse<T>(val success: Boolean, val data: List<T> = emptyList(), val pagination: PaginationMeta? = null, val message: String? = null)`.
- **Generic `PagePagingSource<T : Any>` (`core/paging/PagePagingSource.kt`)**:
  - Encapsulates 1-indexed page loading (`page = params.key ?: 1`), `prevKey = if (page == 1) null else page - 1`, `nextKey = if (hasMore) page + 1 else null`, and exception mapping into `LoadResult.Error`.
  - Standard `PagingConfig(pageSize = 10, prefetchDistance = 3, enablePlaceholders = false, initialLoadSize = 10)`.
- **Compose Integration (`core/components/PagingComponents.kt`)**:
  - Shared helpers rendering `LazyPagingItems<T>`:
    - `loadState.refresh is LoadState.Loading` → centered spinner (or pull-to-refresh indicator when refreshing non-empty list).
    - `loadState.refresh is LoadState.Error` → full-screen error state with Retry (`pagingItems.retry()`).
    - `loadState.refresh is LoadState.NotLoading && itemCount == 0` → empty state view.
    - `loadState.append is LoadState.Loading` → compact footer `CircularProgressIndicator`.
    - `loadState.append is LoadState.Error` → inline footer error row with Retry button (`pagingItems.retry()`).
- **Catalog Refactor (`features/catalog/`)**:
  - `CatalogViewModel` maintains `searchQueryFlow` (debounced 300ms) and `filterFlow`, combining them with `flatMapLatest` to produce `sessionsPagingFlow`, `classesPagingFlow`, and `instructorsPagingFlow`, each `.cachedIn(viewModelScope)`.
  - `CatalogRepository.getInstructors()` continues fetching `limit = 50` once to populate the instructor selector inside `FilterBottomSheet`.
- **Saved Sessions Sync (`features/saved_sessions/`)**:
  - `JoinedSessionsViewModel` and `FavouriteSessionsViewModel` expose `Flow<PagingData<Session>>` cached in `viewModelScope` and observe `ContentSyncBus.events` (`SessionJoinChanged` / `SessionFavoriteChanged`), emitting a `refreshSignal` (`Channel<Unit>`) collected in the screen's `LaunchedEffect` to call `pagingItems.refresh()`.
- **Rationale**: AndroidX Paging 3 provides built-in scroll-position preservation, request deduplication, retry semantics, and clean migration into `RemoteMediator` in Change 7. Using a refresh signal channel to call `pagingItems.refresh()` is idiomatic in Paging 3 Compose and avoids recreating `Pager` instances unnecessarily.

### 4. Real Device Photo Picking & Multipart Avatar Upload (Android)
- **Picker**: Use `rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia())` launched with `PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)`.
  - Works natively on Android 13+ (API 33+) and backports transparently via Google Play Services / system document picker on API 26–32 without requiring `READ_EXTERNAL_STORAGE` or `READ_MEDIA_IMAGES` runtime permissions.
- **Image Preparation (`features/profile/data/ImageUploadHelper.kt`)**:
  - On `Dispatchers.IO`, open `InputStream` from the picked `Uri` via `ContentResolver`.
  - Decode/re-encode oversized images (e.g., max dimension `1024px`, JPEG quality `85%`) so camera photos (often 6–12 MB) compress reliably below the backend 5 MB cap while preserving crisp avatar quality. Keep MIME type `image/jpeg` and pass as `MultipartBody.Part` (`"avatar"`).
- **Upload & State Propagation**:
  - `ForDanceApiService.uploadAvatar(@Part avatar: MultipartBody.Part): ApiResponse<AvatarUploadData>`.
  - While uploading, show an overlay progress indicator on the avatar preview and disable the Save button until upload finishes.
  - On successful upload or `PATCH /api/v1/users/me`, update `UserPreferencesDataStore` (extending `CachedUserSession` with `name` and `avatarUrl`) and emit `ContentSyncEvent.ProfileUpdated`.
  - `ProfileViewModel` (Account Hub) and `AuthViewModel` react to `UserPreferencesDataStore` / `ContentSyncEvent.ProfileUpdated` so the new avatar and display name immediately update in the Account Hub and survive app restarts.

### 5. Navigation & Screen Architecture
- **New Routes (`navigation/Screen.kt` & `ForDanceNavGraph.kt`)**:
  - `Screen.EditProfile` (`"edit_profile"`) → `EditProfileScreen`
  - `Screen.JoinedSessions` (`"joined_sessions"`) → `JoinedSessionsScreen`
  - `Screen.FavouriteSessions` (`"favourite_sessions"`) → `FavouriteSessionsScreen`
  - `Screen.InstructorDetail` (`"instructor_detail/{instructorId}"`) → replaces `PlaceholderDetailScreen` with `InstructorProfileScreen`
- **Wiring**:
  - `MainScaffold`: `onNavigateToSeeAllJoined` → `Screen.JoinedSessions`, `onNavigateToSeeAllFavourites` → `Screen.FavouriteSessions`, `onNavigateToEditProfile` → `Screen.EditProfile`.
  - `SessionDetailScreen` & `ClassDetailScreen`: add `onNavigateToInstructorDetail: (String) -> Unit` parameter, make `InstructorOverviewCard` clickable when `instructor != null`, and wire through `ForDanceNavGraph`.
- **Feature Module Structure**:
  - `features/instructor/` (`data/`, `di/`, `domain/`, `presentation/`)
  - `features/saved_sessions/` (`data/`, `di/`, `domain/`, `presentation/`)
  - `features/profile/` (expanded with `data/`, `di/`, `domain/`, `presentation/account/`, `presentation/edit/`)

## Risks / Trade-offs

- **[Supabase Storage `images` bucket lacking folder RLS policy]** → Uploads to `POST /api/v1/users/me/avatar` will fail with 400/403. *Mitigation*: Document `images/avatars/<userId>/` Storage RLS policies in Migration Plan and return descriptive backend error messages when storage upload fails.
- **[Supabase RLS blocking `PATCH public.users`]** → If `public.users` lacks an `UPDATE` policy for `auth.uid() = id`, profile saves will silently affect 0 rows or fail. *Mitigation*: Always use `.select().single()` on the Supabase update query so 0 updated rows throws an explicit error rather than falsely returning success, and verify/apply the RLS `UPDATE` policy during migration.
- **[Breaking change to `/api/v1/catalog/*` JSON shape]** → Existing `ForDanceApiService` expects `ApiResponse<List<...>>` without `pagination`. *Mitigation*: `PaginatedApiResponse<T>` is additive on JSON (still has `success` and `data`, plus `pagination`), and both backend and Android client live in the same monorepo and are updated together in this change.
- **[Paging 3 `collectAsLazyPagingItems()` inside tab switchers]** → Recreating `Pager` on tab switch causes flicker/reload. *Mitigation*: Keep each tab's `Flow<PagingData<*>>` cached in `ViewModel` (`cachedIn(viewModelScope)`) so switching between Sessions/Classes/Instructors retains loaded pages smoothly.

## Migration Plan

1. **Supabase Storage & RLS Setup** (run once in Supabase Dashboard / SQL Editor):
   - Use the existing public Storage bucket named `images` with folder prefix `avatars/`.
   - Ensure Storage policies on `storage.objects` allow `authenticated` users to `INSERT`/`UPDATE`/`DELETE` in `images` under `avatars/<auth.uid()>/` (`bucket_id = 'images' AND (storage.foldername(name))[1] = 'avatars' AND (storage.foldername(name))[2] = auth.uid()::text`) and allow public `SELECT` on `bucket_id = 'images'`.
   - Verify `public.users` has an `UPDATE` policy allowing authenticated users where `auth.uid() = id`.
2. **Backend Deployment**:
   - Install `multer` and `@types/multer` in `backend/`.
   - Build (`npm run build`) and run endpoint smoke tests covering paginated catalog, instructor profile, user profile GET/PATCH, avatar upload, joined sessions, and favourite sessions.
3. **Android Build & Verification**:
   - Sync Gradle with Paging 3 dependencies.
   - Verify `./gradlew testDebugUnitTest` and `./gradlew assembleDebug` pass cleanly.
4. **Rollback Strategy**:
   - Backend pagination metadata is strictly additive (`success` and `data` remain intact); new routes (`/instructors`, `/users`) do not interfere with existing routes, making rollback safe without database migrations.
