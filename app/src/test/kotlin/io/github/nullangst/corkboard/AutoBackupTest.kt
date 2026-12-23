/*
 * Corkboard, a minimal home screen launcher for Android.
 * Copyright (C) 2026 Corkboard contributors
 * Licensed under the GNU General Public License v3.0 or later. See LICENSE.
 */
package io.github.nullangst.corkboard

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** When a daily, weekly or monthly backup is due. */
class AutoBackupTest {
    private val day = 24 * 60 * 60 * 1000L
    private val now = 1_800_000_000_000L

    @Test
    fun dueOnceTheIntervalHasPassed() {
        assertFalse(AutoBackup.due(now, now, day))
        assertFalse(AutoBackup.due(now, now - day + 1, day))
        assertTrue(AutoBackup.due(now, now - day, day))
    }

    @Test
    fun dueWhenThereWasNeverOne() = assertTrue(AutoBackup.due(now, 0, 30 * day))

    /** Backed up while the phone's clock was a year ahead: that must not stop backups for a year. */
    @Test
    fun dueWhenTheLastOneIsInTheFuture() = assertTrue(AutoBackup.due(now, now + 365 * day, day))
}
