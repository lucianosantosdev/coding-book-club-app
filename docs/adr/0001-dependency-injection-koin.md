# 0001. Dependency injection: Koin

- **Status:** Accepted
- **Date:** 2026-12-10
- **Issue:** #47

## Context

The app follows Clean Architecture and SOLID's dependency inversion. Every class gets its collaborators through its
constructor, and use cases, ViewModels and repositories must be unit-testable in `commonTest` with hand-written fakes.
Something has to build the object graph on Android and iOS from shared code, and provide ViewModels to
Compose Multiplatform screens.

The project targets Android and iOS only, with Compose Multiplatform UI and `androidx.lifecycle` ViewModels.

## Decision

Use **[Koin](https://insert-koin.io/)** for dependency injection, from `commonMain`.

- **Constructor injection everywhere.** Classes don't know Koin exists. They declare their dependencies as constructor
  parameters.
- **The domain layer has no Koin imports.** Use cases, entities and repository interfaces stay pure Kotlin.
- **Koin modules live at the edges.** Each feature declares its module (e.g. `clubModule`) next to its data and
  presentation code. A `core` module provides shared building blocks (Firebase instances, `Clock`, dispatchers).
  The app modules are assembled in one place and started with `startKoin` from the platform entry points.
- **ViewModels** are declared with `viewModelOf(::XxxViewModel)` and resolved in the `XxxRoute` composable with
  `koinViewModel()`. `XxxScreen` composables never touch Koin.
- **No service locator in business code.** Never call `get()` or `inject()` outside module definitions and route
  composables.
- **Tests don't use Koin.** Unit tests build the subject by hand with fakes. A single `verify()` / `checkModules`
  test makes sure the graph resolves.
- DI modules are excluded from coverage, as already listed in `coverageExclusions`.

## Alternatives considered

- **Manual DI** (hand-written factories / a composition root). It needs no library and makes the graph explicit,
  but it means boilerplate for ViewModel scoping on both platforms, and it grows with every feature. The constructor-injection
  rule keeps the cost of moving to manual DI low if we ever need to.
- **kotlin-inject / Metro** (compile-time DI). These give graph checks at compile time, but they add KSP or compiler
  plugin setup on Kotlin/Native, and there's less KMP and Compose ViewModel guidance for outside contributors.
  Koin is the most familiar option for a community project.

## Consequences

- An unresolved dependency fails at runtime rather than at compile time. The module verification test reduces this risk.
- Adding a feature means adding one Koin module and registering it in the module list.
- Domain code stays free of the framework, so replacing Koin later only touches modules and entry points.
