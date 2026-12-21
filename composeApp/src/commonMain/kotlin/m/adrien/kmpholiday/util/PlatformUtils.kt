package m.adrien.kmpholiday.util

/**
 * Returns true if the current platform is JVM (desktop)
 */
expect fun isJvm(): Boolean

/** Platform the app runs on, provided by each platform's Koin module. */
enum class AppPlatform { ANDROID, IOS, DESKTOP }
