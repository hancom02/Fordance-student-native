# FOR DANCE Native Android — Project Roadmap

## Completed Changes (Archived in OpenSpec)

- **Change 1 — `setup-android-base-and-auth`**: Base architecture (Kotlin, Jetpack Compose, Hilt DI, Clean Architecture, DataStore), Splash, Login, Register.
- **Change 2 — `feature-discover-and-home`**: Bottom Navigation (`MainScaffold`), Discover Feed (4 carousels, pull-to-refresh), Course Catalog (Sessions / Classes / Instructors + Search + Multi-criteria Filter), basic Profile tab.
- **Change 3 — `rest-api-and-detail-screens`**: Node.js/Express REST API (`backend/`), Retrofit 2 + OkHttp 3 + `AuthInterceptor`, `SessionDetailScreen` (Media3 ExoPlayer, Join/Unjoin, Bookmark), `ClassDetailScreen` (curriculum syllabus).
- **Phase A — Quick Fixes & Core Stability (Completed)**:
  - **Auto-sync Discover & List States (#2)**: Introduced `ContentSyncBus` (`MutableSharedFlow`) with Domain Events emitted strictly from Domain UseCases (`ToggleJoinSessionUseCase`, `ToggleFavoriteSessionUseCase`) keeping `DetailRepositoryImpl` pure; `DiscoverViewModel` observes events to refresh silently.
  - **Display `what_prepare` in `ClassDetailScreen` (#4)**: Rendered the `"Hành trang cần chuẩn bị"` section.
  - **Video Playback Fix (#5)**: Migrated all `sessions.video_url` to self-hosted Supabase Storage `videos` bucket (HTTP 200 + `Accept-Ranges: bytes`) and hardened `VideoPlayer.kt` with thumbnail/play overlay, `AndroidView.update`, and `onPlayerError` retry UI.

---

## Upcoming Plan

### Change 4 — `pagination-instructor-and-account`
1. **Standardized Backend & Android Pagination (#3)**:
   - Add pagination query params (`page`, `limit`) and response pagination metadata (`page`, `limit`, `total`, `hasMore`) across list endpoints (`/catalog/sessions`, `/catalog/classes`, `/catalog/instructors`, `/discover/feeds`, and upcoming lists).
   - Implement lazy loading / infinite scroll (`LazyColumn` load-more or AndroidX Paging 3) on Android.
2. **Instructor Profile Screen**:
   - Replace `PlaceholderDetailScreen` in `ForDanceNavGraph.kt`.
   - Show instructor avatar, bio (`introduce`), prizes (`prize`), and their Sessions & Classes.
3. **Account Settings & Edit Profile Screen**:
   - Upgrade Profile tab into full Account menu (Edit Profile, Joined Sessions, Favourite Sessions, Sign Out).
   - Implement Edit Profile (`name`, `phone`, `prize`, `introduce`, `avatar_url`).
4. **Dedicated Joined Sessions & Favourite Sessions Screens**:
   - Wire Discover "See All" buttons and Account menu items to dedicated paginated screens instead of redirecting to Catalog.

### Change 5 — `session-community-and-rating`
1. **Session Comments & Replies (Community)**:
   - REST API `GET/POST/DELETE /api/v1/sessions/:id/comments` backed by `public.comments` (nested `parent_comment_id`, optional image attachment).
   - Compose Community screen accessible from `SessionDetailScreen`.
2. **Session Rating & Reviews**:
   - Display average star rating on `SessionDetailScreen`.
   - Rate (1–5 stars) & write/edit reviews backed by `users_sessions_reviews`.

### Change 6 — `learning-progress-and-payment`
1. **Mock Payment Integration (#6)**:
   - Integrate sandbox/mock payment flow (e.g., MoMo Sandbox or simulated checkout) for paid sessions (`price > 0`), recording transactions in `payments` and `users_sessions_payment` and unlocking paid content.
2. **Video Watch Progress & Practice Video Submission**:
   - Track ExoPlayer `last_watch_time`, `longest_watch_time`, `progress` (%) in `users_sessions_joined` and resume playback.
   - Allow uploading student practice video (`result_video_url`) and viewing instructor evaluation (`teacher_feedback` / `instructors_students_evaluation`).
3. **Persistent Class Enrollment**:
   - Connect `ClassDetailScreen` enroll button to backend API (`EnrollClassUseCase`) to persist enrollment.

### Change 7 — `offline-first-room-and-workmanager` (Room DB + Offline Sync)
1. **Room Local Database (Single Source of Truth — SSOT)**:
   - Add AndroidX Room (`room-runtime`, `room-ktx`, `room-compiler` via KSP, `room-paging`).
   - Define local entities & DAOs (`SessionEntity`, `ClassEntity`, `InstructorEntity`, `PendingActionEntity`) with reactive `Flow` queries so Discover, Catalog, Detail, Joined, and Favourite screens render cached data immediately even with zero internet connectivity.
   - Replace `ContentSyncBus` reload triggers with Room `InvalidationTracker` reactive flows where applicable.
2. **Offline Write Queue & Background Sync (`WorkManager`)**:
   - Queue offline mutations (Bookmark, Join/Unjoin, Watch Progress, Comments/Reviews) into `pending_actions` with coalescing (deduplicating rapid toggles by `(entity_type, entity_id)`) and `client_request_id` (UUID) for idempotency.
   - Schedule `CoroutineWorker` via `WorkManager` (`NetworkType.CONNECTED`) with exponential backoff + max retry limit.
   - Error reconciliation: transient errors (`5xx`/timeout) retry; permanent errors (`4xx`) rollback lightweight toggles (Bookmark/Join) to server state or mark user-authored drafts (Comments/Reviews) as `FAILED` with manual retry UI.
3. **Offline Connectivity Indicator**:
   - Add `ConnectivityManager` network observer banner so students clearly know when they are browsing cached offline data or have pending actions awaiting sync.

### Phase B — Final Polish & Portfolio Readiness
1. **UI/UX Visual Redesign (#1)**:
   - Unified Material 3 polish across all completed screens (typography, color hierarchy, spacing, card styling, shimmer skeletons, empty states).
2. **Deployment & Repo Cleanup**:
   - Deploy `backend/` to cloud hosting (Render / Railway) with HTTPS.
   - Remove unused files (`HomePlaceholderScreen.kt`, redundant SQL dumps) and write portfolio-ready `README.md` with architecture diagrams and screenshots.
