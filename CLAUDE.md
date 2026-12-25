# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project

Kotlin Multiplatform (Compose Multiplatform) app targeting Android, iOS, and Desktop (JVM). It helps users
track packing lists ("holiday bag reminders") for trips, with checkable items and a per-trip duration.
Single module: `composeApp`.

## Common commands

Run all commands from the repo root.

- Desktop app: `./gradlew :composeApp:run`
- Android debug build: `./gradlew :composeApp:assembleDebug`
- iOS: open `/iosApp` in Xcode and run from there (Compose UI is shared, but the iOS app entry point/SwiftUI shell lives here)
- JVM unit tests: `./gradlew :composeApp:jvmTest`
- All tests (all targets): `./gradlew :composeApp:allTests`
- Single test class (JVM): `./gradlew :composeApp:jvmTest --tests "m.adrien.kmpholiday.ComposeAppCommonTest"`
- Android lint: `./gradlew :composeApp:lint`
- Full check (tests + lint): `./gradlew :composeApp:check`

Common (`commonTest`) tests run on the JVM target via `jvmTest`; there's also `iosSimulatorArm64Test` for iOS
and `connectedAndroidTest` for on-device/emulator Android instrumentation tests.

Android is the primary development/testing target — assume that's the platform in use unless told otherwise.
Write tests for new logic: ViewModel logic in `commonTest` (with fakes, see
`view/holidayBag/FakeHolidayBagReminderRepository.kt`), Room repository logic in `jvmTest`
(`HolidayBagReminderRepositoryTest`, in-memory DB via `BundledSQLiteDriver`).

Never launch the app yourself if not requested (`./gradlew :composeApp:run`, installing/running the Android build, opening
Xcode and running the iOS app, etc.). Verify changes via compiling, `jvmTest`/`allTests`, `lint`/`check`, and
code review instead; leave manual/visual verification to the user.

Write code comments and commit messages in English (a few legacy French comments exist in the data layer;
don't follow that precedent for new code).

## Architecture

### expect/actual platform split

The app compiles for `androidMain`, `iosMain`, `jvmMain`, sharing everything possible in `commonMain`.
Platform-specific behavior is implemented via Kotlin's `expect`/`actual` mechanism in matching file paths
across source sets (e.g. `util/PlatformUtils.kt`, `util/ScreenKeepOn.kt`,
`data/impl/db/HolidayBagReminderDatabaseFactory.kt`, `data/impl/SettingsRepositoryImpl.kt`,
`di/KoinInitializer.kt`). When adding a new platform-dependent capability, follow this same pattern: declare
`expect` in `commonMain`, implement `actual` in each of the three platform source sets.

Each platform's entry point wires up Koin and any context-dependent singletons before rendering `App()`:
- Android (`HolidayApplication.kt`, not `MainActivity`, so it runs once per process and survives rotation):
  `HolidayBagReminderDatabaseFactory.init(context)` and `SettingsRepositoryImpl.init(context)` (the Room
  database and DataStore settings need a `Context`), then `initKoin()`.
- JVM (`main.kt`): just `initKoin()`, then opens a Compose `Window`.
- iOS (`MainViewController.kt`): equivalent Koin init before returning the UIViewController.

### Dependency injection (Koin)

- `di/AppModule.kt` (`appModule`) declares everything platform-agnostic: repositories that don't need a
  platform context, and ViewModels that don't need `SavedStateHandle`.
- Each platform has its own module (`createAndroidModule()`, `createIosModule()`, `createJvmModule()`) for
  what can't live in common code — e.g. `SettingsRepository` (needs platform storage) and
  `HolidayBagReminderViewModel` (needs `SavedStateHandle`, currently only wired on Android).
- `initKoin()` in each platform's `KoinInitializer.kt` starts Koin with `appModule + create<Platform>Module()`.

### Domain layer

- `domain/` holds pure data classes and repository interfaces (`HolidayBagReminderRepository`,
  `SettingsRepository`, `HolidayBagReminderPreviewsRepository`) — no platform or framework dependencies.

### Data layer

- Trips and their items are stored in a Room database (`data/impl/db/`: `AppDatabase`, entities,
  `HolidayBagReminderDao`, `HolidayBagReminderDbConverter` for entity <-> domain). The database is built per
  platform by the `expect object HolidayBagReminderDatabaseFactory`, and is persisted on all three platforms.
- `HolidayBagReminderDatabaseSeeder.ensureSeeded()` fills an empty database once from the built-in templates
  (`StaticDatas.listOfHolidayBagReminder`). Only the two `get()` methods (`HolidayBagReminderRepositoryImpl`,
  `HolidayBagReminderPreviewsRepositoryImpl`) call it: every write happens after the screen has loaded the
  trip via `get()`. A new write path that can run before any `get()` must seed first.
- `HolidayBagReminderRepositoryImpl` reads and writes the database directly: checking items, duration, reset,
  and item editing (`edit()` for quantity / fixed-quantity flag, `deleteItem()`). Adding items and renaming
  trips aren't implemented yet.
- `SettingsRepositoryImpl` is `expect`/`actual` (DataStore on Android).

### View layer

Organized by screen under `view/<screen>/`, each with a `ViewModel`, a `Screen` composable, and a
`value/` subpackage for UI state classes and domain-to-UiState converters (e.g.
`view/holidayBag/value/HolidayConverterExt.kt`). Reusable pieces for a screen go in a `component/`
subpackage (e.g. `view/holidayBag/component/`). Cross-screen shared composables live in `view/shared/`
(`LoadingPage`, `ErrorPage`, `NavigationEvent`).

ViewModels expose a single `StateFlow<XxxUiState>` (sealed class: `Loading` / `Value` / `Error`) built by
combining repository flows via `stateIn(... SharingStarted.WhileSubscribed(5_000) ...)`, plus a separate
`StateFlow<List<NavigationEvent>>` for one-off navigation events (see `HolidayBagReminderViewModel`).

### Navigation

Type-safe Compose Navigation defined in `App.kt` using `@Serializable` route objects (`Holidays`,
`Holiday(holidayId)`, `Settings`) and a single `NavHost`.

### Strings

UI strings are in Compose Multiplatform resources (`composeApp/src/commonMain/composeResources/values/strings.xml`),
not hardcoded in composables — add new user-facing text there. That default file is French; English
translations go in `values-en/strings.xml` (add every new string to both). `androidMain/res/values/strings.xml` only
holds the Android app name.
