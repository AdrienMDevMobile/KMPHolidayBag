package m.adrien.kmpholiday.util

import androidx.compose.runtime.Composable

/** Shows light status bar icons while in composition (for screens with a dark background), restoring them after. */
@Composable
expect fun LightStatusBarIcons()
