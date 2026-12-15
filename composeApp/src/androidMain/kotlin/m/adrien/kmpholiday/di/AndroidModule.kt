package m.adrien.kmpholiday.di

import m.adrien.kmpholiday.data.impl.SettingsRepositoryImpl
import m.adrien.kmpholiday.domain.repository.SettingsRepository
import m.adrien.kmpholiday.view.holidayBag.HolidayBagReminderViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

fun createAndroidModule() = module {
    viewModelOf(::HolidayBagReminderViewModel)
    
    single<SettingsRepository> {
        SettingsRepositoryImpl()
    }
}
