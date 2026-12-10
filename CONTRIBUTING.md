# Contributing to Technical Book Clubs

Thanks for helping! This guide explains how we work. The same rules are in [CLAUDE.md](CLAUDE.md#development-rules), which AI assistants follow, so humans and tools follow one rulebook.

## Ways to contribute

- Pick up an [issue](../../issues). Issues labelled `mvp` come first.
- Report a bug or propose a feature by opening an issue first, so we can agree on the approach before you write code.
- Improve the docs, design or tests.

Comment on an issue before starting so two people don't work on the same thing.

## Workflow

1. **Never commit to `main`.** Everything goes through a pull request, including docs.
2. Update `main` and create a branch:
   ```bash
   git switch main && git pull
   git switch -c feature/12-set-current-book
   ```
   Prefixes: `feature/`, `fix/`, `docs/`, `chore/`, `refactor/`, `test/`, followed by the issue number and a short name.
3. Work with **TDD** (see below) in small, focused commits using [Conventional Commits](https://www.conventionalcommits.org/):
   ```
   feat(book): set the club's current book from catalogue search
   fix(progress): ignore chapters removed from the plan
   test(club): cover expired invite codes
   ```
4. Before opening a PR, run:
   ```bash
   ./gradlew :shared:allTests :shared:jacocoTestCoverageVerification :androidApp:assembleDebug
   ```
5. Open a **pull request** to `main`, fill in the template and link the issue (`Closes #12`).
6. Address the review. `main` is protected: a PR needs **1 approval**, a passing **`tests`** check, an up-to-date branch and resolved conversations. PRs are squash-merged by a maintainer.

## Firebase setup

The app uses one production Firebase project. Its config files are **never committed** (they're gitignored):
`androidApp/google-services.json` and `iosApp/iosApp/GoogleService-Info.plist`.

- **Just building or running the tests:** copy the placeholder. The Android build works, but Firebase calls fail at runtime.
  ```bash
  cp androidApp/google-services.json.example androidApp/google-services.json
  ```
- **Running the app against a backend:** create your own (free) Firebase project, register an Android app
  `dev.lssoftware.bookclub` and an iOS app `dev.lssoftware.bookclub`, and download both config files to the paths above.
  Maintainers can get the production config from the Firebase console.
- **Local backend:** install the [Firebase CLI](https://firebase.google.com/docs/cli) and run `firebase emulators:start`
  to start the Auth, Firestore and Storage emulators with the rules in `firebase/`.

Security rules start from **deny-all**. Any feature that reads or writes Firestore/Storage must open access in
`firebase/*.rules` in the same PR, with role and membership checks.

iOS links the Firebase iOS SDK through the Kotlin Gradle plugin's SwiftPM import (see [ADR-0002](docs/adr/0002-firebase-access-gitlive-sdk.md)).
The generated `iosApp/KotlinMultiplatformLinkedPackage/` and `.swiftpm-locks/default/swiftImport/` are committed. If a
Firebase dependency changes and Xcode reports "SwiftPM linkage package not integrated", run the command it prints
(`:shared:integrateLinkagePackage`) and commit the result.

## Architecture: Clean Architecture + MVVM

```
presentation  ──▶  domain  ◀──  data
(Compose + ViewModels)  (use cases, entities,   (repository impls,
                         repository interfaces)  data sources, DTOs, mappers)
```

- **domain** is pure Kotlin. It must not import Compose, Firebase, Ktor, Android, iOS or the DI framework.
- **data** implements the domain's repository interfaces. DTOs and SDK types never leave the data layer; mappers convert them.
- **presentation** has one `ViewModel` per screen that exposes one immutable `UiState` (`StateFlow`) and takes user events through a single `onEvent(...)`. One-off effects (navigation, snackbars) use a separate flow.
- Composables are **stateless**: a `XxxRoute` connects the ViewModel and a `XxxScreen` is pure, previewable UI.
- Packages: `dev.lssoftware.bookclub.<feature>.{domain,data,presentation}`, with shared building blocks in `...core`.
- Put code in `commonMain` unless it really needs a platform API. Platform APIs go behind an interface.

See [`docs/system-design.md`](docs/system-design.md) for the full picture.

## SOLID

| Principle | In this project |
|---|---|
| Single responsibility | One use case = one action; one ViewModel = one screen; mappers are separate classes |
| Open/closed | Add new implementations instead of `when` branches on types |
| Liskov substitution | Fakes and real implementations honour the same contract |
| Interface segregation | Small, focused interfaces (`ProgressReader` / `ProgressWriter`) |
| Dependency inversion | Depend on interfaces; inject through constructors; never create SDK clients in business code |

## Testing

### TDD
**Red → green → refactor.** Write a failing test, make it pass with the simplest code, then refactor. Every use case, ViewModel, mapper and repository is test-driven. Every bug fix starts with a test that reproduces the bug.

### F.I.R.S.T. unit tests
- **Fast**: no real network, Firebase, database or `delay`; use `runTest` with virtual time.
- **Independent**: no shared mutable state; each test builds its own subject and fakes.
- **Repeatable**: inject `Clock`, dispatchers, ID generators and random sources; never read the system time or timezone directly.
- **Self-validating**: assertions decide pass/fail; no printing or manual checks.
- **Timely**: written before or with the code, not afterwards.

Conventions:
- Use hand-written **fakes** in `commonTest` rather than mocking libraries, which are limited on Kotlin/Native.
- Name tests by behaviour and structure them as given / when / then:
  ```kotlin
  @Test
  fun `join fails when invite code is expired`() = runTest {
      // given
      val clubs = FakeClubRepository(invite = expiredInvite)
      val joinClub = JoinClubUseCase(clubs, fixedClock)
      // when
      val result = joinClub(clubId, code = "ABC123")
      // then
      assertEquals(JoinResult.InviteExpired, result)
  }
  ```
- Tests go in `commonTest`; platform-specific code is tested in `androidHostTest` / `iosTest`.

### Coverage
- At least **80% line coverage** on domain, data and ViewModels. Composables, generated code and platform entry points are excluded.
- Measured with **JaCoCo**: `./gradlew :shared:jacocoTestReport` (HTML report in `shared/build/reports/jacoco/`). `./gradlew :shared:jacocoTestCoverageVerification` fails below 80%.
- JaCoCo measures the JVM build of `commonMain` + `androidMain`; iOS (Kotlin/Native) code can't be measured, so keep logic in common code.
- CI enforces the 80% gate, and **[SonarQube Cloud](https://sonarcloud.io/project/overview?id=lucianosantosdev_coding-book-club-app)** analyses every PR from this repository; its quality gate must pass. PRs from forks don't get the Sonar analysis because GitHub withholds secrets from them, but the JaCoCo gate still applies.
- PRs must not lower coverage.

## Style

- Kotlin [official code style](https://kotlinlang.org/docs/coding-conventions.html) (`kotlin.code.style=official`).
- All user-facing text goes in Compose resources (`composeResources/values/strings.xml`). Write `'` and `"` **literally**, never escaped (`What's New`, not `What\'s New`).
- Never commit secrets or Firebase config files (`google-services.json`, `GoogleService-Info.plist`, keystores).

## Docs

If your change alters behaviour or architecture, update the relevant doc in the same PR:
- [`docs/user-stories.md`](docs/user-stories.md): stories and acceptance criteria
- [`docs/system-design.md`](docs/system-design.md): diagrams
- [`CLAUDE.md`](CLAUDE.md): architecture decisions and rules

Thank you for contributing! 💜
