/*
 * Corkboard, a minimal home screen launcher for Android.
 * Copyright (C) 2026 Corkboard contributors
 * Licensed under the GNU General Public License v3.0 or later. See LICENSE.
 */
package io.github.nullangst.corkboard

/** How long an app has to stay missing before its icon goes, when Android never said it was uninstalled. */
const val MISSING_HOLD_MS = 2 * 60_000L

/**
 * Decides when an app that isn't in Android's app list any more is really gone.
 *
 * Missing from the list once is no proof: an app can drop out for a moment while it updates or
 * switches its own icon. An uninstall Android reported counts at once. Anything else has to stay
 * missing for [MISSING_HOLD_MS]. Times are uptime, so a sleeping phone doesn't run the clock out.
 */
class MissingApps {
    /** What was missing at the last look, and when it was first missed. */
    private var since = HashMap<String, Long>()
    private var next = HashMap<String, Long>()

    /** "package#profile" of every reported uninstall, until the app comes back. */
    private val uninstalled = HashSet<String>()

    fun onUninstalled(pkg: String, user: Long) {
        uninstalled.add("$pkg#$user")
    }

    fun onInstalled(pkg: String, user: Long) {
        uninstalled.remove("$pkg#$user")
    }

    /** Starts a look over the layout. Call [isGone] for everything missing, then [endLook]. */
    fun beginLook() {
        next = HashMap()
    }

    /** True once the missing [id], from [pkg] in profile [user], can be taken off the home screen. */
    fun isGone(id: String, pkg: String, user: Long, now: Long): Boolean {
        if ("$pkg#$user" in uninstalled) return true
        val first = since[id] ?: now
        if (now - first >= MISSING_HOLD_MS) return true
        next[id] = first
        return false
    }

    /** Ends a look: whatever wasn't missing this time starts over. Returns ms until the next look is due, or null. */
    fun endLook(now: Long): Long? {
        since = next
        return since.values.minOrNull()?.let { (it + MISSING_HOLD_MS - now).coerceAtLeast(0) }
    }
}

/**
 * The entry that took over from one that went missing, out of the same app's other entries
 * ([siblings]), or null. Apps that change their own icon do it by switching one launcher entry off
 * and another on. A brand new entry wins. One that is already known only takes over an icon that
 * was [placed] on the home screen, and only if it isn't on the home screen or hidden itself.
 */
fun <K> successor(siblings: List<K>, placed: Boolean, isKnown: (K) -> Boolean, isTaken: (K) -> Boolean): K? =
    siblings.firstOrNull { !isKnown(it) } ?: if (placed) siblings.firstOrNull { !isTaken(it) } else null
