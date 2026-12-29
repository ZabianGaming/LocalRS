package com.rs.db.local

import com.rs.lib.util.Logger
import java.io.File
import java.io.IOException
import java.nio.file.Files
import java.nio.file.Path

/**
 * Keeps deleted characters under `archived/`, in the same folders as live saves.
 * An archived name stays retired until its files are moved back by hand.
 */
class CharacterArchive(
    private val root: () -> File,
    private val inUse: (String) -> Boolean,
) {
    fun isArchived(username: String): Boolean =
        username.matches(LocalAccountStore.validName) &&
            IDENTIFYING_FOLDERS.any { archivedFile(it, username).exists() }

    /** Returns null once the character is archived, otherwise a message for the player. */
    fun archive(username: String): String? {
        if (!username.matches(LocalAccountStore.validName)) return FAILED
        if (inUse(username)) return IN_USE
        if (IDENTIFYING_FOLDERS.none { liveFile(it, username).isFile }) return FAILED

        val moved = ArrayList<Pair<Path, Path>>()
        return try {
            for (folder in FOLDERS) {
                val source = liveFile(folder, username)
                if (!source.isFile) continue
                val target = archivedFile(folder, username)
                Files.createDirectories(target.parentFile.toPath())
                // Without REPLACE_EXISTING, an earlier archived save is never overwritten.
                Files.move(source.toPath(), target.toPath())
                moved += source.toPath() to target.toPath()
            }
            null
        } catch (error: IOException) {
            Logger.handle(CharacterArchive::class.java, "archive", "Could not archive $username", error)
            restore(moved)
            FAILED
        }
    }

    private fun restore(moved: List<Pair<Path, Path>>) {
        for ((source, target) in moved.asReversed()) {
            try {
                Files.move(target, source)
            } catch (error: IOException) {
                Logger.handle(CharacterArchive::class.java, "restore", "Could not move $target back to $source", error)
            }
        }
    }

    private fun liveFile(folder: String, username: String) = File(root(), "$folder/$username.json")

    private fun archivedFile(folder: String, username: String) = File(root(), "archived/$folder/$username.json")

    private companion object {
        val IDENTIFYING_FOLDERS = listOf("accounts", "players")
        val FOLDERS = IDENTIFYING_FOLDERS + "highscores"
        const val IN_USE = "That character is still playing or logging out. Try again shortly."
        const val FAILED = "Could not delete the character. Check the launcher output."
    }
}
