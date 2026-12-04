======================================================================
PROJECT OVERVIEW: SMART GEO-TAGGED LANDMARKS ANDROID APP
======================================================================

The Smart Geo-Tagged Landmarks application is a professional, production-quality Android application developed for the CSE 489 Mobile Application Development lab examination. It implements robust location-based landmark tracking, OpenStreetMap visualization, asynchronous visiting via WorkManager, robust offline caching with Room, and full MVVM architecture.

======================================================================
FEATURES IMPLEMENTED
======================================================================
1. Four-Tab Bottom Navigation:
   - Map Screen: Interactive OpenStreetMap (OSMDroid) centered on Bangladesh, rendering active landmarks as colored markers (Green/Orange/Red based on dynamic score thresholds), with detail bottom sheets and current GPS location tracking.
   - Landmarks Screen: Card-based listing with real-time search by title, sorting by highest/lowest score, minimum score filter slider, pull-to-refresh, and quick actions to visit or view on map.
   - Activity Screen: Local visit history persistence backed by Room database, showing completed distances, pending jobs, and status badges.
   - Add/View Screen: Landmark creation form with GPS coordinate retrieval, image selection via Android Photo Picker (enforcing 2MB size limit), multipart upload, and management actions for soft-deleting and restoring landmarks.

2. Asynchronous Visiting Workflow:
   - POST to `visit_landmark` returns a `job_id` and `"pending"` status.
   - WorkManager (`JobPollingWorker`) polls `get_job_status` in the background with exponential backoff until completion (`done`) or failure.

3. Mandatory Offline Support & Automatic Sync:
   - Room database acts as the single source of truth for offline browsing.
   - Offline visit requests are queued in Room (`pending_visits`) and automatically synchronized using `OfflineSyncWorker` when connectivity returns.

======================================================================
API USAGE
======================================================================
- Base URL: https://labs.anontech.info/cse489/exm3/
- API Key: 22301063 (included in every request)
- Endpoints integrated:
  - GET api.php?action=get_landmarks
  - POST api.php?action=visit_landmark
  - GET api.php?action=get_job_status
  - POST api.php?action=create_landmark (multipart/form-data)
  - POST api.php?action=delete_landmark (urlencoded)
  - POST api.php?action=restore_landmark (urlencoded)

======================================================================
ARCHITECTURE & TECHNOLOGIES
======================================================================
- Architecture: MVVM (Model-View-ViewModel) + Repository Pattern
- UI Framework: XML Layouts with Material 3 Design
- Local Database: Room with Flow-based observation
- Networking: Retrofit 2 + OkHttp 3 + Gson
- Background Tasks: WorkManager (Job polling & Offline sync)
- Mapping: OpenStreetMap (OSMDroid)
- Location: Android Fused Location Provider Client
- Image Loading: Coil
- Language: Kotlin

======================================================================
BUILD AND RUN INSTRUCTIONS
======================================================================
1. Open the project in Android Studio (JBR 17/21/25).
2. Sync Gradle dependencies.
3. Connect an Android device or start an Android Emulator (API 26+).
4. Click 'Run app' (Shift + F10) to build and launch the application.
