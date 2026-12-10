import SwiftUI
import Shared

@main
struct iOSApp: App {
    init() {
        // Firebase (from GoogleService-Info.plist) and Koin.
        AppInitializerKt.startApp()
    }

    var body: some Scene {
        WindowGroup {
            ContentView()
        }
    }
}
