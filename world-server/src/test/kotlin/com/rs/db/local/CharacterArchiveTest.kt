package com.rs.db.local

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

class CharacterArchiveTest {
    @TempDir
    lateinit var root: File

    private val folders = listOf("accounts", "players", "highscores")
    private val failed = "Could not delete the character. Check the launcher output."
    private val archive by lazy { CharacterArchive({ root }, { false }) }

    private fun file(path: String) = File(root, path)

    private fun save(path: String, contents: String = path) {
        file(path).apply { parentFile.mkdirs() }.writeText(contents)
    }

    @Test
    fun movesEveryFile() {
        for (folder in folders) {
            save("$folder/zezima.json")
            save("$folder/other.json")
        }
        assertNull(archive.archive("zezima"))
        for (folder in folders) {
            assertFalse(file("$folder/zezima.json").exists())
            assertEquals("$folder/zezima.json", file("archived/$folder/zezima.json").readText())
            assertEquals("$folder/other.json", file("$folder/other.json").readText())
        }
        assertTrue(archive.isArchived("zezima"))
        assertFalse(archive.isArchived("other"))
    }

    @Test
    fun archivesUnfinishedCharacter() {
        save("accounts/zezima.json")
        assertNull(archive.archive("zezima"))
        assertTrue(archive.isArchived("zezima"))
    }

    @Test
    fun archivesSaveWithoutMarker() {
        save("players/zezima.json")
        assertNull(archive.archive("zezima"))
        assertTrue(archive.isArchived("zezima"))
    }

    @Test
    fun refusesCharacterInUse() {
        save("players/zezima.json")
        assertEquals(
            "That character is still playing or logging out. Try again shortly.",
            CharacterArchive({ root }, { true }).archive("zezima"),
        )
        assertTrue(file("players/zezima.json").exists())
        assertFalse(file("archived/players/zezima.json").exists())
    }

    @Test
    fun failedMoveRestoresEverything() {
        for (folder in folders) save("$folder/zezima.json")
        save("archived/players/zezima.json", "old")
        assertEquals(failed, archive.archive("zezima"))
        for (folder in folders)
            assertEquals("$folder/zezima.json", file("$folder/zezima.json").readText())
        assertEquals("old", file("archived/players/zezima.json").readText())
        assertFalse(file("archived/accounts/zezima.json").exists())
    }

    @Test
    fun rejectsUnknownOrInvalidNames() {
        save("world.json")
        assertEquals(failed, archive.archive("nobody"))
        assertEquals(failed, archive.archive("../world"))
        assertFalse(archive.isArchived("../world"))
        assertTrue(file("world.json").exists())
    }
}
