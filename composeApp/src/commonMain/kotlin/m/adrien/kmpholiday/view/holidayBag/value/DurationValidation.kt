package m.adrien.kmpholiday.view.holidayBag.value

import kmpholiday.composeapp.generated.resources.Res
import kmpholiday.composeapp.generated.resources.error_duration_invalid_number
import kmpholiday.composeapp.generated.resources.error_duration_negative
import kmpholiday.composeapp.generated.resources.error_duration_too_long
import org.jetbrains.compose.resources.StringResource

// Upper bound keeps quantity * duration far from Int overflow (which would show negative quantities).
// Also written in error_duration_too_long: change both together.
const val MAX_DURATION_DAYS = 365

// Single duration rule for the header field and the reset dialog. Null when valid.
fun durationError(duration: String): StringResource? {
    val days = duration.toIntOrNull() ?: return Res.string.error_duration_invalid_number
    return when {
        days < 0 -> Res.string.error_duration_negative
        days > MAX_DURATION_DAYS -> Res.string.error_duration_too_long
        else -> null
    }
}
