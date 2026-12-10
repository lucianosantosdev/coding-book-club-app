package dev.lssoftware.bookclub.core.di

import dev.gitlive.firebase.Firebase
import dev.gitlive.firebase.initialize

/**
 * iOS startup, called once from the Swift `App` init. Configures the default Firebase app from
 * `GoogleService-Info.plist` (not committed; see CONTRIBUTING.md), then starts Koin.
 */
fun startApp() {
    Firebase.initialize()
    initKoin()
}
