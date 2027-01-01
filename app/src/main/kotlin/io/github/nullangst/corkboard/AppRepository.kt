/*
 * Corkboard, a minimal home screen launcher for Android.
 * Copyright (C) 2026 Corkboard contributors
 * Licensed under the GNU General Public License v3.0 or later. See LICENSE.
 */
package io.github.nullangst.corkboard

import android.annotation.SuppressLint
import android.appwidget.AppWidgetHost
import android.appwidget.AppWidgetManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ApplicationInfo
import android.content.pm.LauncherActivityInfo
import android.content.pm.LauncherApps
import android.content.pm.ShortcutInfo
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.Process
import android.os.SystemClock
import android.os.UserHandle
import android.os.UserManager
import java.text.Collator

class AppInfo(val key: AppKey, val info: LauncherActivityInfo) {
    val user: UserHandle get() = info.user
    val baseLabel: String = info.label?.toString() ?: key.pkg
    val label: String get() = Store.layout.icons["app:$key"]?.label ?: baseLabel
    val isSystem: Boolean get() = info.applicationInfo.flags and ApplicationInfo.FLAG_SYSTEM != 0
    val version: String get() = info.applicationInfo.sourceDir ?: ""
}

/** LauncherApps queries, profiles, the package callback and the start-up reconcile. */
object Apps {
    const val WIDGET_HOST_ID = 1024

    lateinit var la: LauncherApps
    lateinit var um: UserManager
    private lateinit var app: Context
    private val main = Handler(Looper.getMainLooper())

    val apps = LinkedHashMap<AppKey, AppInfo>()

    /**
     * Private space apps, kept apart from [apps] so nothing that saves the layout (reconcile, the
     * seen and hidden sets, auto-add, backups) ever sees them. Empty unless the Privacy switch is on.
     */
    val privateApps = LinkedHashMap<AppKey, AppInfo>()

    /** Apps on the home screen that Android stopped listing, kept until [missing] says they are gone. */
    private val held = HashMap<AppKey, AppInfo>()
    private val missing = MissingApps()
    private val recheck = Runnable { if (dragging) waiting = true else if (reconcile()) listener?.invoke() }

    /**
     * An icon is being dragged. Installs and removals wait until it is down: one that changed the
     * layout mid-drag could bring back the icon of an app that is gone, or put two icons in one cell.
     */
    var dragging = false
        set(value) {
            field = value
            if (value || !waiting) return
            waiting = false
            changed(null)
        }
    private var waiting = false

    /** The private profile's serial, if there is one, whether or not the switch is on. */
    var privateSerial: Long? = null
        private set

    private val users = HashMap<Long, UserHandle>()

    /** Called on the main thread after anything changed. HomeActivity sets it. */
    var listener: (() -> Unit)? = null
    var shortcutsListener: (() -> Unit)? = null

    /**
     * This user's own serial. Read once: it never changes while the process lives, and asking
     * UserManager is a call into the system, made for every icon and every drawer cell.
     */
    val me: Long by lazy { serial(Process.myUserHandle()) }

    fun init(ctx: Context) {
        Usage.init(ctx)
        if (::la.isInitialized) return
        app = ctx.applicationContext
        la = app.getSystemService(LauncherApps::class.java)
        um = app.getSystemService(UserManager::class.java)
        la.registerCallback(callback, main)
        registerProfileReceiver()
    }

    fun serial(user: UserHandle): Long = um.getSerialNumberForUser(user)

    fun user(serial: Long): UserHandle? = users[serial] ?: um.getUserForSerialNumber(serial)

    fun isWork(serial: Long) = serial != me && serial != privateSerial

    fun workUser(): UserHandle? = la.profiles.firstOrNull { it != Process.myUserHandle() && PrivateSpace.isPrivateProfile(it) == false }

    /** An app in any profile Corkboard shows, private space included, or one missing for the moment. */
    fun find(key: AppKey): AppInfo? = apps[key] ?: privateApps[key] ?: held[key]

