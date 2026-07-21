# Smart E-Learning — Android App

A production-structured, portfolio-quality e-learning app: browse courses, enroll, watch video
lessons, track progress, bookmark content, search, get push notifications, and manage a profile —
built with Kotlin, MVVM, Clean Architecture, Firebase, Room, Retrofit, Hilt, and ExoPlayer (Media3).

## Tech stack

| Concern              | Choice                                                             |
|-----------------------|---------------------------------------------------------------------|
| Language              | Kotlin                                                              |
| UI                     | XML + Material Design 3, ViewBinding, ConstraintLayout, RecyclerView |
| Architecture           | MVVM + Clean Architecture + Repository pattern, single-activity per flow |
| DI                     | Hilt                                                                |
| Backend                | Firebase Auth, Firestore, Storage, Cloud Messaging                  |
| Networking             | Retrofit + Gson (for the non-Firestore REST slice)                  |
| Local persistence      | Room (cache/bookmarks/search history/offline progress), DataStore (prefs) |
| Async                  | Kotlin Coroutines + Flow + LiveData                                 |
| Media                  | ExoPlayer (AndroidX Media3)                                         |
| Images                 | Glide                                                                |
| Motion                 | Lottie (splash), Material motion/ripples                            |
| Navigation             | Navigation Component + Safe Args                                    |

## Project structure

```
app/src/main/java/com/l2m/elearning/
├── data/
│   ├── firebase/          # FirebaseAuthSource, *FirestoreSource, StorageSource
│   ├── local/              # Room AppDatabase, dao/, entity/
│   │   └── datastore/       # PreferencesManager (theme, remember-me)
│   ├── model/               # Plain Kotlin data classes (User, Course, Lesson, ...)
│   ├── remote/               # Retrofit ApiService + dto/
│   └── repository/          # domain.repository implementations
├── domain/
│   └── repository/          # Repository interfaces (what ViewModels depend on)
├── di/                       # Hilt modules: Firebase, Network, Database, Repository
├── services/
│   └── notification/         # FcmService
├── ui/
│   ├── activities/            # Splash, Auth, Main, Player
│   ├── fragments/
│   │   ├── auth/               # Login, Register, ForgotPassword
│   │   ├── home/                # Home
│   │   ├── course/               # CourseList, CourseDetails
│   │   ├── search/                # Search
│   │   ├── bookmarks/              # Bookmarks
│   │   ├── notifications/           # Notifications
│   │   ├── profile/                  # Profile, EditProfile
│   │   └── settings/                  # Settings, About, PrivacyPolicy, Terms
│   ├── viewmodel/                      # One ViewModel per screen
│   └── adapter/                         # RecyclerView adapters (shared across screens)
└── utils/                                # Resource<T>, Validators, formatters, network observer

app/src/main/res/
├── navigation/        # nav_graph.xml, auth_nav_graph.xml
├── layout/             # One XML per Activity/Fragment/RecyclerView item
├── values/              # colors, strings, themes (+ values-night override)
└── drawable/, menu/, raw/, xml/

sample_data/    # JSON seed data + Node.js firebase-admin seed script
docs/            # Architecture, Firestore schema, Firebase setup guide
firestore.rules, firestore.indexes.json, storage.rules, firebase.json
```

## Getting started

1. **Clone/open** this folder in Android Studio (Iguana/Koala 2023.2+ recommended, AGP 8.5,
   Kotlin 1.9.24, JDK 17).
2. **Firebase**: the repo ships a placeholder `app/google-services.json` so Gradle sync succeeds
   immediately. Follow [`docs/FIREBASE_SETUP.md`](docs/FIREBASE_SETUP.md) to connect a real
   Firebase project (Auth/Firestore/Storage/FCM) and deploy the provided security rules.
3. **Seed sample data** (optional): see the same setup guide — `sample_data/seed.js` populates
   categories, courses, lessons, reviews, and notifications so the app isn't empty on first run.
4. **Run**: build & run the `app` module on an emulator/device with Google Play services.

## Feature map

- **Onboarding**: animated Lottie splash → auth-state check → Login/Register/Forgot Password
  (email verification sent on register, not blocking) → Home.
- **Home**: categories rail, Continue Learning, Featured/Popular/Recently Added rails, pull to
  refresh, tap-through search bar.
- **Discovery**: category course grids, full-text-ish search (client-side title/instructor match)
  with recent-search history (Room).
- **Course details**: thumbnail header, instructor, rating/level/duration, enroll or continue,
  bookmark, share, lessons list (locked until enrolled except free previews), reviews with a
  submit-review dialog.
- **Player**: ExoPlayer with resume-from-last-position, next/previous lesson, per-lesson and
  per-course progress persisted to Firestore (with a Room-backed offline outbox that syncs later).
- **Bookmarks**: course/lesson bookmarks stored in Room, toggle from Home/Search/Course Details.
- **Notifications**: FCM push (`FcmService`) + an in-app notification list backed by Firestore.
- **Profile**: avatar upload (Firebase Storage), edit profile, course/certificate counts, Settings
  (dark mode: system/light/dark, persisted via DataStore and applied immediately), About, Privacy
  Policy, Terms.

## Testing

- `app/src/test/` — JUnit unit tests: `ValidatorsTest`, `AuthViewModelTest` (Mockito-Kotlin +
  `kotlinx-coroutines-test` + arch-core `InstantTaskExecutorRule`), `BookmarkRepositoryImplTest`.
- `app/src/androidTest/` — Espresso instrumented smoke test (`SplashActivityTest`).

Run unit tests: `./gradlew testDebugUnitTest`. Run instrumented tests on a connected
device/emulator: `./gradlew connectedDebugAndroidTest`.

## Further reading

- [`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md) — layer breakdown, data flow, navigation graph.
- [`docs/FIRESTORE_SCHEMA.md`](docs/FIRESTORE_SCHEMA.md) — collections, fields, relationships,
  indexes, security rules summary.
- [`docs/FIREBASE_SETUP.md`](docs/FIREBASE_SETUP.md) — connecting a real Firebase project and
  seeding sample data.

## Known scaffolding notes

- `app/google-services.json` is a **placeholder**; replace it with your own (see setup guide)
  before expecting real Auth/Firestore/Storage/FCM calls to succeed.
- The Retrofit `ApiService` points at a hypothetical `https://api.l2m-elearning.com/` — there is no
  live backend behind it; it exists to demonstrate the REST integration layer (home
  recommendations/banners) alongside Firebase, per the project's tech-stack requirements. Course,
  lesson, user, and progress data all come from Firestore.
