---
name: readme-screenshots
description: Regenerate the French README of KMPHolidayBag - retake the Android emulator screenshots in docs/screenshots/ and update the app description and skills sections when features changed. Use when the user asks to refresh the README, its screenshots, or the app presentation.
---

# Regenerate README screenshots and description

The README is written in French, for recruiters and developers: it showcases the author's skills, with
AI-assisted development highlighted first. Write README text in French, using noun phrases in bullet lists
("Pilotage d'un agent…", not "Je pilote…"). No roadmap section, no author section, no e-mail.

This skill is an explicit request to launch the app on an emulator, as an exception to the CLAUDE.md
"never launch the app" rule. Do not commit: leave the changes for the user to review.

## 1. Before starting, ask the user

- Should the Settings screen get a screenshot? It was excluded on 2026-12-23, to be discussed again next time.
- Has anything changed in the screens to capture, or in the skills to highlight?

## 2. Screenshots

The app UI is English only (no `values-fr`); screenshots are taken as-is.

1. Build: `./gradlew :composeApp:assembleDebug`.
2. Start the `Pixel_8` AVD in the background (`~/Library/Android/sdk/emulator/emulator -avd Pixel_8 -no-snapshot-save -no-boot-anim`),
   then wait until `adb shell getprop sys.boot_completed` returns `1`.
3. `adb install -r composeApp/build/outputs/apk/debug/composeApp-debug.apk`, then
   `adb shell pm clear m.adrien.kmpholiday` for a clean seed (built-in templates).
4. Clean status bar via demo mode: `adb shell settings put global sysui_demo_allowed 1`, then broadcast
   `com.android.systemui.demo` with `command enter`, `clock -e hhmm 1000`, `battery -e level 100 -e plugged false`,
   `notifications -e visible false`.
5. `adb shell am start -n m.adrien.kmpholiday/.MainActivity`. Navigate with `ui_state` + taps (read bounds from
   the hierarchy; don't hardcode coordinates from a previous run).
6. Capture with `adb exec-out screencap -p > docs/screenshots/<name>.png`:
   - `liste.png`: holidays list, right after launch.
   - `voyage.png`: open "Plage", set the duration to 7 days (pencil icon, type, check icon) so the quantities
     scale, check the first 3 items (wait ~1.5 s between taps for the vanish animation), scroll down so both
     unchecked and dimmed checked items are visible.
7. Look at each PNG before keeping it. Exit demo mode (`command exit`) and close the emulator by killing the background
   session started in step 2 (`adb emu kill` hung on this setup).

## 3. Description

Compare the README with the current app and update what is outdated:
- Features: `composeResources/values/strings.xml`, screens under `view/`, git log since the last README change
  (`git log --oneline -- README.md` gives that point).
- Technical skills: CLAUDE.md architecture section, `build.gradle.kts` dependencies, tests.
- AI-assisted skills: CLAUDE.md, `.claude/skills/`, plugins used (mattpocock-skills, ponytail).
- Only list what is implemented; describe the animation in text (no GIF).

Images use relative paths (`docs/screenshots/...`) so GitHub renders them; keep the 250 px HTML table.

## 4. Verify

All README links point to existing files, and the images open. Report what changed and what was not checked.
