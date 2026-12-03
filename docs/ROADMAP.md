# FOR DANCE Native Android — Project Roadmap

## Completed Changes (Archived in OpenSpec)

- **Change 1 — `setup-android-base-and-auth`**: Base architecture (Kotlin, Jetpack Compose, Hilt DI, Clean Architecture, DataStore), Splash, Login, Register.
- **Change 2 — `feature-discover-and-home`**: Bottom Navigation (`MainScaffold`), Discover Feed (4 carousels, pull-to-refresh), Course Catalog (Sessions / Classes / Instructors + Search + Multi-criteria Filter), basic Profile tab.
- **Change 3 — `rest-api-and-detail-screens`**: Node.js/Express REST API (`backend/`), Retrofit 2 + OkHttp 3 + `AuthInterceptor`, `SessionDetailScreen` (Media3 ExoPlayer, Join/Unjoin, Bookmark), `ClassDetailScreen` (curriculum syllabus).

---

## Upcoming Plan (Revised 2026-12-03)

### Phase A — Quick Fixes & Core Stability (Before Change 4)
1. **Auto-sync Discover & List States (#2)**:
   - Introduce shared state/event sync (`MutableSharedFlow` in a shared sync manager / repository) so mutating Bookmark or Join on `SessionDetailScreen` automatically updates `DiscoverScreen` (and future list screens) upon returning without requiring manual pull-to-refresh.
2. **Display `what_prepare` in `ClassDetailScreen` (#4)**:
   - Render the already-mapped `danceClass.whatPrepare` section in `ClassDetailScreen.kt`.
3. **Video Playback Review & Fix (#5)** *(Pending user review of video source)*:
   - Root cause verified: All 16 sessions point to `commondatastorage.googleapis.com/gtv-videos-bucket/sample/*.mp4` which now returns `403 AccessDenied`.
   - Update video source (Supabase Storage bucket or verified MP4/HLS URLs) and harden `VideoPlayer.kt` (`onPlayerError` UI + retry, thumbnail/play overlay, `AndroidView.update`).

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
   - Connect `ClassDetailScreen` enroll button to backend API to persist enrollment.

### Phase B — Final Polish & Portfolio Readiness
1. **UI/UX Visual Redesign (#1)**:
   - Unified Material 3 polish across all completed screens (typography, color hierarchy, spacing, card styling, shimmer skeletons, empty states).
2. **Deployment & Repo Cleanup**:
   - Deploy `backend/` to cloud hosting (Render / Railway) with HTTPS.
   - Remove unused files (`HomePlaceholderScreen.kt`, redundant SQL dumps) and write portfolio-ready `README.md` with architecture diagrams and screenshots.
