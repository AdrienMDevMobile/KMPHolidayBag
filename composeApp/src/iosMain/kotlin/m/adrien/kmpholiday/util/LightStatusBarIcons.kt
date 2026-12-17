package m.adrien.kmpholiday.util

import androidx.compose.runtime.Composable

@Composable
actual fun LightStatusBarIcons() {
    // shortcut: no-op on iOS, the status bar style belongs to the hosting UIViewController; wire it there if iOS
    // users report dark icons on the wood.
}
