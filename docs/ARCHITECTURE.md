# Architecture

Smart E-Learning follows **Clean Architecture** + **MVVM** on top of a **single-activity**
navigation model.

```mermaid
graph TD
    subgraph UI Layer
        A[Fragments / Activities] --> B[ViewModels]
    end
    subgraph Domain Layer
        C[Repository Interfaces]
    end
    subgraph Data Layer
        D[Repository Implementations]
        E[Firestore Sources]
        F[Room DAOs]
        G[Retrofit ApiService]
        H[DataStore PreferencesManager]
    end

    B --> C
    C -.implemented by.-> D
    D --> E
    D --> F
    D --> G
    D --> H
    E --> I[(Cloud Firestore)]
    F --> J[(Room / SQLite)]
    G --> K[(REST backend)]
```

## Layers

- **`ui/`** — Activities, Fragments, ViewModels, RecyclerView Adapters. Fragments are thin: they
  render `LiveData` state and forward user actions to the ViewModel. All navigation between
  fragments goes through the Navigation Component (`nav_graph.xml` / `auth_nav_graph.xml`) with
  Safe Args for type-safe argument passing.
- **`domain/repository/`** — Interfaces only. ViewModels depend on these, never on concrete
  Firestore/Room/Retrofit classes, which keeps the UI layer testable (see `AuthViewModelTest`,
  `BookmarkRepositoryImplTest`).
- **`data/`** — Implementations of the domain interfaces, composed from:
  - `data/firebase/` — thin wrappers around `FirebaseAuth`, `FirebaseFirestore`, and
    `FirebaseStorage` (one source class per collection/concern).
  - `data/local/` — Room (`AppDatabase`, DAOs, entities) for the course cache, bookmarks, recent
    searches, downloaded lessons, and an offline-progress outbox.
  - `data/local/datastore/` — `PreferencesManager` wraps Jetpack DataStore for theme mode,
    remember-me, and onboarding flags.
  - `data/remote/` — Retrofit `ApiService` for the one piece of content that isn't Firestore-backed
    (home banners / recommendations from a hypothetical companion REST service).
- **`di/`** — Hilt modules (`FirebaseModule`, `NetworkModule`, `DatabaseModule`,
  `RepositoryModule`) wiring interfaces to implementations application-wide.
- **`services/notification/`** — `FcmService` (FirebaseMessagingService) for push notifications.
- **`utils/`** — Cross-cutting helpers: `Resource<T>` (loading/success/error wrapper used by every
  repository method), `Validators`, format extensions, `NetworkConnectivityObserver`,
  `CategoryIconMapper`.

## State flow

Every repository method returns `Resource<T>` (`Loading` is rarely emitted directly since most
calls are one-shot suspend functions — `Loading` is instead represented by a `Boolean` flag on the
ViewModel's UI state while the coroutine is in flight). Long-lived screens (Home, Bookmarks)
additionally expose `Flow`/`LiveData` streams from Room so the UI updates reactively as the local
cache changes.

## Why Firestore *and* Room *and* Retrofit?

- **Firestore** is the source of truth for user, course, lesson, progress, review, and
  notification data — it's what the "admin" (course catalog owner) manages.
- **Room** caches courses for offline browsing, stores bookmarks (chosen to live locally rather
  than round-trip Firestore on every toggle), recent search history, downloaded-lesson metadata,
  and an offline-progress outbox that's flushed by `ProgressRepository.syncOfflineProgress()` once
  connectivity returns.
- **Retrofit** demonstrates the REST integration path required alongside Firebase — used here for
  a small, independent "recommendations" endpoint that isn't naturally Firestore-shaped. In a real
  deployment this could be a personalization/ML microservice.

## Navigation

- `SplashActivity` → `AuthActivity` (not logged in) or `MainActivity` (logged in).
- `AuthActivity` hosts `auth_nav_graph.xml`: Login ⇄ Register ⇄ Forgot Password.
- `MainActivity` hosts `nav_graph.xml` behind a `BottomNavigationView` with five top-level
  destinations (Home, Search, Bookmarks, Notifications, Profile) and secondary destinations
  (Course List, Course Details, Edit Profile, Settings, About, Privacy, Terms) pushed on top.
- `PlayerActivity` is launched as a plain `Activity` (not a nav-graph destination) since video
  playback benefits from its own lifecycle/orientation handling independent of the fragment
  back stack.
