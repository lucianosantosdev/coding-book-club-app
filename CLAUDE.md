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

### Code organisation
Clean Architecture + MVVM. The rules are in **Development rules** below.

### Backend: Firebase
- **Firebase Auth**: email/password, Google, Apple (GitHub later).
- **Cloud Firestore**: primary database. Realtime listeners for discussions, progress and meetings. Offline persistence enabled.
- **Cloud Functions** (TypeScript): server-side logic that must not be trusted to clients. This includes group progress aggregates, invites/join approvals, role changes, notification fan-out, account-deletion cleanup and moderation actions.
- **Firebase Cloud Messaging**: push notifications (deep links into the app).
- **Cloud Storage**: avatars, club covers and attachments.
- **Security rules** are part of the product: role checks (owner/moderator/member) and private-club visibility are enforced in Firestore/Storage rules, not only in the app.
- **One production Firebase project** (`technical-book-clubs`), with no staging project. Local development and rules tests use the **Firebase Local Emulator Suite**. `google-services.json` / `GoogleService-Info.plist` are not committed (CI uses `androidApp/google-services.json.example`, a placeholder).
- Firebase CLI config lives at the root (`firebase.json`, `.firebaserc`). Security rules and indexes are in `firebase/`, starting from **deny-all**.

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
- **Testing**: TDD with at least 80% coverage (see Development rules).

## Development rules

These rules are **mandatory** for every change, whether a human or Claude writes it. This is an open-source project with outside contributors, so the rules are also in [CONTRIBUTING.md](CONTRIBUTING.md). Keep the two files consistent.

### Clean Architecture
- Three layers with a strict **dependency rule**: `presentation → domain ← data`. Dependencies always point inward, toward **domain**.
  - **domain**: entities (the glossary models), **use cases** (one business action each, e.g. `JoinClubUseCase`, exposed as `operator fun invoke`) and **repository interfaces**. Pure Kotlin in `commonMain` only. No Compose, Firebase, Ktor, Android/iOS, or DI framework imports.
  - **data**: repository implementations, remote and local data sources, DTOs and **mappers** (DTO ↔ domain). DTOs and SDK types never leave this layer.
  - **presentation**: Compose screens and ViewModels. It calls use cases only, never repositories or data sources directly.
- Platform APIs (push token, calendar, share, deep links) sit behind interfaces declared in common code, implemented per platform (`expect`/`actual` or DI-provided).
- Package by **feature, then layer**: `dev.lssoftware.bookclub.<feature>.{domain,data,presentation}`, with shared building blocks in `dev.lssoftware.bookclub.core.*`. Feature names follow the epics (`auth`, `club`, `book`, `progress`, `discussion`, `meeting`, `notification`, `moderation`). Move features into Gradle modules when the architecture ADR decides so.
- Shared by default: code goes in `commonMain` unless it really needs a platform API.

### MVVM
- One `ViewModel` per screen (`androidx.lifecycle` KMP). It exposes **one immutable `UiState`** as a `StateFlow`, and the screen reports user actions as **intents/events** through a single entry point (e.g. `onEvent(event)`). Data flows one way: event → ViewModel → use case → new state.
- **One-off effects** (navigation, snackbars) use a separate `Flow` or `Channel`. They are not part of `UiState`.
- Composables are **stateless**: they receive state and lambdas, and contain no business logic. Split each screen into a `XxxRoute` (connects the ViewModel) and a `XxxScreen` (pure UI, previewable).
- ViewModels have no Compose or platform imports and get their dependencies through the constructor, so they can be unit-tested in `commonTest`.

### SOLID
- **S**: one reason to change per class. Each use case does one action; each ViewModel serves one screen; mappers are kept separate from repositories.
- **O**: extend behaviour with new implementations (e.g. a new `BookCatalogue` source) rather than adding `when` branches to existing classes.
- **L**: every implementation of an interface, including test fakes, must honour its contract (same errors, same nullability semantics).
- **I**: keep interfaces small and client-specific (e.g. `ProgressReader` / `ProgressWriter` rather than one god repository).
- **D**: higher layers depend on abstractions. Inject everything through constructors; never instantiate data sources or SDK clients inside business code, and never use service locators in domain code.

### TDD
- Write the failing test first (**red → green → refactor**), for every use case, ViewModel, mapper and repository.
- A bug fix starts with a test that reproduces the bug.
- A PR's commits should show tests going in with, or before, the code they cover.

