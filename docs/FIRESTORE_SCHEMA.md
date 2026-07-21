# Firestore Database Design

## Collections overview

| Collection      | Document ID              | Purpose                                              |
|------------------|---------------------------|-------------------------------------------------------|
| `users`          | Firebase Auth `uid`        | Profile, enrolled courses, certificates, FCM token    |
| `categories`     | slug (`"android"`)         | Course category catalog                               |
| `courses`        | slug/auto id                | Course catalog                                        |
| `lessons`        | auto id                     | Video lessons, one doc per lesson, `courseId` FK      |
| `reviews`        | auto id                     | Student reviews, `courseId` + `userId` FK             |
| `progress`       | `"{userId}_{courseId}"`     | Per-user, per-course learning progress                |
| `bookmarks`      | `"{userId}_{targetId}"`     | Optional server sync of bookmarks (primarily local)   |
| `notifications`  | auto id                     | Push/in-app notification records, `userId` FK         |
| `certificates`   | auto id                     | Issued completion certificates, `userId` + `courseId` |

## Field reference

### `users/{uid}`
```
uid: string
name: string
email: string
phone: string
institution: string
profileImageUrl: string
isEmailVerified: boolean
enrolledCourseIds: string[]
certificateIds: string[]
fcmToken: string
createdAt: number (epoch millis)
```

### `categories/{categoryId}`
```
id: string
name: string
iconName: string          // maps to a bundled drawable via CategoryIconMapper
courseCount: number
```

### `courses/{courseId}`
```
id: string
title: string
description: string
thumbnailUrl: string
instructorId: string
instructorName: string
instructorImageUrl: string
categoryId: string
categoryName: string
level: string              // "Beginner" | "Intermediate" | "Advanced"
price: number
isFree: boolean
rating: number              // recalculated when a review is added
ratingCount: number
enrolledCount: number       // incremented transactionally on enroll
totalLessons: number
durationMinutes: number
isFeatured: boolean
isPopular: boolean
tags: string[]
previewVideoUrl: string
createdAt: number
updatedAt: number
```

### `lessons/{lessonId}`
```
id: string
courseId: string            // FK -> courses/{courseId}
title: string
description: string
videoUrl: string
thumbnailUrl: string
order: number                // 1-indexed position within the course
durationSeconds: number
isFreePreview: boolean       // playable before enrolling
```

### `reviews/{reviewId}`
```
id: string
courseId: string
userId: string
userName: string
userImageUrl: string
rating: number (float, 0-5)
comment: string
createdAt: number
```

### `progress/{userId_courseId}`
```
id: string                   // "{userId}_{courseId}"
userId: string
courseId: string
completedLessonIds: string[]
currentLessonId: string
lastPositionMs: number
percentage: number            // 0-100, completedLessonIds.size / course.totalLessons
isCompleted: boolean
startedAt: number
updatedAt: number
```

### `notifications/{notificationId}`
```
id: string
userId: string
title: string
message: string
type: string                  // "NEW_COURSE" | "ASSIGNMENT_REMINDER" | "COURSE_UPDATE" | "ANNOUNCEMENT"
relatedCourseId: string
isRead: boolean
createdAt: number
```

### `certificates/{certificateId}`
```
id: string
userId: string
courseId: string
courseTitle: string
userName: string
instructorName: string
issuedAt: number
certificateUrl: string
```

## Relationships

```
users (1) ───< enrolledCourseIds >─── (N) courses
courses (1) ───< courseId >─── (N) lessons
courses (1) ───< courseId >─── (N) reviews
users (1) ───< userId >─── (N) progress ───< courseId >─── (1) courses
users (1) ───< userId >─── (N) notifications
users (1) ───< userId >─── (N) certificates ───< courseId >─── (1) courses
```

## Indexes

Defined in `firestore.indexes.json` (deploy with `firebase deploy --only firestore:indexes`):

- `lessons`: composite index on `(courseId ASC, order ASC)` — powers `getLessonsForCourse`.
- `reviews`: composite index on `(courseId ASC, createdAt DESC)` — powers `getForCourse`.
- `notifications`: composite index on `(userId ASC, createdAt DESC)` — powers `getForUser`.
- `courses`: composite index on `(categoryId ASC, createdAt DESC)` — supports category browsing
  sorted by recency (the current `getByCategory` query doesn't sort, but this index future-proofs
  that addition without a redeploy).

Single-field queries (`isFeatured == true`, `orderBy(enrolledCount)`, `orderBy(createdAt)`,
`whereEqualTo(userId)`) are covered by Firestore's automatic single-field indexes.

## Security

See `firestore.rules` at the repo root — summarized:
- `users`: any signed-in user can read (needed for instructor/reviewer display names); a user can
  only create/update their **own** document.
- `courses`, `lessons`, `categories`: read-only for clients; writes are expected to go through an
  admin console / Cloud Function (out of scope for this client app).
- `reviews`: any signed-in user can read; a user can only create/edit/delete **their own** review.
- `progress`, `bookmarks`: a user can only read/write documents where `userId == request.auth.uid`.
- `notifications`: a user can only read their own, and can only toggle `isRead` (not edit
  content); creation is admin/server-only.
- `certificates`: a user can only read their own; creation is restricted to their own `userId`.

## Sample data

`sample_data/` contains ready-to-import JSON for `categories`, `courses`, `lessons`, `reviews`,
and `notifications`, plus a Node.js `seed.js` script using `firebase-admin`. See
[`docs/FIREBASE_SETUP.md`](FIREBASE_SETUP.md) for the exact steps.
