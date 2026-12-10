# 📚 Technical Book Clubs

**Read technical books together.** An open-source mobile app (Android & iOS) for organising technical book clubs and helping developers learn together and stay motivated.

[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)
![Kotlin Multiplatform](https://img.shields.io/badge/Kotlin-Multiplatform-7F52FF?logo=kotlin&logoColor=white)
![Compose Multiplatform](https://img.shields.io/badge/Compose-Multiplatform-4285F4?logo=jetpackcompose&logoColor=white)
![Platforms](https://img.shields.io/badge/platforms-Android%20%7C%20iOS-lightgrey)
[![Tests](https://github.com/lucianosantosdev/coding-book-club-app/actions/workflows/tests.yml/badge.svg)](https://github.com/lucianosantosdev/coding-book-club-app/actions/workflows/tests.yml)
[![Quality Gate](https://sonarcloud.io/api/project_badges/measure?project=lucianosantosdev_coding-book-club-app&metric=alert_status)](https://sonarcloud.io/summary/new_code?id=lucianosantosdev_coding-book-club-app)
[![Coverage](https://sonarcloud.io/api/project_badges/measure?project=lucianosantosdev_coding-book-club-app&metric=coverage)](https://sonarcloud.io/summary/new_code?id=lucianosantosdev_coding-book-club-app)
[![PRs welcome](https://img.shields.io/badge/PRs-welcome-brightgreen.svg)](CONTRIBUTING.md)

---

## Why

Technical books are long and dense, and it's easy to give up halfway. Reading with a group gives you a pace, people to discuss things with, and a reason to keep going. Technical Book Clubs brings the whole club into one app: the book, the plan, the progress, the discussions and the meetings.

## Features

> **Status: early stage.** The product scope and architecture are defined and feature development is starting. This is a great time to get involved.

| | Feature | Status |
|---|---|---|
| 👥 | **Clubs**: create public or private clubs, invite with a link or code, manage roles | Planned (MVP) |
| 📖 | **Books & reading plan**: pick a book from a catalogue, set chapters and deadlines | Planned (MVP) |
| 📈 | **Progress**: track your own and the group's progress, get reminders when you fall behind | Planned (MVP) |
| 💬 | **Discussions**: chapter threads with spoiler protection, notes, resources and syntax-highlighted code snippets | Planned (MVP) |
| 📅 | **Meetings**: schedule recurring meetings with Meet/Zoom/Discord links, RSVP, add to calendar | Planned (MVP) |
| 🔔 | **Notifications**: push notifications for replies, deadlines and meetings, configurable per club | Planned (MVP) |
| ▶️ | **Run code**: run snippets in a sandbox from inside the app | Later |

The full backlog, with acceptance criteria, is in [`docs/user-stories.md`](docs/user-stories.md) and in [GitHub Issues](../../issues) (filter by `epic:*`, `mvp`, `later`).

## Tech stack

- **[Kotlin Multiplatform](https://kotlinlang.org/docs/multiplatform.html)**: shared business logic for Android and iOS
- **[Compose Multiplatform](https://www.jetbrains.com/compose-multiplatform/)**: shared UI
- **Firebase**: Auth, Cloud Firestore, Cloud Functions, Cloud Messaging, Storage
- **Clean Architecture + MVVM**, SOLID, TDD, with at least 80% test coverage (JaCoCo + SonarQube Cloud)

## Architecture

```mermaid
flowchart LR
    subgraph App["Android & iOS app — shared KMP code"]
        P["presentation<br/>Compose + ViewModels"] --> D["domain<br/>use cases · entities"]
        Da["data<br/>repositories · sources"] --> D
    end
    Da <--> F["Firebase<br/>Auth · Firestore · Functions · FCM · Storage"]
    Da --> B["Book catalogue API"]
```

- [`docs/system-design.md`](docs/system-design.md): system context, app layers and key flows
- [`CLAUDE.md`](CLAUDE.md): product scope, domain glossary, architecture decisions and development rules. It is also the guide for AI coding assistants working in this repo.

## Getting started

### Prerequisites

| Tool | Version |
|---|---|
| JDK | 21 (Gradle can provision it) |
| Android Studio | latest stable, with the [Kotlin Multiplatform plugin](https://plugins.jetbrains.com/plugin/14936-kotlin-multiplatform) |
| Android SDK | API 37 (compile/target), min API 24 |
| Xcode | latest stable (macOS only, needed for iOS) |

### Clone and run

```bash
git clone https://github.com/lucianosantosdev/coding-book-club-app.git
cd coding-book-club-app
```

**Android**: run the `androidApp` configuration in Android Studio, or:

```bash
./gradlew :androidApp:installDebug
```

**iOS**: open `iosApp/iosApp.xcodeproj` in Xcode and run on a simulator, or run the `iosApp` configuration in Android Studio.

> **Firebase:** the apps need `androidApp/google-services.json` and `iosApp/iosApp/GoogleService-Info.plist`. These files are never committed. See [Firebase setup in CONTRIBUTING.md](CONTRIBUTING.md#firebase-setup).

### Tests

```bash
./gradlew :shared:allTests          # all shared tests (Android host + iOS simulator)
./gradlew :shared:jacocoTestReport  # coverage report → shared/build/reports/jacoco/
./gradlew :androidApp:assembleDebug # Android build
```

## Project structure

```
├── shared/        # KMP module: shared Compose UI, ViewModels, domain and data
│   └── src/
│       ├── commonMain/   # code shared by both platforms
│       ├── commonTest/   # unit tests for shared code
│       ├── androidMain/  # Android-specific implementations
│       └── iosMain/      # iOS-specific implementations
├── androidApp/    # Android application (entry point)
├── iosApp/        # iOS application (Xcode host)
├── firebase/      # Firestore/Storage security rules and indexes
└── docs/          # user stories, system design, ADRs
```

Code is organised **by feature, then by layer**: `dev.lssoftware.bookclub.<feature>.{domain,data,presentation}`.

## Contributing

Contributions are welcome: code, design, docs and ideas.

1. Read [CONTRIBUTING.md](CONTRIBUTING.md) for the workflow and development rules (Clean Architecture, MVVM, SOLID, TDD, F.I.R.S.T. tests, ≥ 80% coverage).
2. Pick an issue, starting with ones labelled `mvp`, and comment that you're taking it.
3. Create a branch (`feature/<issue#>-short-name`) and open a PR when it's ready. **Nobody commits to `main` directly.**

Please follow our [Code of Conduct](CODE_OF_CONDUCT.md).

## Roadmap

1. **Foundation**: architecture decisions (ADRs), Firebase setup. CI, the coverage gate and SonarCloud are done.
2. **MVP**: auth, clubs, book & reading plan, progress, discussions, meetings, notifications, moderation
3. **Later**: book voting, stats, @mentions, running code snippets in a sandbox

## License

[MIT](LICENSE) © Luciano Santos