    /** A profile whose apps Corkboard shows. A private space with its switch off is not one. */
    fun visible(user: UserHandle): Boolean {
        if (users.isEmpty()) reload()
        return users.containsKey(serial(user))
    }

    fun isQuiet(serial: Long): Boolean {
        if (serial == me) return false
        val u = user(serial) ?: return false
        return try {
            um.isQuietModeEnabled(u)
        } catch (_: Exception) {
            false
        }
    }

    fun setQuiet(user: UserHandle, quiet: Boolean): Boolean = try {
        um.requestQuietModeEnabled(quiet, user)
    } catch (_: Exception) {
        false
    }

    /**
     * Re-reads every launchable activity in every profile. Returns the profiles whose list can be
     * trusted for removals: a paused or locked work profile can come back empty, and that must not
     * wipe its apps off the home screen.
     */
    fun reload(): Set<Long> {
        apps.clear()
        privateApps.clear()
        users.clear()
        privateSerial = null
        val trusted = HashSet<Long>()
        for (user in la.profiles) {
            val s = serial(user)
            // Android won't say what this profile is. It could be the private space, so its apps are
            // left out for now rather than saved with the rest.
            val isPrivate = PrivateSpace.isPrivateProfile(user) ?: continue
            if (isPrivate) {
                privateSerial = s
                // Switched off: not even listed.
                if (!PrivateSpace.enabled()) continue
            }
            users[s] = user
            val list = try {
                la.getActivityList(null, user)
            } catch (_: Exception) {
                null
            } ?: continue
            for (info in list) {
                if (info.componentName.packageName == app.packageName) continue
                val key = AppKey(info.componentName, s)
                (if (isPrivate) privateApps else apps)[key] = AppInfo(key, info)
            }
            if (isPrivate) continue
            val unlocked = try {
                um.isUserUnlocked(user)
            } catch (_: Exception) {
                false
            }
            if (unlocked && !isQuiet(s)) trusted.add(s)
        }
        return trusted
    }

    private fun userTrusted(serial: Long, trusted: Set<Long>) = serial in trusted || user(serial) == null

    private fun packageInstalled(pkg: String, serial: Long): Boolean {
        val u = user(serial) ?: return false
        return try {
            la.getApplicationInfo(pkg, 0, u)
            true
        } catch (_: Exception) {
            false
        }
    }

