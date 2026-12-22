package m.adrien.kmpholiday.util

import android.content.Context
import android.view.accessibility.AccessibilityManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView

@Composable
actual fun rememberIsScreenReaderEnabled(): () -> Boolean {
    val context = LocalContext.current
    return remember(context) {
        val manager = context.getSystemService(Context.ACCESSIBILITY_SERVICE) as AccessibilityManager
        // Touch exploration is what TalkBack (and similar screen readers) turn on.
        { manager.isEnabled && manager.isTouchExplorationEnabled }
    }
}

@Composable
actual fun rememberAccessibilityAnnouncer(): (String) -> Unit {
    val view = LocalView.current
    // Deprecated on API 36 in favour of live regions, which is exactly what left an unlabeled node here.
    @Suppress("DEPRECATION")
    return remember(view) { { text: String -> view.announceForAccessibility(text) } }
}
