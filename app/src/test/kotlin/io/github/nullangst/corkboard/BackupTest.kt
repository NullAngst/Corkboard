/*
 * Corkboard, a minimal home screen launcher for Android.
 * Copyright (C) 2026 Corkboard contributors
 * Licensed under the GNU General Public License v3.0 or later. See LICENSE.
 */
package io.github.nullangst.corkboard

import org.json.JSONObject
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

/** What a backup gives away, and what a damaged or hostile one can do. */
class BackupTest {
    @get:Rule
    val tmp = TemporaryFolder()

    private val layoutJson = """{"settings": {"columns": 5}}""".toByteArray()

    private fun zip(vararg files: Pair<String, ByteArray>): ByteArray {
        val out = ByteArrayOutputStream()
        ZipOutputStream(out).use { z ->
            for ((name, data) in files) {
                z.putNextEntry(ZipEntry(name))
                z.write(data)
                z.closeEntry()
            }
        }
        return out.toByteArray()
    }

    private fun read(zip: ByteArray) = Store.readBackup(ByteArrayInputStream(zip), tmp.root)

    private fun assertRefused(zip: ByteArray) {
        try {
            read(zip)
        } catch (_: Exception) {
            return
        }
        fail("This backup should be refused")
    }

    private fun usedLayout() = Layout().apply {
        settings.columns = 5
        settings.dotColor = "accent"
        settings.autoBackupOn = true
        settings.autoBackupUri = "content://storage/tree/primary%3ABackups"
        settings.autoBackupFreq = "weekly"
        settings.autoBackupKeep = 30
        settings.lastAutoBackup = 123456789
        settings.autoBackupError = "No space left"
        settings.shadeBroken = "google/phone/phone:17/ABC|30500"
        settings.dots = true
        settings.privateSpace = true
        settings.mostUsed = true
        seen.addAll(listOf("bank.app/.Main#0", "health.app/.Main#0"))
        hidden.add("hidden.app/.Main#0")
        pages[0].add(ShortcutItem(newId(), "pkg", "id", 0, "Label"))
    }

    @Test
    fun backupSaysNothingAboutThePhone() {
        val text = String(Store.backupJson(usedLayout()))
        for (word in listOf("bank.app", "health.app", "storage/tree", "google/phone", "No space left", "123456789")) {
            assertFalse("$word is in the backup", word in text)
        }
        val o = JSONObject(text)
        assertFalse(o.has("seen"))
        val s = o.getJSONObject("settings")
        for (k in s.keys()) assertFalse("$k is in the backup", k.startsWith("autoBackup") || k in setOf("lastAutoBackup", "shadeBroken", "dots", "privateSpace", "mostUsed"))
    }

    /** What a backup leaves out is exactly what an import takes from the phone: nothing gets lost in between. */
    @Test
    fun importKeepsWhatTheBackupLeftOut() {
        val before = usedLayout()
        val out = ByteArrayOutputStream()
        Store.exportZip(out, Store.Backup(Store.backupJson(before), emptySet()))
        val after = read(out.toByteArray())
        assertEquals(setOf("hidden.app/.Main#0"), after.hidden)
        after.settings.keepPhoneOnly(before.settings)
        after.seen.addAll(before.seen)
        assertEquals(Store.toJson(before).toString(), Store.toJson(after).toString())
    }

    @Test
    fun readsLayoutAndIcons() {
        val l = read(zip("icons/a.png" to byteArrayOf(1, 2, 3), "layout.json" to layoutJson))
        assertEquals(5, l.settings.columns)
        assertArrayEquals(byteArrayOf(1, 2, 3), tmp.root.resolve("a.png").readBytes())
    }

    /** Names that try to leave the icons folder are skipped, the rest still comes in. */
    @Test
    fun iconsNeverLeaveTheirFolder() {
        val x = byteArrayOf(1)
        read(zip("icons/../evil" to x, "icons/.." to x, "icons//etc/evil" to x, "../evil" to x, "/evil" to x, "icons/a/b.png" to x, "layout.json" to layoutJson))
        assertEquals(0, tmp.root.listFiles()!!.size)
        assertFalse(tmp.root.resolveSibling("evil").exists())
    }

    @Test
    fun refusesWhatIsNotABackup() {
        assertRefused(byteArrayOf())
        assertRefused("not a zip at all".toByteArray())
        assertRefused(zip("other.txt" to byteArrayOf(1)))
        assertRefused(zip("layout.json" to "not json".toByteArray()))
    }

    /** A few kilobytes can unpack to gigabytes, also in a file Corkboard has no use for. */
    @Test
    fun refusesZipBombs() {
        val big = ByteArray(65 shl 20)
        val bomb = zip("junk.bin" to big, "layout.json" to layoutJson)
        assertTrue("small on disk", bomb.size < 1 shl 20)
        assertRefused(bomb)
        assertRefused(zip("layout.json" to ByteArray(5 shl 20)))
        assertRefused(zip("icons/a.png" to ByteArray(5 shl 20), "layout.json" to layoutJson))
    }

    @Test
    fun refusesTooManyFiles() {
        val many = Array(4097) { "icons/$it.png" to byteArrayOf(1) }
        assertRefused(zip(*many, "layout.json" to layoutJson))
    }
}