    /**
     * Compares installed apps against the seen set. New apps go to the drawer, and onto the home
     * screen if auto-add is on. Apps that are gone are removed everywhere. An app that switched to
     * another launcher entry keeps its spot, and one that is only missing is given time to come back
     * (MissingApps.kt), unless [hold] is off: after an import, missing means not on this phone.
     */
    fun reconcile(hold: Boolean = true): Boolean {
        val known = HashMap(held).apply { putAll(apps) }
        val trusted = reload()
        val l = Store.layout
        var changed = false
        val now = SystemClock.uptimeMillis()
        held.clear()
        missing.beginLook()

        // Anything referenced that is no longer installed.
        val referenced = HashSet<String>()
        referenced.addAll(l.seen)
        referenced.addAll(l.hidden)
        for (it in l.allItems()) {
            when (it) {
                is AppItem -> referenced.add(it.key.toString())
                is FolderItem -> it.apps.forEach { k -> referenced.add(k.toString()) }
                else -> {}
            }
        }
        l.icons.keys.filter { it.startsWith("app:") }.forEach { referenced.add(it.removePrefix("app:")) }
        for (s in referenced) {
            val key = AppKey.parse(s)
            if (key == null) {
                l.seen.remove(s)
                l.hidden.remove(s)
                l.icons.remove("app:$s")
                changed = true
                continue
            }
            if (apps.containsKey(key) || !userTrusted(key.user, trusted)) continue
            val heir = successor(
                apps.keys.filter { it.pkg == key.pkg && it.user == key.user },
                placed = l.isPlaced(key),
                isKnown = { "$it" in l.seen },
                isTaken = { "$it" in l.hidden || l.isPlaced(it) },
            )
            if (heir != null) {
                l.replaceApp(key, heir)
                l.seen.add("$heir")
                changed = true
                continue
            }
            if (hold && user(key.user) != null && !missing.isGone(s, key.pkg, key.user, now)) {
                known[key]?.let { held[key] = it }
                continue
            }
            l.seen.remove(s)
            l.hidden.remove(s)
            l.icons.remove("app:$s")
            l.removeApp(key)
            changed = true
        }

        // Pinned shortcuts and widgets whose app is gone.
        val awm = AppWidgetManager.getInstance(app)
        // A restored widget spot is checked against the widget list itself: an app that only provides
        // widgets has no launcher icon, so package visibility hides it from LauncherApps.
        val providers = HashMap<Long, Set<android.content.ComponentName>>()
        fun providerExists(p: android.content.ComponentName, serial: Long): Boolean = p in providers.getOrPut(serial) {
            val u = user(serial)
            try {
                if (u == null) emptySet() else awm.getInstalledProvidersForProfile(u).map { it.provider }.toHashSet()
            } catch (_: Exception) {
                emptySet()
            }
        }
        for (list in l.containers()) {
            val dead = list.filter {
                when (it) {
                    is ShortcutItem -> userTrusted(it.user, trusted) && !packageInstalled(it.pkg, it.user) &&
                        (!hold || user(it.user) == null || missing.isGone("item:${it.id}", it.pkg, it.user, now))
                    is WidgetItem -> userTrusted(it.user, trusted) && if (it.widgetId >= 0) {
                        awm.getAppWidgetInfo(it.widgetId) == null
                    } else {
                        it.provider?.let { p -> !providerExists(p, it.user) } ?: true
                    }
                    else -> false
                }
            }
            for (it in dead) {
                list.remove(it)
                l.icons.remove("item:${it.id}")
                if (it is WidgetItem && it.widgetId >= 0) {
                    try {
                        AppWidgetHost(app, WIDGET_HOST_ID).deleteAppWidgetId(it.widgetId)
                    } catch (_: Exception) {
                    }
                }
                changed = true
            }
        }

        // First start: everything already installed counts as seen. The home screen starts empty
        // and the drawer holds every app, instead of 150 icons spilling across a dozen pages.
        if (Store.fresh) {
            Store.fresh = false
            for (key in apps.keys) l.seen.add(key.toString())
            changed = true
        }

        // New apps. A second entry of an app that already has an icon out goes to the drawer only: it is
        // often the first half of an app switching its icon, and the icon that's out moves over to it.
        val out = HashSet<Pair<String, Long>>()
        for (it in l.allItems()) {
            if (it is AppItem) out.add(it.key.pkg to it.key.user)
            if (it is FolderItem) it.apps.forEach { k -> out.add(k.pkg to k.user) }
        }
        for (key in apps.keys) {
            val s = key.toString()
            if (s in l.seen) continue
            l.seen.add(s)
            changed = true
            if (l.settings.autoAdd && s !in l.hidden && (key.pkg to key.user) !in out) l.placeFirstFree(AppItem(l.newId(), key))
        }

        if (changed) {
            Store.save()
            Store.cleanIcons()
        }
        main.removeCallbacks(recheck)
        missing.endLook(now)?.let { main.postDelayed(recheck, it) }
        // Most used counts for apps that are gone. Profiles that didn't load fully keep theirs.
        Usage.forget { k -> AppKey.parse(k)?.let { apps.containsKey(it) || held.containsKey(it) || !userTrusted(it.user, trusted) } ?: false }
        return changed
    }

    /** Which drawer tab. */
    enum class Tab { PERSONAL, WORK, PRIVATE }

