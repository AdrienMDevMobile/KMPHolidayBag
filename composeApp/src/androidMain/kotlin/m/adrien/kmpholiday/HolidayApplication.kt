package m.adrien.kmpholiday

import android.app.Application
import m.adrien.kmpholiday.data.impl.SettingsRepositoryImpl
import m.adrien.kmpholiday.data.impl.db.HolidayBagReminderDatabaseFactory
import m.adrien.kmpholiday.di.initKoin

// Process-wide setup lives here, not in MainActivity: onCreate runs again on every configuration
// change (rotation, dark mode...), and startKoin throws if called twice.
class HolidayApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        HolidayBagReminderDatabaseFactory.init(this)
        SettingsRepositoryImpl.init(this)
        initKoin()
    }
}
