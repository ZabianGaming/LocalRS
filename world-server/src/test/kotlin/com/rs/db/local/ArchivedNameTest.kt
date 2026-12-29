package com.rs.db.local

import com.rs.Settings
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

class ArchivedNameTest {
    @TempDir
    lateinit var root: File
    private var previousPath: String? = null
    // Loading the real configuration would need a running server and write to its data folder.
    private val settings = Settings::class.java.getDeclaredField("SETTINGS").apply { isAccessible = true }
    private var previousSettings: Any? = null

    @BeforeEach
    fun useTemporarySaves() {
        previousSettings = settings.get(null)
        settings.set(null, Settings())
        previousPath = System.setProperty("localrs.save.path", root.path)
        File(root, "archived/accounts").mkdirs()
        File(root, "archived/accounts/zezima.json").writeText("{\"local\":true}")
    }

    @AfterEach
    fun restoreSaves() {
        settings.set(null, previousSettings)
        previousPath?.let { System.setProperty("localrs.save.path", it) } ?: System.clearProperty("localrs.save.path")
    }

    @Test
    fun archivedNameCannotBeReserved() {
        assertEquals("That username belongs to a deleted character.", LocalAccountStore.reserve("Zezima"))
        assertFalse(File(root, "accounts/zezima.json").exists())
    }

    @Test
    fun archivedNameCannotSignIn() {
        assertNull(LocalAccountStore.authenticate("zezima", ""))
        assertFalse(File(root, "accounts/zezima.json").exists())
    }

    @Test
    fun unusedNameReservesOnce() {
        assertNull(LocalAccountStore.reserve("fresh"))
        assertEquals("That username already exists.", LocalAccountStore.reserve("fresh"))
    }
}
