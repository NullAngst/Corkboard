# Maintenance

How to check Corkboard every couple of months, or right after a new Android version lands on your phone. It takes about an hour, plus a day of normal use.

Last checked: not yet

## What can go stale

* The build tools: the Android Gradle Plugin in `build.gradle.kts`, the Gradle wrapper, the Actions versions in `.github/workflows/build.yml`, and the two test libraries in `app/build.gradle.kts`. Dependabot opens a pull request for each. Left alone, the build stops working one day.
* `compileSdk` and `targetSdk` in `app/build.gradle.kts`. Behind the newest Android, new versions treat Corkboard as an old app.
* Swipe down for notifications, in `Shade.kt`. It calls a hidden API, `StatusBarManager.expandNotificationsPanel()`, and Google can block it in any release. Corkboard notices when the call fails, but not when the call works and the shade stays shut.
* Themed icons, in `IconRenderer.kt`. They read each app's monochrome layer and the wallpaper colors (`system_accent1_100`, `system_neutral1_800`, `system_neutral2_700`). When one of those changes, icons stop being tinted and nothing crashes.
* Notification dots, in `Dots.kt`. They depend on how Android grants Notification access.
* Private space, in `PrivateSpace.kt`. Android has changed what launchers get to see of it in every version so far. If this breaks badly, private apps could show where they shouldn't.
* What other apps can see of Corkboard, in `ScreenPrivacy.kt`. A new Android version can add another way in.
* The coming-home animation, in `EnterAnimation.kt`. Its timing depends on Android's own transition.
* The Spanish and German texts. They were machine translated and nobody has checked them yet.

## Every couple of months

### On GitHub

1. Open the Pull requests tab and merge every Dependabot pull request whose **build** check is green. None should be left open.
2. Look up the newest stable API level at developer.android.com/about/versions. It should match `compileSdk` and `targetSdk`. If it's higher, do "When a new Android version is out" below.

### Getting a build on the phone

3. Export a backup in Launcher settings, Export layout. It says "Layout exported".
4. Make a release (see "Making a release" in `README.md`) and install it over the current version. It installs as an update. The debug APK from the check job has another signature, so it only goes on a phone without Corkboard.
5. Import the backup from step 3. It says "Layout restored", and the home screen looks the same apart from widgets, which ask to be set up again.
6. Use it as your home screen for a day, and go through the rest meanwhile.

### Home screen

7. Install an app, then uninstall it. It shows up on the home screen and in the drawer, then goes from both.
8. Update an app that sits in the dock. Its icon is still there afterwards.
9. Run `adb shell pm disable-user --user 0 PACKAGE` for an app in the dock, then `adb shell pm enable PACKAGE` within two minutes. The icon keeps its spot. Disabled for longer than that, it goes.
10. Put an app that offers a choice of its own icon in the dock, and change the icon in the app. It keeps its spot and shows the new icon.
11. Hold an app over another one and drop it, then drag one back out. A folder forms, then turns back into an app.
12. Drop an app on a taken cell. The neighbors slide aside.
13. Toss an app fast onto the middle of another one. It goes back to its spot and never vanishes.
14. Drag an app to Remove, and another one to Uninstall. The first leaves the home screen. The second opens Android's own dialog, and its icon stays until the app is gone.
15. Remove an icon and a widget, and tap Undo each time. Both come back in place, the widget without a new setup. Without Undo, the bar goes after five seconds.
16. Long-press between two icons, then on an icon. The home menu opens, then the icon's menu with its app shortcuts on top.
17. Swipe between pages, and put a second finger down and lift the first one halfway. The page doesn't jump.
18. Open an app and press Home. The dock and icons rise and fade in, bottom rows first, and end exactly in place. With Remove animations on in Android's accessibility settings, they're just there.
19. Swipe down in the middle of the screen. The notification shade opens, and "Swipe down for notifications" isn't greyed out in Launcher settings.
20. Turn the phone sideways. The home screen stays upright, and follows only with "Allow home screen rotation" on.

### Drawer

