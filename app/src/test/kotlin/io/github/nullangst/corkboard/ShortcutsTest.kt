/*
 * Corkboard, a minimal home screen launcher for Android.
 * Copyright (C) 2026 Corkboard contributors
 * Licensed under the GNU General Public License v3.0 or later. See LICENSE.
 */
package io.github.nullangst.corkboard

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Names other apps give their shortcuts. */
class ShortcutsTest {
    @Test
    fun ordinaryNamesStayAsTheyAre() {
        for (s in listOf("New tab", "Música", "日本語のページ", "C++ (draft) #2", "مرحبا")) assertEquals(s, plainLabel(s))
    }

    /** Enough line breaks would push "From ..." out of the dialog that asks before adding. */
    @Test
    fun lineBreaksBecomeSpaces() {
        assertEquals("Your bank From Chrome", plainLabel("Your bank\n\n\n\r\nFrom Chrome\n"))
        assertEquals("a b c d", plainLabel("a\u2028b\u2029c\td"))
    }

    @Test
    fun directionTricksAreDropped() = assertEquals("abc gpj", plainLabel("abc\u202Egpj"))

    @Test
    fun endlessNamesAreCut() = assertTrue(plainLabel("x".repeat(100_000)).length <= 100)
}
