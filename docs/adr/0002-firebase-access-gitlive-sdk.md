# 0002. Firebase access from common code: GitLive `firebase-kotlin-sdk`

- **Status:** Accepted
- **Date:** 2026-12-10
- **Issue:** #47

## Context

Firebase (Auth, Firestore, Storage, Functions, Cloud Messaging) is the backend. Repositories and data sources should
be written once and tested once. JaCoCo only measures JVM code (`commonMain` + `androidMain`), so logic placed in
`iosMain` can't count toward the 80% coverage gate.

The official Firebase SDKs are platform-specific: Kotlin/Java for Android, Swift/Objective-C for iOS.

## Decision

Use **[GitLive `firebase-kotlin-sdk`](https://github.com/GitLiveApp/firebase-kotlin-sdk)** to call Firebase from
`commonMain`.

- **Only the data layer imports GitLive** (`dev.gitlive.firebase.*`). Remote data sources wrap it, DTOs are
  `@Serializable` classes in the data layer, and mappers turn them into domain models. GitLive and DTO types never
  reach domain or presentation code.
- **Repositories depend on small data-source interfaces**, so they can be tested in `commonTest` with fakes and
  don't need a Firebase instance.
- **Firebase instances are provided by DI** (`Firebase.auth`, `Firebase.firestore`, and so on in the core Koin
  module; see [ADR-0001](0001-dependency-injection-koin.md)). They're never created inside business code.
- **Native configuration stays native.** `google-services.json` and the Google services Gradle plugin on Android,
  and `GoogleService-Info.plist` with `FirebaseApp.configure()` in the Swift host on iOS. GitLive uses whichever
  native SDK each platform has initialised.
- **Gaps are filled behind interfaces.** If GitLive lacks an API we need, declare an interface in common code and
  implement it with the native SDK per platform (`expect`/`actual` or DI-provided), keeping that code as thin as
  possible.
- **Firestore offline persistence** is turned on through GitLive's settings at startup.

## Alternatives considered

- **Official platform SDKs behind common interfaces.** These give full, day-one API coverage, but every remote data
  source is written twice (Kotlin for Android, Kotlin/Native against the iOS SDK). The iOS half can't be measured by
  JaCoCo, and it doubles the testing effort. This option stays available as the fallback for individual gaps.
- **Firebase REST APIs through Ktor.** This works everywhere, but it loses realtime listeners, offline persistence
  and the Auth SDK flows, all of which the product depends on.

## Consequences

- One shared data layer: written once, tested in `commonTest`, and counted in coverage.
- GitLive is a community wrapper and trails the native SDKs. We pin versions in `libs.versions.toml` and check
  release notes when upgrading the Firebase BoM / iOS pods it depends on.
- iOS still needs the Firebase iOS SDK linked into the app (through Swift Package Manager or CocoaPods). How it's
  linked is decided in the Firebase setup (#48).
- Some features (e.g. App Check, specific Auth providers like Apple or Google sign-in UI) may need platform code.
  That code goes behind interfaces, per the gap rule above.