21. Scroll down, then type the first letters of an app. The list jumps to the top and apps whose name starts with those letters come first. Enter opens the top one, and does nothing with an empty box.
22. Tap the top-left app, with and without a search typed. It opens both times.
23. Long-press an app while the keyboard is up. The keyboard goes away and the whole menu can be reached.
24. Hold one of its app shortcuts and drag it. The drawer closes and the shortcut can be placed.
25. Open the drawer in landscape or on a tablet. It has more columns than in portrait.

### Widgets and shortcuts

26. Open Widgets. The list is there at once, the pictures follow, and the rows don't move while they load.
27. Add a widget, resize it to the full width and back down, and remove it. With gesture navigation, the handles by the screen edges resize and don't trigger Android's back gesture.
28. In Chrome, open a page and pick Add to home screen. Corkboard's own dialog names Chrome. Cancel adds nothing, Add places the icon.

### Icons and look

29. Edit icon on an old square icon. Auto fills the shape, and picking another Shape leaves only that one selected.
30. Turn on Themed icons and scroll the drawer. Google's apps are tinted, and generated icons read as a logo. Change the wallpaper, and they re-tint when you come back.
31. Change the theme and the icon shape. Everything follows at once.
32. Reboot and time the first home screen, then again with Icon cache size set to Off. The cache makes a difference you can see.
33. Switch the phone to Spanish, then German, and skim the settings and menus. No text is cut off.

### Work profile, if you have one

34. Pause and resume work apps in the Work tab. The icons go grey and back.

### Haptics and automatic backup

35. Open the drawer, lift an icon, make a folder, place an icon, push icons aside, flip a page while dragging and hover over Remove. Each one buzzes, and `adb shell dumpsys vibrator_manager` lists them as `finished`. Turn one switch off, and only that one goes still.
36. Open the backup folder. The newest `corkboard-auto-*.zip` is recent, and there are no more than you chose to keep. Back up now adds one.

### Privacy

37. Read the permission list in Launcher settings, Privacy. Every entry has a plain description.
38. Turn on Notification dots and allow access. A dot shows on an app with a notification and goes when you clear it, in both dot colors.
39. Turn dots off. They go at once, and Corkboard is no longer on Android's Notification access screen.
40. Turn on Most used apps, open one app three times and another once. The drawer's first row shows them in that order.
41. Turn it off and run `adb shell run-as io.github.nullangst.corkboard ls files` on a debug build. There is no `usage.json`.
42. With Private space off, open the drawer. There is no Private tab, and none of its apps are under Personal or Work.
43. Turn it on, and use Unlock, Lock and, on Android 16 or newer, Settings in the Private tab. Each does what it says. If the private space is set to hide while locked, the tab hides too.
44. Long-press a private app. There is no Edit icon, Rename, Hide or Add to home screen.
45. Set the private space to lock every time the phone locks, unlock it, then lock and unlock the phone. The Private tab says it's locked.
46. Record the screen and open the Private tab, unlocked. The recording is blank there.
47. Unzip the backup from step 3 and open `layout.json`. There is no `seen`, `autoBackupUri`, `shadeBroken` or `privateSpace` in it, and no key ending in the private profile's number (`adb shell dumpsys user` lists it).
48. Tap the drawer's search box with Gboard. It shows its incognito icon, since Corkboard asks keyboards not to learn.

When you're through, change the "Last checked" date at the top.

## When a new Android version is out

1. Check in the Android Gradle Plugin's release notes that the version in `build.gradle.kts` supports the new API level. If it doesn't yet, wait for Dependabot's bump.
2. Set `compileSdk` and `targetSdk` in `app/build.gradle.kts` to the new level.
3. Read that version's "Behavior changes: apps targeting Android N" page. These have hit launchers before: edge-to-edge, predictive back, broadcast receiver export flags, package visibility and background activity starts.
4. Look there for anything that touches these: `StatusBarManager`, `HapticFeedbackConstants`, themed icons, `LauncherApps.PinItemRequest`, `AppWidgetHost`, the storage access framework, `NotificationListenerService`, `Ranking.canShowBadge`, `LauncherApps.getLauncherUserInfo`, `LauncherUserInfo.getUserConfig`, `ACCESS_HIDDEN_PROFILES`, `setPendingIntentBackgroundActivityStartMode`, autofill, content capture and `setContentSensitivity`.
5. Open a pull request and wait for the check. It should go green.
6. Go through the phone checks above on the new version.

