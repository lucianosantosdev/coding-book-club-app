## What

<!-- What does this PR change, and why? -->

Closes #

## How

<!-- Short notes on the approach, plus screenshots/recordings for UI changes (Android and iOS). -->

## Checklist

- [ ] Branched from an up-to-date `main` (not committing to `main`)
- [ ] Tests written first (TDD); new/changed logic is covered
- [ ] Tests follow F.I.R.S.T. (no real network/time/randomness; fakes instead of mocks)
- [ ] Coverage ≥ 80% and not lowered (JaCoCo + SonarCloud quality gate)
- [ ] Clean Architecture respected (domain has no framework/SDK imports; UI only calls use cases)
- [ ] MVVM: one immutable `UiState`, stateless composables
- [ ] `./gradlew :shared:allTests :shared:jacocoTestCoverageVerification :androidApp:assembleDebug` passes
- [ ] Tested on Android and iOS (for UI or platform changes)
- [ ] User-facing strings in resources, apostrophes and quotes not escaped
- [ ] Docs updated if behaviour or architecture changed (user stories, system design, CLAUDE.md)
