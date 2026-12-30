/*
 * Corkboard, a minimal home screen launcher for Android.
 * Copyright (C) 2026 Corkboard contributors
 * Licensed under the GNU General Public License v3.0 or later. See LICENSE.
 */
package io.github.nullangst.corkboard

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** When a missing app's icon may go, and which entry takes over when an app switches its icon. */
class MissingAppsTest {
    private val m = MissingApps()

    private fun look(now: Long, vararg missing: String): Map<String, Boolean> {
        m.beginLook()
        val r = missing.associateWith { m.isGone(it, it, 0, now) }
        m.endLook(now)
        return r
    }

    @Test
    fun missingOnceIsNotGone() {
        assertFalse(look(1000, "a").getValue("a"))
        assertFalse(look(1000 + MISSING_HOLD_MS - 1, "a").getValue("a"))
        assertTrue(look(1000 + MISSING_HOLD_MS, "a").getValue("a"))
    }

    @Test
    fun comingBackStartsOver() {
        look(0, "a")
        look(1000)
        assertFalse(look(MISSING_HOLD_MS, "a").getValue("a"))
    }

    @Test
    fun reportedUninstallIsGoneAtOnce() {
        m.onUninstalled("a", 0)
        assertTrue(look(0, "a").getValue("a"))
        // Only that app, in that profile.
        assertFalse(m.isGone("a", "a", 10, 0))
        assertFalse(m.isGone("b", "b", 0, 0))
    }

    @Test
    fun reinstallClearsTheUninstall() {
        m.onUninstalled("a", 0)
        m.onInstalled("a", 0)
        assertFalse(look(0, "a").getValue("a"))
    }

    @Test
    fun nextLookIsWhenTheOldestRunsOut() {
        m.beginLook()
        m.isGone("a", "a", 0, 1000)
        assertEquals(MISSING_HOLD_MS, m.endLook(1000))
        m.beginLook()
        m.isGone("a", "a", 0, 5000)
        m.isGone("b", "b", 0, 5000)
        assertEquals(MISSING_HOLD_MS - 4000, m.endLook(5000))
        m.beginLook()
        assertNull(m.endLook(6000))
    }

    @Test
    fun newEntryTakesOver() {
        assertEquals("new", successor(listOf("old", "new"), placed = false, isKnown = { it == "old" }, isTaken = { false }))
    }

    @Test
    fun knownEntryOnlyTakesOverAPlacedIcon() {
        assertEquals("b", successor(listOf("a", "b"), placed = true, isKnown = { true }, isTaken = { it == "a" }))
        assertNull(successor(listOf("a", "b"), placed = false, isKnown = { true }, isTaken = { it == "a" }))
        assertNull(successor(listOf("a"), placed = true, isKnown = { true }, isTaken = { true }))
        assertNull(successor(emptyList<String>(), placed = true, isKnown = { false }, isTaken = { false }))
    }
}
