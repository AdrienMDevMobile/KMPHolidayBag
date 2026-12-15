package m.adrien.kmpholiday.domain.repository

import kotlinx.coroutines.flow.Flow
import m.adrien.kmpholiday.domain.HolidayBagReminderPreviews

interface HolidayBagReminderPreviewsRepository {
    fun get(): Flow<HolidayBagReminderPreviews>
}
