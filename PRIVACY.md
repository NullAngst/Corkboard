# Privacy

Corkboard is a home screen. It shows your apps, widgets and shortcuts and keeps a layout file. It collects nothing, sends nothing and has nothing to sell.

## What it can't do

* It has no `INTERNET` permission, so Android doesn't let it open network connections. Nothing it knows can leave the phone over the network.
* No analytics, crash reporting, ads or tracking code. The release APK holds Android's framework and the Kotlin standard library only. The build check fails if any other library ends up in it (`.github/scripts/check_runtime_deps.sh`).
* Android's cloud backup is off (`allowBackup="false"`), so your layout isn't copied to Google's backup either.

## What it stores, and where

Everything below is in Corkboard's private storage on the phone, which other apps can't read.

| What | Where | Holds |
|---|---|---|
| Layout | `files/layout.json` | Pages, dock, folders, which app or shortcut or widget sits where (by component name and id), hidden apps, renamed labels, icon settings, launcher settings. |
| Custom icons | `files/icons/` | Images you picked in Edit icon. |
| Icon cache | `cache/icons/` | Rendered app icons, so start-up is quick. 25 MB by default, can be turned off. Android may clear it at any time. |
| Most used counts | `files/usage.json` | Only while Most used apps is on. Per app: a fading count and the day it last changed. Deleted when the switch goes off. |
| Damaged layout | `files/layout.json.bad` | Only if `layout.json` couldn't be read: a copy of it, so it isn't lost. |

`layout.json` also has a list of every app Corkboard has seen on the phone, which is how it tells a new app from one that was there already.

Which apps have notifications, and everything in your private space, is never written to storage. Only the position of the two switches is.

## What is in a backup

Backups exist only when you make them: an export to a file you pick, or automatic backups to a folder you pick. A backup is a zip with a copy of `layout.json` and the custom icons it uses. It isn't encrypted, so whoever has the file can read what's on your home screen, the names you gave things, and which apps you hid.

The copy leaves out what a restore doesn't need:

* the list of every app Corkboard has seen
* the backup folder, when the last backup ran and its last error
* the Android build on which swipe down for notifications failed, if it did, since that names your phone model
* the privacy switches, so a backup doesn't say you have a private space

The most used counts are never in a backup either. Backups made before v3.6.0 still have everything in that list except the counts, so think before you hand one to somebody.

## What other apps on the phone can see

These are always on. None of them needs a permission. All of this is in `ScreenPrivacy.kt`.

* **Keyboards** get what you type, since that is how typing works. Corkboard asks them not to learn from it, the same request a browser's private tab makes. Whether a keyboard listens is up to the keyboard.
* **Autofill services**, like a password manager, aren't asked about Corkboard's text boxes. From Android 14 on, Android otherwise asks them about almost any text box, and hands them what's on the screen along with it.
* **Spell checkers** don't get what you type.
* **Content capture**, the part of Android that feeds on-device suggestions, is told to skip Corkboard.
* **Screen recordings and screen sharing** go blank while the Private tab is open and unlocked (Android 15 and newer, as long as the phone maker kept that protection in).
* **Accessibility services** can't read the apps in the Private tab unless Android knows them as accessibility tools, like TalkBack.

An assistant you call up yourself on the home screen can still read what's on it.

## Off until you turn them on

These are under Launcher settings, **Privacy**. Each is off on a new install, and restoring a backup never turns one on.

### Notification dots

Off because Android only shares notification counts with apps that have **Notification access**, and that access lets an app read every notification in full: messages, senders, one-time codes. Android has no narrower version of it.

With dots on, Corkboard reads this from each notification and nothing more:

* which app posted it, and from which profile (personal, work, private)
* whether it is a group summary, so a group isn't counted twice
* whether the app allows dots on that notification's channel
* whether it is an ongoing notification in the app's catch-all channel (music, downloads), which Pixel Launcher also skips

It never reads the title, text, people, pictures or actions. The result is a set of "app#profile" names held in memory and redrawn as dots. It is never saved, and it's dropped when dots go off.

The notification listener ships disabled in the app's manifest. Until you turn dots on, Android has nothing to connect, even if Notification access were granted by mistake. Turning dots off disables it again right away. You can also take Notification access back in Android's settings; the Privacy page links there and shows whether it's granted.

All of this is in `Dots.kt`. The class `DotListener` is the only code that touches notifications.

### Private space (Android 15 and newer)

Off so a private space, and the apps in it, never appear unless you choose.

Android only shows a private space to the default home app, and only if that app asks for `ACCESS_HIDDEN_PROFILES`. Corkboard asks for it (a normal permission, granted at install) so the switch can work. With the switch off, Corkboard notes that a private profile exists, so it can leave it out, and lists none of its apps.

With it on:

* Private apps show in a **Private** tab in the drawer and nowhere else. They are never put on the home screen, in the dock, in folders, in the hidden apps list, in `layout.json` or in backups.
* Their icons stay in memory only, never in the icon cache on disk.
* Their app menu has no entries that would save anything (no Edit icon, Rename, Hide or Add to home screen), and they can't be dragged out of the drawer.
* "Add to home screen" requests from private apps are refused, and their widgets aren't offered in the widget picker.
* If Android fails to say what kind of profile an app is in, Corkboard leaves that whole profile out until it does, in case it's the private one.
* Unlock and Lock go through Android's own private space lock. On Android 16, if you set the private space to hide while locked, the tab hides too.

All of this is in `PrivateSpace.kt`, plus the separate private app list in `AppRepository.kt`.

### Most used apps

Off because it means keeping a record of what you open, and that should be your choice.

With it on:

* Corkboard counts only the apps it opens itself: taps on the home screen, dock, folders and drawer, and Enter in search. It never sees apps opened from notifications, recents or other apps, and it asks for no permission to do this.
* For each app it keeps one number and the day that number last changed, in `files/usage.json`. Each open adds 1, and every open's weight halves every 14 days. There is no list of opens and no time of day. Once an app's number fades below a small floor it is dropped from the file: about four months after a single open, longer for an app opened often.
* Private space apps are never counted. Uninstalled apps are dropped.
* The file is separate from `layout.json`, so it is never in a backup.
* **Reset most used** empties it. Turning the switch off deletes the file.

All of this is in `Usage.kt`.

## Permissions

Settings, Privacy lists every permission the installed copy of Corkboard asks for, read from the app itself. At the time of writing:

| Permission | Why |
|---|---|
| `REQUEST_DELETE_PACKAGES` | Uninstall opens Android's own uninstall prompt. Android asks you to confirm; Corkboard can't remove anything by itself. |
| `VIBRATE` | Haptic feedback. |
| `EXPAND_STATUS_BAR` | Swipe down on the home screen for the notification shade. |
| `ACCESS_HIDDEN_PROFILES` | Lets Android show a private space to the default home app. Unused while the Private space switch is off. |

All four are normal permissions, granted at install with no prompt. Notification access is not a permission in that sense: Android grants it only in its own settings, when you allow it there.

Widgets need no permission. Android asks "Allow Corkboard to create widgets?" the first time you add a widget from each app.

## Questions and reports

Open an issue at [github.com/NullAngst/Corkboard](https://github.com/NullAngst/Corkboard/issues). The code is GPL-3.0, so anything above can be checked against the source.
