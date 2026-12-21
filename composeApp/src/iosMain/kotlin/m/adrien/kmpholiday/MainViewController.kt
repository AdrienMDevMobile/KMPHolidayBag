@file:Suppress("unused")

package m.adrien.kmpholiday

import androidx.compose.ui.window.ComposeUIViewController

// Koin is started once in iOSApp.init (Swift): this function can run again when SwiftUI
// recreates the view, and startKoin throws if called twice.
fun MainViewController() = ComposeUIViewController {
    App()
}
