package m.adrien.kmpholiday.view.holidayBag.component

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.runtime.snapshots.SnapshotStateMap
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import m.adrien.kmpholiday.view.holidayBag.value.ItemInBagUiState

private const val VANISH_ANIMATION_DURATION_MS = 300

// A check toggle that is animating out (or waiting for the repository to reflect it).
internal class PendingCheck(val target: Boolean) {
    val progress = Animatable(0f)
    var job: Job? = null
    // Set when the user re-toggles the same item mid-animation: the change is abandoned, not committed.
    var revoked = false
}

// Where focus should land once a toggled row vanishes: the row just below it before the resort,
// else the row just above. Rows that are themselves vanishing (`skip`) are passed over.
internal fun focusTargetAfterToggle(ids: List<String>, toggledId: String, skip: Set<String>): String? {
    val index = ids.indexOf(toggledId)
    if (index < 0) return null
    val below = ids.drop(index + 1).firstOrNull { it !in skip }
    return below ?: ids.take(index).lastOrNull { it !in skip }
}

// `latestItems` and `onCommit` are read when the animation ends, so they must return the latest values.
internal fun onCheckToggled(
    pending: SnapshotStateMap<String, PendingCheck>,
    scope: CoroutineScope,
    id: String,
    checked: Boolean,
    latestItems: () -> List<ItemInBagUiState>,
    onCommit: (String, Boolean) -> Unit,
) {
    val existing = pending[id]
    if (existing != null) {
        // Already committed and waiting for the repository: the row is invisible, ignore taps.
        if (existing.job?.isActive != true) return
        // Re-toggle mid-animation: the user went back to the original state, so nothing to write.
        existing.revoked = true
        existing.job?.cancel()
        pending.remove(id)
        return
    }
    val check = PendingCheck(checked)
    pending[id] = check
    check.job = scope.launch {
        try {
            check.progress.animateTo(1f, animationSpec = tween(VANISH_ANIMATION_DURATION_MS))
        } finally {
            // In a finally so leaving the screen mid-animation still persists the user's tap.
            if (!check.revoked && latestItems().any { it.id == id }) {
                onCommit(id, checked)
            }
        }
    }
}