## If something is wrong

* A Dependabot bump of the Android Gradle Plugin fails: read its release notes at developer.android.com/build/releases/gradle-plugin, fix `app/build.gradle.kts` on the pull request's branch, and merge once it's green. Major versions sometimes change the build file's syntax.
* A bump of an Action fails: look for renamed inputs in that action's release notes.
* A bump of a test library fails: fix the test. Those libraries never reach the APK.
* The wrapper check fails right after a Gradle bump: rerun the job once, since it fetches new checksums from gradle.org. If it still fails, DON'T MERGE. `gradle-wrapper.jar` is not a real Gradle release.
* The library check fails: something added a library to the release APK. Find it with `bash ./gradlew :app:dependencies --configuration releaseRuntimeClasspath` and remove it. Add it to `allowed` in `.github/scripts/check_runtime_deps.sh` only if it's truly needed, and say why in `CHANGELOG.md`.
* Android refuses to install the new version over the old one: the signing key changed. Stop, and find the original keystore.
* The keystore is lost: no future APK can install over the current one. Export a backup, uninstall Corkboard, make a new keystore (see "Signing" in `README.md`), replace the four repo secrets, release, install, and import the backup.
* An icon goes too soon or too late after an app disappears: the wait is `MISSING_HOLD_MS` in `MissingApps.kt`.
* The top-left app in the drawer stops opening: something handed a drawer cell new layout params. The adapter may only change a cell's height. See v3.2.0 in `CHANGELOG.md`.
* The shade doesn't open: see how other open-source launchers such as Lawnchair do it now, and port the fix. If nobody has one, set `swipeDown` to off by default in `Settings` in `LayoutStore.kt`.
* Icons stay hidden too long after Home: lower `ENTER_WAIT_MS` in `EnterAnimation.kt`. The speed is `ENTER_DURATION_MS` and the two row delays next to it.
* Generated themed icons come out as blobs or inverted plates: adjust `generateMono` in `IconRenderer.kt`. The contrast curve (0.3 to 0.7) and the white backdrop for old icons are the two knobs. Compare with Pixel Launcher if you can.
* Pixel Launcher themes an app that Corkboard can't: if Android made that look a public API, use it in `IconRenderer.kt`.
* Haptics show up as `cancelled_superseded` in `dumpsys`: another effect cut them off. Make sure the view's own long-press buzz is off, like in `IconView.kt`.
* Automatic backup shows an error: pick the folder again.
* A real backup is refused: it hit a limit near the bottom of `LayoutStore.kt` (4 MB for the layout, 4 MB per image, 64 MB unpacked in total, 4096 files). Raise the one it hit.
* A permission shows as "Not described in Corkboard yet": a new one got into the manifest. Find out why. If it belongs, describe it in `describe()` in `PrivacyActivity.kt` and in the tables in `README.md` and `PRIVACY.md`.
* The private space's Settings button does nothing: check the new version's notes for `ActivityOptions.setPendingIntentBackgroundActivityStartMode`.
* A private app shows anywhere but the Private tab: turn the Private space switch off and fix `PrivateSpace.kt` before the next release.

## When you change something

1. Open a pull request. The check builds the app and runs lint, the unit tests and the library check. All of it should be green.
2. If a test fails after a change you meant to make, fix the test in the same pull request and say why in `CHANGELOG.md`. If you didn't expect to touch that code, the change broke something: fix the code.
3. Add a test in `app/src/test/kotlin` for every bug in the solver, layout repair, or reading layouts and backups, so it can't come back.
4. Add or change a text in all three files: `values`, `values-es` and `values-de`. Lint fails the build otherwise.
5. Add an entry to `CHANGELOG.md`, even if it's only a dependency bump.