    /** Apps for a drawer tab: installed, not hidden, sorted by label. */
    fun drawerApps(tab: Tab): List<AppInfo> {
        val hidden = Store.layout.hidden
        // Sorted the way the phone's language sorts: "Ärzte" next to "Apps", not after "Zoom".
        val collator = Collator.getInstance().apply { strength = Collator.SECONDARY }
        val list = when (tab) {
            Tab.PRIVATE -> privateApps.values
            Tab.WORK -> apps.values.filter { isWork(it.key.user) && it.key.toString() !in hidden }
            Tab.PERSONAL -> apps.values.filter { !isWork(it.key.user) && it.key.toString() !in hidden }
        }
        return list
            .map { it to collator.getCollationKey(it.label) }
            .sortedWith { a, b -> a.second.compareTo(b.second) }
            .map { it.first }
    }

    private fun changed(pkg: String?) {
        if (pkg != null) IconRenderer.clearPackage(pkg)
        if (dragging) {
            waiting = true
            return
        }
        reconcile()
        listener?.invoke()
    }

    private val callback = object : LauncherApps.Callback() {
        /** A real uninstall. An update never comes through here, only through onPackageChanged. */
        override fun onPackageRemoved(packageName: String, user: UserHandle) {
            missing.onUninstalled(packageName, serial(user))
            changed(packageName)
        }

        override fun onPackageAdded(packageName: String, user: UserHandle) {
            missing.onInstalled(packageName, serial(user))
            changed(packageName)
        }

        override fun onPackageChanged(packageName: String, user: UserHandle) {
            missing.onInstalled(packageName, serial(user))
            changed(packageName)
        }

        override fun onPackagesAvailable(packageNames: Array<out String>, user: UserHandle, replacing: Boolean) {
            packageNames.forEach { IconRenderer.clearPackage(it) }
            changed(null)
        }

        override fun onPackagesUnavailable(packageNames: Array<out String>, user: UserHandle, replacing: Boolean) {
            listener?.invoke()
        }

        /**
         * Chat apps republish their shortcuts on nearly every message. Only pinned shortcuts on the
         * home screen draw from them, so the app's own icon stays cached, and the home screen is
         * only rebuilt when it shows one of that app's shortcuts.
         */
        override fun onShortcutsChanged(packageName: String, shortcuts: MutableList<ShortcutInfo>, user: UserHandle) {
            IconRenderer.clearShortcuts(packageName)
            val s = serial(user)
            val shown = Store.layout.allItems().any { it is ShortcutItem && it.pkg == packageName && it.user == s }
            if (shown) shortcutsListener?.invoke()
        }
    }

    @SuppressLint("InlinedApi", "UnspecifiedRegisterReceiverFlag")
    private fun registerProfileReceiver() {
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_MANAGED_PROFILE_ADDED)
            addAction(Intent.ACTION_MANAGED_PROFILE_REMOVED)
            addAction(Intent.ACTION_MANAGED_PROFILE_AVAILABLE)
            addAction(Intent.ACTION_MANAGED_PROFILE_UNAVAILABLE)
            addAction(Intent.ACTION_MANAGED_PROFILE_UNLOCKED)
            // Any kind of profile, private space included: added, removed, locked or unlocked. Only from
            // the Android version that sends each: before that, any app could send it and keep Corkboard
            // busy rebuilding the home screen.
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                addAction(Intent.ACTION_PROFILE_ADDED)
                addAction(Intent.ACTION_PROFILE_REMOVED)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.VANILLA_ICE_CREAM) {
                addAction(Intent.ACTION_PROFILE_AVAILABLE)
                addAction(Intent.ACTION_PROFILE_UNAVAILABLE)
            }
        }
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) {
                IconRenderer.clear()
                changed(null)
            }
        }
        // Only Android itself sends these, so no other app gets to.
        app.registerReceiver(receiver, filter, Context.RECEIVER_NOT_EXPORTED)
    }
}