### Unit tests: F.I.R.S.T.
- **Fast**: milliseconds each. No real network, Firebase, database or `delay`. Use `kotlinx-coroutines-test` (`runTest`, virtual time).
- **Independent**: no shared mutable state or order dependence. Each test builds its own subject and fakes.
- **Repeatable**: same result anywhere. Inject `Clock`, dispatchers, ID generators and random sources; never read the system time or timezone directly.
- **Self-validating**: clear assertions with a pass/fail result, no printing to the console and no manual checks.
- **Timely**: written before or with the code (TDD), never "later".
- Prefer **hand-written fakes** over mocking libraries (mocking is limited on Kotlin/Native). Fakes live in `commonTest` next to the interface they fake.
- Name tests by behaviour with backticks: `` `join fails when invite code is expired`() ``. Structure them as given / when / then.
- Tests live in `commonTest` (shared logic), `androidHostTest` (Android-only code) and `iosTest` (iOS-only code).

### Coverage
- Minimum **80% line coverage**, measured on domain, data and presentation logic (ViewModels). Excluded: `@Composable` functions, generated code (`Res`, DI modules), platform entry points (`MainActivity`, `MainViewController`).
- Tooling: **JaCoCo** + **[SonarQube Cloud](https://sonarcloud.io/project/overview?id=lucianosantosdev_coding-book-club-app)**.
  - JaCoCo measures the JVM build of `commonMain` + `androidMain` through the Android host tests (`testAndroidHostTest`). Kotlin/Native (iOS) code can't be measured by JaCoCo, so keep logic out of `iosMain`.
  - `./gradlew :shared:jacocoTestCoverageVerification` **fails below 80%**. It runs in CI (`tests` job, a required check) and as part of `check`.
  - SonarCloud imports the JaCoCo XML report and its quality gate requires ≥ 80% coverage on new code. A PR must not lower coverage or fail the quality gate.
  - The coverage exclusions are listed in `coverageExclusions` in `shared/build.gradle.kts` and must match `sonar.coverage.exclusions` in `sonar-project.properties`.

### Git workflow
- **Never commit or push to `main`.** All changes, including docs, go through a pull request.
- Start a **new branch from an up-to-date `main`** for each feature/fix: `feature/<issue#>-short-name`, `fix/<issue#>-short-name`, `docs/…`, `chore/…`, `refactor/…`.
- Commits use [Conventional Commits](https://www.conventionalcommits.org/) (`feat(club): join via invite code`), and each commit is small and focused.
- Open a PR when the work is ready. The PR must link the issue (`Closes #N`), pass the build and tests, keep coverage ≥ 80%, and update docs (CLAUDE.md, `docs/system-design.md`, `docs/user-stories.md`) when behaviour or architecture changes. Use the PR template.
- Merge only after review. Prefer squash-merge. Claude does not merge PRs.
- `main` is protected: PR required, at least 1 approval (stale approvals are dismissed on new pushes), the `tests` check must pass and the branch must be up to date, conversations must be resolved, no force pushes or deletions, and **admins are included**.
- CI is `.github/workflows/tests.yml`. Its `tests` job name is the required check, so renaming it means updating the branch protection rule too.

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
11. Release pipeline (CI for tests/coverage/Sonar is in place).

## Project layout

Generated by the JetBrains KMP wizard (AGP 9 layout):

- `shared/`: KMP library module with the shared Compose UI and logic. Package `dev.lssoftware.bookclub`. Source sets: `commonMain`, `androidMain`, `iosMain`, `commonTest`.
- `androidApp/`: Android application (`applicationId` `dev.lssoftware.bookclub`); hosts `MainActivity`.
- `iosApp/`: Xcode project hosting the `Shared` framework.
- `gradle/libs.versions.toml`: the version catalog. Add every dependency here.
- `firebase/`: Firestore/Storage security rules and Firestore indexes (deployed with the Firebase CLI).
- `iosApp/KotlinMultiplatformLinkedPackage/` and `.swiftpm-locks/default/swiftImport/`: generated by the Kotlin Gradle plugin to link the Firebase iOS SDK that GitLive pulls in. Commit them, and don't edit them by hand. `.swiftpm-locks/**/swiftPMCheckout/` is gitignored.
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

# Coverage (HTML in shared/build/reports/jacoco/) and the 80% gate
./gradlew :shared:jacocoTestReport
./gradlew :shared:jacocoTestCoverageVerification

# Firebase emulators (Auth, Firestore, Storage) for local development
firebase emulators:start

# Deploy security rules and indexes to production (maintainers only)
firebase deploy --only firestore,storage
```

No linter/formatter is configured yet. `kotlin.code.style=official`.
