import SwiftUI
import ComposeApp

@main
struct iOSApp: App {
    init() {
        // Kotlin's initKoin() is exported as doInitKoin() (Swift reserves the "init" prefix).
        KoinInitializerKt.doInitKoin()
    }

    var body: some Scene {
        WindowGroup {
            ContentView()
        }
    }
}
