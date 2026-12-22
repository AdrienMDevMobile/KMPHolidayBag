package m.adrien.kmpholiday.util

import androidx.compose.runtime.Composable
import platform.UIKit.UIAccessibilityAnnouncementNotification
import platform.UIKit.UIAccessibilityIsVoiceOverRunning
import platform.UIKit.UIAccessibilityPostNotification

@Composable
actual fun rememberIsScreenReaderEnabled(): () -> Boolean = { UIAccessibilityIsVoiceOverRunning() }

@Composable
actual fun rememberAccessibilityAnnouncer(): (String) -> Unit =
    { text -> UIAccessibilityPostNotification(UIAccessibilityAnnouncementNotification, text) }
