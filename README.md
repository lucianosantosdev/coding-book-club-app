# Technical Book Clubs

A mobile app (Android & iOS) for organising technical book clubs and helping developers learn together.

- Create and join reading groups
- Set the club's current book and track group and individual reading progress
- Discuss chapters and share notes, code snippets and resources
- Schedule periodic meetings with links to external video platforms
- Share code examples, and later run snippets inside the app

**Status:** early planning. The product scope and general architecture are in [CLAUDE.md](CLAUDE.md), the system design is in [docs/system-design.md](docs/system-design.md), and the user stories are in [docs/user-stories.md](docs/user-stories.md) (also tracked as GitHub Issues).

## Tech

Kotlin Multiplatform + Compose Multiplatform (shared UI), Firebase backend.

- `shared/`: shared Compose UI and logic
- `androidApp/`: Android app
- `iosApp/`: iOS host app (Xcode)

## Running

- Android: `./gradlew :androidApp:assembleDebug`
- iOS: open `iosApp/iosApp.xcodeproj` in Xcode and run

## License

[MIT](LICENSE)
