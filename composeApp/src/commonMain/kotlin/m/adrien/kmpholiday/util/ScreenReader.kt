package m.adrien.kmpholiday.util

import androidx.compose.runtime.Composable

/**
 * Returns a check telling whether a screen reader (TalkBack, VoiceOver) is currently running.
 * The check is a lambda so it reflects the state at call time, not at composition time.
 */
@Composable
expect fun rememberIsScreenReaderEnabled(): () -> Boolean

/**
 * Returns a function that makes the screen reader speak the given text, without adding a node
 * to the accessibility tree (a hidden live region would be reached by swiping, as "unlabeled").
 */
@Composable
expect fun rememberAccessibilityAnnouncer(): (String) -> Unit
