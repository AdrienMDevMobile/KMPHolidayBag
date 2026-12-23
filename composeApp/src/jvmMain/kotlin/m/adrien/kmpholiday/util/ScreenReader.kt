package m.adrien.kmpholiday.util

import androidx.compose.runtime.Composable

// shortcut: no portable screen reader detection on desktop; keyboard focus covers Desktop users.
@Composable
actual fun rememberIsScreenReaderEnabled(): () -> Boolean = { false }

// shortcut: no announcement on desktop; upgrade if Desktop screen reader support becomes a goal.
@Composable
actual fun rememberAccessibilityAnnouncer(): (String) -> Unit = {}
