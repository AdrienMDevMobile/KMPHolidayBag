package m.adrien.kmpholiday.view.shared.theme

import m.adrien.kmpholiday.domain.HolidayCategory

/** Look of a trip: picks both its background scene and its day/night colors (see HolidayThemeColors). */
enum class HolidayTheme { Beach, Ski, Dance, Wood }

/** What the ViewModel hands to the view for a trip. Colors are resolved in the view from [theme]. */
data class HolidayPalette(val emoji: String, val theme: HolidayTheme) {
    companion object {
        val Beach = HolidayPalette("🏖", HolidayTheme.Beach)
        val Ski = HolidayPalette("⛷", HolidayTheme.Ski)
        val Dance = HolidayPalette("💃", HolidayTheme.Dance)
        val Other = HolidayPalette("🧳", HolidayTheme.Wood)
    }
}

fun HolidayCategory.toPalette(): HolidayPalette = when (this) {
    HolidayCategory.Beach -> HolidayPalette.Beach
    HolidayCategory.Ski -> HolidayPalette.Ski
    HolidayCategory.Dance -> HolidayPalette.Dance
    HolidayCategory.Other -> HolidayPalette.Other
}
