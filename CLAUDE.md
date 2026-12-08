# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## What this is

**Technical Book Clubs** (`coding-book-club-app`): a mobile app for organising technical book clubs and helping developers learn together.

Users can:
- create and join reading groups (clubs);
- set the club's current book and track both group and individual reading progress;
- discuss chapters and share notes, code snippets and useful resources;
- schedule periodic meetings with links to external video platforms;
- share code examples and, later, run snippets inside the app.

**Goal:** make reading technical books a collaborative, engaging experience that keeps developers motivated. The app may also become the foundation of a Book Club initiative for our own developer community. Keep multi-community use in mind (e.g. a community could own several clubs), but don't build for it yet.

**Target users:** software developers, from juniors to seniors, reading technical books (programming languages, architecture, systems, and so on), usually alongside a full-time job. Short sessions on mobile matter more than long ones.

**Project phase:** foundation. The project is the generated Compose Multiplatform template. Product scope and *general* architecture decisions are recorded below. Detailed module/architecture design and feature implementation have **not** started. Don't implement features before the open decisions they depend on are resolved.

## Feature scope

Full stories with acceptance criteria are in [`docs/user-stories.md`](docs/user-stories.md), mirrored as GitHub Issues (labels `epic:*`, `mvp`, `later`). `docs/user-stories.md` is the source of truth.

| Epic | MVP | Later |
|---|---|---|
| **AUTH**: account & profile | email/Google/Apple sign-in, dev profile, sign-out & account deletion | GitHub sign-in |
| **CLUB**: clubs | create, discover public, invite link/code, join/request, leave, roles | archive |
| **BOOK**: book & plan | set current book from a catalogue, chapters, reading plan with deadlines, history | vote on the next book |
| **PROG**: progress | mark chapters/pages, group overview, behind-schedule reminders | hide own progress, streaks/stats |
| **DISC**: discussions | chapter threads, replies/reactions, spoiler protection, code snippets, notes, resource links | @mentions |
| **MEET**: meetings | schedule with an external link, recurring, agenda by chapter, RSVP + calendar, reminder | recap/notes |
| **CODE**: code execution | (none) | sandboxed remote run, fork & edit |
| **NOTIF**: notifications | activity push, per-club settings | in-app feed |
| **MOD**: moderation | report, remove content, block users | club rules |

Moderation (report/remove/block) and account deletion are MVP because both stores require them for user-generated content.

## Domain glossary

Use these names consistently in code, UI and docs.

- **User**: an authenticated person with a profile (name, avatar, bio, tech interests).
- **Club**: a reading group. Has visibility (`public` / `private`), a current book, a reading plan, and book history.
- **Membership**: a User's link to a Club, with a **Role**: `owner` (one per club), `moderator`, or `member`. Also includes **JoinRequest** (for private clubs) and **Invite** (link/code).
- **Book**: catalogue metadata (title, authors, cover, ISBN, edition) plus a club-editable list of **Chapters** (sections, optional page ranges).
- **ReadingPlan**: an ordered set of **Milestones**; each one covers chapters and has a target date.
- **Progress**: a member's position in the current book (chapters read / page). **Group progress** is an aggregate of member progress compared against the plan.
- **Thread**: a discussion scoped to a chapter or to the club's general space. Contains **Posts** (Markdown text, reactions).
- **Snippet**: a code block with a language, inside a post. It can be run later (CODE epic).
- **Note**: a user's note linked to a chapter/page, either `private` or `shared` with the club.
- **Resource**: a shared external link with a preview, linked to a chapter.
- **Meeting**: a scheduled session with an external video link, an optional recurrence, linked chapters/agenda, and **RSVPs**.
- **Report**: a member's flag on content or on a user, handled by moderators.

## General technical architecture

These are the decisions made so far. They are deliberately high-level; module layout, the data model and the API shape are decided in the next phase (see Open decisions).

### Platform & UI
- **Kotlin Multiplatform**, targets **Android and iOS only** (no desktop/web/server targets).
- **Compose Multiplatform shared UI** for both platforms. `iosApp/` is just the Swift host (`MainViewController`); write SwiftUI there only when a platform need requires it.
- Material 3 design system with our own theme. Follow platform conventions where they matter (back navigation, share sheets, permissions).

### Code organisation (principles)
- Layers: **UI → domain → data**. UI is Compose screens plus ViewModels (`androidx.lifecycle` KMP) using **unidirectional data flow** (immutable UI state + events/intents). The domain layer holds models and use cases and has no framework dependencies. The data layer holds repositories over remote (Firebase) and local (cache) sources.
- Shared by default: put everything in `commonMain` unless it really needs a platform API. Then expose an interface in common and provide platform implementations (`expect`/`actual` or DI-provided).
- Split into feature modules once features exist. The planned split follows the epics. Until then, the single `:shared` module is fine.

