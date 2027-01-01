# Changelog

Format: [Better Changelogs](https://github.com/NullAngst/Better_Changelogs)

## 2027.01.01 - v3.6.0 - Privacy and security, drawer search, bug fixes - Release [here](https://github.com/NullAngst/Corkboard/releases/tag/v3.6.0)

* SECURITY: Fixed any app on Android 12 to 14 being able to keep Corkboard busy rebuilding the home screen. It listened for profile messages that those versions let any app send.
* SECURITY: Fixed backups carrying things a restore never uses: a list of every app on the phone, the backup folder, the privacy switches and, where swipe down for notifications had failed, the exact phone and Android build. They're left out now. Backups made before this still have them, and still restore.
* SECURITY: Fixed private space apps counting as work apps if Android failed to say which kind of profile they're in. That would have put them in the layout and in backups. They're left out until Android answers.
* SECURITY: Fixed a shortcut name full of line breaks pushing the name of the app that's asking out of the "Add to home screen?" dialog.
* SECURITY: Fixed a small zip file that unpacks to gigabytes keeping the phone busy when imported as a backup. Anything over 64 MB unpacked is refused.
* Added a request to keyboards not to learn from what you type in Corkboard. Autofill services, spell checkers and Android's content capture are kept away from its screens too.
* Added protection for the open Private tab. It's blank in screen recordings and screen sharing, and accessibility services that aren't accessibility tools can't read it. TalkBack still can.
* Added a message when nothing matches a search, in the drawer and the widget picker.
* Fixed the drawer's search showing the end of the results if you had scrolled down before typing. Switching tabs and opening the drawer again go back to the top too.
* Fixed Enter in an empty drawer search opening the first app in the list.
* Fixed the widget picker freezing while it loads every preview, and crashing on an oversized one. Previews load one by one now.
* Fixed an app with a broken or oversized icon being able to crash the home screen on every start. It gets Android's default icon.
* Fixed an app that's installed or uninstalled while you drag an icon leaving a dead icon behind, or two icons in one spot.
* Fixed Remove on a "Can't load widget" box doing nothing after an Undo.
* Fixed removing one pinned shortcut breaking the same app's other ones if Android couldn't list them at that moment.
* Fixed pages and the drawer jumping when a second finger touches the screen or lifts during a swipe, and a swipe being cut off when an empty page is cleaned up.
* Fixed phones set to a right-to-left language: Remove and Uninstall were swapped, long-press menus opened on the wrong side, and the letter strip covered icons.
* Fixed a layout without its Apps button leaving no way to open the drawer. The button comes back.
* Fixed the most used counts staying on the phone when a damaged layout file had reset the switch to off.
* Changed the widget picker's search to ignore accents, like the drawer's.
* Changed typing in the drawer's search to no longer sort every app again for each letter.
* Changed release builds to start without cached files from earlier runs.
* Changed README.md and maintenance.md to the current Better Changelogs layout.

Why: a full review for bugs, security and privacy. All of these came from reading the code, none from a report.

## 2026.12.30 - v3.5.0 - Keyboard covering menus, vanishing icons - Release [here](https://github.com/NullAngst/Corkboard/releases/tag/v3.5.0)

* Fixed the keyboard covering the long-press menu in the drawer. Opening any menu puts the keyboard away now, and what you typed in the search stays.
* Fixed an app's icon being deleted from the dock, home screen or a folder when the app was missing from Android's app list for only a moment. Unless Android reports an uninstall, an app has to stay missing for two minutes before its icon goes. Pinned shortcuts work the same way.
* Fixed an app losing its spot when it changes its own icon. Apps do that by switching to another launcher entry, which looked like one app leaving and a new one arriving. The new entry now takes over the spot, folder, custom icon, name and hidden state.
* Changed what happens when an app that already has an icon out adds a second launcher entry. It goes to the drawer only, instead of also landing on the home screen.
* Changed disabling an app in Android's settings to take up to two minutes to clear its icon. Uninstalling still clears it right away.

Why: two reports from a user. The keyboard one was on video. The other was a dock icon that kept vanishing on a Samsung phone, which I couldn't reproduce, so these are the two ways I found in the code for an icon to go without anyone removing it.

## 2026.12.23 - v3.4.0 - Bug fixes, changelog format - Release [here](https://github.com/NullAngst/Corkboard/releases/tag/v3.4.0)

* Fixed an icon landing off the left edge of the screen, gone until a restart, when it was dropped fast onto the middle of another icon. It now goes back to where it was, like any other drop too quick to make a folder.
* Fixed app shortcuts not dragging out of a menu opened in the drawer. The drawer closes and you can place the shortcut, same as an app.
* Fixed an item going back to its old page when you let go right after a page flip without moving again.
* Fixed an item being lost if the app under it was uninstalled right before you dropped it there to make a folder.
* Fixed Edit icon, Shape showing two choices selected after you picked a new one.
* Fixed Edit icon, Themed look saving "Your image" with no image after you backed out of the picker, which left that app unthemed.
* Fixed pinned shortcuts staying blank and the Private tab staying missing after making Corkboard the default home app, until it restarted.
* Fixed Export layout saved over a longer file leaving the end of the old file in place, which other zip tools can read as a damaged or an older backup.
* Fixed automatic backup set to "after changes" skipping a change made while another backup was still being written.
* Fixed daily, weekly and monthly backups stopping if the last one ran while the phone's clock was set ahead.
* Fixed Undo bringing an item back without its custom icon if an app was installed or removed while the Undo bar was up.
* Fixed the last widgets in the picker sitting behind the keyboard while you search.
* Fixed the last column of an open folder getting cut off on narrow screens and with a large Display size.
* Fixed the Home button leaving the Rename and "Work apps are paused" dialogs open.
* Fixed the Icon size slider not saving when moved with TalkBack or a keyboard.
* Fixed pages jumping back for a moment when a widget updated in the middle of a swipe.
* Fixed icons starting to slide aside up to 0.15 seconds late after coming back from an app.
* Fixed a new widget landing on the wrong page if an empty page before it was cleaned up while the widget's setup screen was open.
* Fixed a crash in Export layout and Import layout on phones with no file picker. They show a message now.
* Changed widget setup to tell Android the setup screen may open. Android 14 can block it otherwise.
* Changed notification dots to count once per burst of notification changes. A download's progress made Corkboard re-read every notification several times a second.
* Changed changes.md to CHANGELOG.md in the Better Changelogs format, with the version each update shipped in.

Why: a full code review. The dropped icon, the drawer shortcuts and the Shape choices are the ones you'd run into; the rest are edge cases on the same paths.

## 2026.12.22 - Dependency bump

* Changed the Gradle wrapper from 9.9.3 to 9.9.4, and the org.json library the unit tests use from 20260814 to 20261213. Nothing in the app changes.

Why: routine Dependabot updates.

## 2026.12.11 - v3.3.0 - Bug fixes and performance - Release [here](https://github.com/NullAngst/Corkboard/releases/tag/v3.3.0)

* Drawer: a quick fling down closes it again. The fling speed was measured in the drawer's own coordinates, and since the drawer follows the finger while closing, the finger barely moved in them, so a fling read as no fling and the drawer sprang back open unless dragged past a quarter of the screen
* Drawer search: Enter on a hardware keyboard opens the top app once instead of twice. Android calls the search box's action on key down and again on key up; it now acts on key up only. This also stops one open counting twice toward Most used apps
* Shortcut updates no longer wipe the app's icon. Chat apps republish their shortcuts on nearly every message, and each time Corkboard threw away that app's icon from memory and from the disk cache, drew it again from the APK, wrote a new PNG and rebuilt the whole home screen. Now only that app's pinned shortcut icons are dropped, and the home screen is rebuilt only when it shows one of them
* System icon shape: a change of the system's icon shape (a theme overlay) shows up on the home screen. That change recreates the home screen instead of reaching onConfigurationChanged, so the shape stayed cached in memory, and the disk cache kept serving icons in the old shape. The icon cache keys now carry a fingerprint of the system shape, and the memory cache starts fresh when the home screen is recreated. Existing disk cache files miss once after updating, so the first start after the update is a little slower
* Rotating the phone (with rotation allowed) or a window size change no longer empties the icon memory cache. Neither changes how an icon looks
* Automatic backup: if cleaning out old backups fails, the new backup still counts as made. Before, it was reported as failed and tried again 30 minutes later, adding another file each time
* The user's own profile serial is read once instead of asking Android for it for every icon and every drawer cell, which made each drawer keystroke and each home screen rebuild call into the system once per app
* Icon labels are cut to fit once and remembered, instead of on every frame of a scroll or animation
* Square legacy icon check reads only the icon's border instead of looping over every pixel
* Widget picker: app names and profile serials are looked up once per picker instead of scanning every installed app for every widget on each keystroke

Why: requested review for bugs and optimizations. The fling and Enter fixes are user-visible bugs; the shortcut change was the largest needless cost, since it ran on a timer set by other apps; the rest trims repeated work on paths that run per icon or per keystroke.

## 2026.11.27 - v3.2.0 - Drawer bug fix - Release [here](https://github.com/NullAngst/Corkboard/releases/tag/v3.2.0)

* The first app in the drawer opens on tap again. This covers the top-left app in the full list and the first search result. Enter already worked
* TalkBack can reach that first app again, since it was missing from the accessibility tree too

Why: reported bug, introduced by the Most used apps change earlier today. To size each drawer cell (the Most used row is a little taller), the drawer gave every cell fresh layout params. GridView builds the first cell early to measure itself and leaves a mark in that cell's params so it gets properly attached later. Fresh params wiped the mark, so the first cell was drawn but never attached to the window, and its tap never ran. Cells now keep their params and only the height changes.

## 2026.11.27 - v3.1.0 - Most used apps, adaptive drawer - Release [here](https://github.com/NullAngst/Corkboard/releases/tag/v3.1.0)

* New Privacy switch, Most used apps, off by default. With it on, the first row of the drawer's Personal and Work tabs shows the apps you open most, most used first, with a line under the row. It is one row wide and hides while you search
* More-opened apps win ties in search, so of two apps that both start with what you typed, the one you use more comes first
* Counting covers only apps opened through Corkboard (home screen, dock, folders, drawer, search). Each open's weight halves every 14 days, so the row follows what you use now
* Stored per app: a fading count and the day it last changed, in files/usage.json, never in backups. Private space apps are never counted. Reset most used empties it; switching off deletes it
* The drawer adapts to wide screens like Pixel Launcher: tablets and landscape get more columns, each at least 120dp wide, up to 10. Phones in portrait still use the Columns setting
* Unit tests for the fading counts, the row, the search tie-break and the column rule

Why: requested. The most used row makes common apps one tap away, and the tie-break settles cases like Insget and Instagram both matching "ins". Counting stays inside Corkboard so no usage permission is needed, and it's off by default because it is a record of what gets opened.

## 2026.11.27 - v3.0.0 - Search order - Release [here](https://github.com/NullAngst/Corkboard/releases/tag/v3.0.0)

* Drawer search puts the best matches first: apps whose name starts with what you typed, then apps with a later word starting with it, then apps that only contain it. Alphabetical within each group. Typing "ins" now lists Insget and Instagram before Universal Installer, and Gubbins last
* Since Enter opens the top result, it now opens the app whose name starts with what you typed
* Search matching moved into its own file, Search.kt, with unit tests

Why: requested. Search kept the drawer's alphabetical order, so a name that only contained the typed letters could come first and Enter would open it.

## 2026.11.26 - v2.9.0 - Widget resize fix - Release [here](https://github.com/NullAngst/Corkboard/releases/tag/v2.9.0)

* A widget made as wide as the grid can be resized back down again. Its minimum size never counts as more than the size it was placed at, the same rule Pixel Launcher (Launcher3) follows
* A widget's minimum resize size is ignored when it is larger than its minimum size, as Android's documentation says it should be
* The widget size math moved into its own file, WidgetSpans.kt, with unit tests

Why: reported bug. A widget whose minimum width needs more cells on Corkboard's grid than the app expected was placed at its default size, could be grown to full width, and then couldn't be made smaller again. The handles took the touch but had nowhere smaller to go.

## 2026.11.26 - v2.8.0 - Bug fixes, Material You theme - Release [here](https://github.com/NullAngst/Corkboard/releases/tag/v2.8.0)

* Widget resize: the handles near the left and right screen edges no longer trigger Android's back gesture under gesture navigation. Their grab areas are kept out of the edge gesture zone
* Private space: the Settings button in the Private tab now opens Android's private space settings (Android 16+). Android was silently dropping the launch, since the launcher has to say it allows that kind of start
* Private space: if Settings can't be opened, a short message says so, instead of nothing happening
* New theme: Material You (Android 12+). The launcher's own surfaces take your wallpaper's colors from Android, light or dark with the system, like Pixel Launcher
* TalkBack can no longer reach home screen icons hidden behind the open drawer, a folder or a menu
* README: notes on private space auto-lock, which Android itself handles

Why: reported bugs (resize near the screen edges, the Settings button doing nothing) and a requested theme. The TalkBack issue turned up while testing on the emulator.

## 2026.11.26 - v2.7.0 - UX tweak - Release [here](https://github.com/NullAngst/Corkboard/releases/tag/v2.7.0)

* The coming-home animation is a little quicker: each icon rises in 240 ms instead of 300, and rows follow each other 18 ms apart instead of 22. With a full grid the motion ends about a fifth sooner. The wait for Android's own close transition is unchanged
* The timings are named constants at the top of EnterAnimation.kt, so they're easy to adjust

Why: the animation felt slightly slow after pressing Home.

## 2026.11.25 - v2.6.0 - Privacy page, notification dots, private space, undo, letter strip, code split into feature files - Release [here](https://github.com/NullAngst/Corkboard/releases/tag/v2.6.0)

* New Settings, Privacy page: a switch for each feature that needs extra access, all off until turned on, each saying why it's off. Below them, every permission the installed app asks Android for, read from the app itself
* Notification dots, off by default. They need Android's Notification access, which can read every notification; Corkboard reads only which app each one is from, keeps that in memory, and never stores it. The listener ships disabled, so Android can't connect to it until the switch is on. Dot color: from the app icon, or the theme accent
* Private space (Android 15+), off by default. With it on, private apps show in a Private tab in the drawer with Unlock, Lock and, on Android 16+, Android's private space settings. They are never put on the home screen, in folders, in the layout file, in backups or in the icon cache. Respects Android 16's "hide when locked"
* Restoring a backup never turns a privacy switch on
* Undo bar after Remove, Remove from folder, Hide and drag to Remove, like Pixel Launcher. Deleting a widget, unpinning a shortcut and deleting a custom icon file wait until the bar is gone, so Undo brings back the same widget. It stays five seconds, or longer when Android's "Time to take action" accessibility setting asks
* Long-pressing in the gaps between icons opens the home menu (Wallpaper, Widgets, Launcher settings), like Pixel Launcher. Only an icon and its label count as the icon
* Widget settings in a widget's long-press menu, for widgets whose app supports setting them up again
* Letter strip down the side of the app drawer: touch or drag to jump to a letter, with a bubble and a light tick per letter (its own haptics switch). Hidden while searching
* The home screen code is split into one file per feature: HomeRoot (gestures), DragDrop, DropBar, Menus, Undo, EnterAnimation, Workspace, Reorder, IconView, PageDots, Shade, Ui. HomeActivity keeps only the views, lifecycle and launching
* Unit tests for the reorder solver, layout repair and reading layout.json, hostile files included. They run on every pull request
* The build check fails if the release APK carries any library besides the Kotlin standard library
* New PRIVACY.md: what is stored where, what each privacy switch reads, and every permission
* New strings in English, Spanish and German

Why: requested features, with privacy-respecting defaults: nothing that needs extra access is on until it's chosen. Splitting the code by feature makes each part small enough to read and audit on its own. The tests and the library check keep the two things most likely to break quietly (layout repair, no extra libraries) from regressing.

## 2026.11.25 - v2.5.0 - Long-press fixes - Release [here](https://github.com/NullAngst/Corkboard/releases/tag/v2.5.0)

* Long-pressing an app, folder, shortcut or widget opens its menu right away, while the finger is still down, like Pixel Launcher. Let go to use the menu, or keep moving: the menu closes and the drag carries on. Before, the menu only appeared after letting go
* Same in the drawer and in open folders
* Fixed: the Rename box looked empty in light mode; its text was white on the light dialog

Why: the menu waiting for release felt broken next to Pixel Launcher. The Rename bug turned up while checking it on an Android 15 emulator.

## 2026.11.25 - v2.4.0 - New app icon - Release [here](https://github.com/NullAngst/Corkboard/releases/tag/v2.4.0)

* New launcher icon: a heavy round C in cream with a copper pin as its full stop, on ink (#15191C). It replaces the tilted verdigris pushpin
* The themed icon (Android 13+) is the same C and dot as one silhouette
* Still three plain vector drawables (background, foreground, monochrome), so the APK size doesn't change

Why: the old icon's shading, patina speckle and mid teal background read as AI-made. This one was picked from five flat designs shown in four deep palettes.

## 2026.11.25 - v2.3.0 - Dependency bump - Release [here](https://github.com/NullAngst/Corkboard/releases/tag/v2.3.0)

* Changed the Android Gradle Plugin from 9.5.2 to 9.5.3, and the gradle/actions GitHub Action from 5 to 6

Why: routine Dependabot updates. This release had no entry until 2026.12.23.

## 2026.11.25 - v2.2.0 - Bug fixes and security hardening - Release [here](https://github.com/NullAngst/Corkboard/releases/tag/v2.2.0)

* Fixed: a widget dragged to a new spot turned invisible there until the launcher restarted
* Fixed: a long-press on a widget could fire twice, buzzing twice and opening the widget's menu over the drag
* Fixed: an open folder stayed on screen after an app inside it was uninstalled, though the folder itself was gone
* Fixed: holding an app over another copy of the same app made a folder holding one app twice
* Fixed: an image picked in Edit icon could be deleted before saving if any app installed or updated meanwhile; edits in progress now also survive the photo picker and rotation
* Fixed: a custom color could be typed as a name like "red", which then drew as Auto; only #RRGGBB and #AARRGGBB are taken
* Fixed: a failed automatic backup left a half-written zip that counted toward the backups kept and could push a good one out
* Fixed: a failing scheduled backup was retried on every return to the home screen; it now waits 30 minutes between tries, and a scheduled backup never starts while one is running
* Fixed: an unreadable layout.json was silently replaced by an empty layout. It is kept as layout.json.bad, and apps go to the drawer instead of spilling onto the home screen
* Fixed: long-press menus could run off the screen in landscape; they scroll now
* Fixed: widget ids from a setup that was cut off stayed allocated forever; they are released at start
* Fixed: on Android 11+, apps that provide widgets but have no launcher icon were missing from the widget picker when their widget is exported to other apps, and a restored widget spot from one was dropped as if the app were gone
* Export and import run off the main thread, so a big icon set can't freeze the launcher
* Drawer search ignores accents ("musica" finds "Música"), and the drawer sorts by the phone's language ("Ärzte" next to "Apps", not after "Zoom")
* The widget picker loads previews once instead of on every keystroke in its search box
* Less work per icon: shapes are built once, pixel scans aren't repeated, cache keys are cheaper
* Security: "Add to home screen" requests from other apps show a confirmation with the shortcut's name, icon and the app asking, as Android expects of launchers. Before, any app in the foreground could add icons without asking
* Security: backups are read into a scratch folder and checked before anything changes. Size limits per file and in total, file names that try to leave the icons folder are skipped, and damaged or deeply nested layout files are refused instead of crashing
* Security: layouts are repaired on load: duplicate or runaway ids, items off the grid or on top of each other, two dock icons in one slot, apps with spans
* Security: custom icon images are sampled down when decoded, so an oversized image in a backup can't crash the launcher on every start, and stored icon names are never used as file paths
* Security: automatic backup only writes to a folder this phone still has permission for, and restoring a backup keeps this phone's own backup and swipe-down settings
* Security: every screen has an empty task affinity, so another app can't place its activities in Corkboard's task
* Security: CI checks gradle-wrapper.jar against Gradle's published checksums, and the checkout no longer leaves the GitHub token on disk while the build runs
* Spanish and German strings for everything new

Why: a full code review and security pass. Checked on an Android 15 emulator with a deliberately broken layout, a 10000 x 10000 icon image, oversized and hostile backup zips, a corrupt layout file, and test apps that request a pinned shortcut and provide a widget.

## 2026.11.25 - v2.1.0 - UX polish - Release [here](https://github.com/NullAngst/Corkboard/releases/tag/v2.1.0)

* Coming back to the home screen from an app, the dock, icons and widgets now rise, grow and fade in, dock first and then the grid from the bottom row up, instead of appearing all at once
* The entry waits for Android's own close transition (up to 220 ms) so it plays on screen rather than under the closing app
* Skipped after unlocking, with a folder, menu or the drawer open, and when Android's "Remove animations" is on; Android's animation scale applies

Why: returning home looked abrupt next to the unlock and recents transitions. Timing checked on an Android 15 emulator against the system's transition-finished callback.

## 2026.11.25 - Icon and UX fixes

* Fixed: old rounded-square icons (My Boy, My OldBoy, Note Pad) were shrunk onto a white circle; Auto now crops their transparent corners and fills the shape
* Fixed: Auto's background sampling only applies to icons on a solid plate, so open logos no longer vanish into their own edge color
* Fixed: Edit icon's Background did nothing on adaptive icons with a white plate (Total Commander); it now replaces the background layer, except for apps that draw their logo in that layer (Chrome)
* Fixed: folder previews didn't update after editing an app's icon
* Fixed: dragging a widget to the top row could drop it on Remove; the Remove bar now has its own band above the grid, and items land where they are drawn, not under the finger
* Fixed: haptics only working sometimes; Android's own long-press buzz cut Corkboard's off, the empty-space long-press fired twice, and the Android 14 tick effects were too faint. Haptics now use the vibrator's click, heavy click, tick and double click effects
* Generated monochrome icons for apps without one (PayPal and others), on by default with themed icons, with a contrast curve and Pixel-style white backdrop for old icons
* Per-app Themed look in Edit icon: Auto, Generate from icon, Your image, Off
* Search box in the widget picker
* Optional Apps button in the dock instead of swipe up to open the drawer
* VIBRATE permission added for haptics
* Spanish and German strings for everything new

Why: bug reports and requests from real-device use, checked on an Android 15 emulator over adb, including the vibrator's own log of what played.

## 2026.11.24 - v2.0.0 - UX additions - Release [here](https://github.com/NullAngst/Corkboard/releases/tag/v2.0.0)

* Haptics through Android's built-in effects: master switch plus a switch per moment (drawer, lift, folder, place, reorder, page flip, Remove and Uninstall)
* Home screen stays in the natural orientation; "Allow home screen rotation" setting
* Drag-to-remove bar at the top while dragging: Remove and Uninstall, like Pixel Launcher
* Automatic backup to a folder picked through Android's folder picker: on/off, after changes, daily, weekly or monthly, keep 1, 3, 5, 10 or 30, Back up now, status with last time or error
* Restoring a backup keeps this phone's automatic backup settings
* Spanish and German strings for everything new

Why: requested additions to make rearranging and backups feel like Pixel Launcher without new permissions or dependencies.

## 2026.11.24 - v1.5.0 - Bug fixes - Release [here](https://github.com/NullAngst/Corkboard/releases/tag/v1.5.0)

* Fixed: no gestures worked on an empty home screen (no drawer, no long-press menu, no page swipes). The gesture code read Android's built-in View.getOverlay(), which is never empty, instead of the launcher's own menu overlay, so it always thought a menu was open
* Fixed: a quick swipe up could close the drawer instead of opening it when the first frame of the drawer was slow to draw; the drawer now uses the lift-off point and opens on any upward swipe past a fifth of the screen or any upward fling
* A drawer left half-closed by an interrupted animation resets itself when the home screen comes back
* Long-pressing an app in the drawer and moving it now closes the drawer straight away so you can place it on the home screen
* Drawer background is fully opaque, so home screen icons no longer show through
* Status bar icons turn dark over a light drawer
* Popup menus no longer clip their last row
* README screenshots of the home screen, drawer and an open folder

Why: the first real-device install showed a dead home screen. Reproduced and verified on an Android 15 emulator driven over adb.

## 2026.11.24 - v1.0.0 - Feature update - Release [here](https://github.com/NullAngst/Corkboard/releases/tag/v1.0.0)

* Themed icons on Android 13+: each app's monochrome layer tinted with the wallpaper colors, toggle in settings, off by default
* Themed icons fall back to the normal icon when an app has no monochrome layer, the layer draws nothing, a custom image is set, or Android throws; launcher theme colors stand in if the wallpaper colors can't be read
* Disk icon cache for app icons on the home screen, dock, folders and drawer: 25 MB default, adjustable (Off, 10, 25, 50, 100, 200, 500 MB), least recently used out first, clear button
* Every UI string moved into resources
* Spanish and German translations (machine-drafted, not yet checked by a native speaker)

Why: the v1 size and line targets were for the first release only. Themed icons match Pixel Launcher without trusting third-party icon packs, the cache cuts cold start work, and translations open it up to Spanish and German speakers.

## 2026.11.24 - Initial release

* Home screen grid with multiple pages, free placement, page dots and a dock
* Pixel-style drag and drop: items in the way slide aside, red cells when there is no room, drag to the edge to change page
* App drawer with search, Personal and Work tabs, and pause work apps
* New apps land on the first free cell (toggle), uninstalled apps disappear everywhere
* Folders: hold an app over another to make one, rename, reorder, drag out
* App-provided widgets: picker, bind and setup flow, resize handles, "Can't load widget" fallback
* Pinned shortcuts from "Add to home screen" and app shortcuts in the long-press menu
* Icon renderer: six global shapes, per-item shape, custom image, Fill or Fit, scale, background color, work badge
* Legacy full-bleed square icons fill the shape instead of sitting in a white circle
* Hide apps, rename labels, lock layout
* Themes: Follow system, Light, Dark, Verdigris, Kawaii Light, Kawaii Dark
* Backup and restore of the layout and custom icons to one zip
* Swipe down anywhere for the notification shade, failing safe if Android blocks the hidden API
* Verdigris pin adaptive icon with a monochrome layer
* GitHub Actions: debug build and lint on pushes and PRs, signed release with SLSA provenance on workflow_dispatch from a tag

Why: first build, everything in the Corkboard build spec in one go.