### Backend: Firebase
- **Firebase Auth**: email/password, Google, Apple (GitHub later).
- **Cloud Firestore**: primary database. Realtime listeners for discussions, progress and meetings. Offline persistence enabled.
- **Cloud Functions** (TypeScript): server-side logic that must not be trusted to clients. This includes group progress aggregates, invites/join approvals, role changes, notification fan-out, account-deletion cleanup and moderation actions.
- **Firebase Cloud Messaging**: push notifications (deep links into the app).
- **Cloud Storage**: avatars, club covers and attachments.
- **Security rules** are part of the product: role checks (owner/moderator/member) and private-club visibility are enforced in Firestore/Storage rules, not only in the app.
- Separate **staging** and **production** Firebase projects. `google-services.json` / `GoogleService-Info.plist` are not committed.

### Integrations
- **Book catalogue**: an external API (Open Library and/or Google Books, to decide) used for search, covers and ISBN lookup. Manual entry is the fallback.
- **Meetings**: we store external links (Meet/Zoom/Discord/etc.) and add events to the device calendar. **No embedded video SDK.**
- **Code snippets**: display with syntax highlighting is MVP. **Execution** (Later) runs on a **remote sandboxed runner** (a Piston/Judge0-style service behind our backend, with time/memory/network limits). Code never runs on the device or directly from the client to a third party. It needs a security review before release.

### Candidate libraries (to be confirmed, don't add yet)
Koin (DI) · Ktor client (HTTP, book API) · kotlinx.coroutines / serialization / datetime · GitLive `firebase-kotlin-sdk` (Firebase from common code) · Navigation Compose (KMP) · Coil 3 (images) · Room KMP or SQLDelight (local cache, if Firestore's offline cache is not enough) · a KMP Markdown renderer + syntax highlighter.

### Non-functional requirements
- **Offline-tolerant**: reading progress and notes work offline and sync later.
- **Time zones**: meetings and deadlines are stored in UTC and shown in the user's timezone.
- **i18n-ready**: all user-facing text goes in Compose resources (`composeResources/values/strings.xml`), with no hardcoded strings. Write `'` and `"` literally in string resources, **never escaped** (`What's New`, not `What\'s New`).
- **Accessibility**: content descriptions, dynamic type / font scaling, sufficient contrast.
- **Privacy & safety**: private clubs are invisible to non-members; users can delete their account and data; report/block/moderation are available from MVP.
- **Testing**: domain and data logic are unit-tested in `commonTest`.

## Open decisions (resolve in the architecture phase, record as ADRs in `docs/adr/`)

1. Module structure (feature modules vs layered modules) and naming.
2. DI framework (Koin vs manual).
3. Navigation library and the deep-link strategy (invite links, notifications).
4. Firebase access from common code (GitLive SDK vs platform SDKs behind interfaces).
5. Local persistence: rely on Firestore's offline cache, or add Room KMP/SQLDelight.
6. Firestore data model (collections, denormalisation, aggregates) and security rules.
7. Book catalogue provider (Open Library vs Google Books vs both).
8. Markdown + syntax-highlighting approach for KMP.
9. Code-execution runner (self-hosted Piston vs hosted Judge0 vs other) and its abuse limits.
10. Analytics / crash reporting (Firebase Analytics + Crashlytics?).
11. CI (GitHub Actions) and release pipeline.

## Project layout

Generated by the JetBrains KMP wizard (AGP 9 layout):

- `shared/`: KMP library module with the shared Compose UI and logic. Package `dev.lssoftware.bookclub`. Source sets: `commonMain`, `androidMain`, `iosMain`, `commonTest`.
- `androidApp/`: Android application (`applicationId` `dev.lssoftware.bookclub`); hosts `MainActivity`.
- `iosApp/`: Xcode project hosting the `Shared` framework.
- `gradle/libs.versions.toml`: the version catalog. Add every dependency here.
- `docs/`: user stories, [system design diagrams](docs/system-design.md) (Mermaid; update them when an architecture decision changes), ADRs later.

## Commands

```bash
# Android debug APK
./gradlew :androidApp:assembleDebug

# Install on a connected device/emulator
./gradlew :androidApp:installDebug

# iOS framework for the simulator (the Xcode build calls Gradle itself)
./gradlew :shared:linkDebugFrameworkIosSimulatorArm64
# iOS app: open iosApp/iosApp.xcodeproj in Xcode and run, or:
xcodebuild -project iosApp/iosApp.xcodeproj -scheme iosApp -sdk iphonesimulator -destination 'generic/platform=iOS Simulator' build

# Tests
./gradlew :shared:allTests
```

No linter/formatter is configured yet. `kotlin.code.style=official`.
