package com.rs.db.local

import com.rs.game.model.entity.player.Appearance
import com.rs.game.model.entity.player.Equipment
import com.rs.lib.file.JsonFileManager
import com.rs.lib.util.Logger
import java.io.IOException

/** Lists saved characters and unfinished creations without logging them into the world. */
object LocalCharacters {
    // These field names match the existing player saves.
    private class SavedLook(val appearence: Appearance?, val equipment: Equipment?)

    fun list(): Map<String, ByteArray> {
        val characters = sortedMapOf<String, ByteArray>()
        for (name in names("accounts"))
            characters[name] = byteArrayOf()
        for (name in names("players")) {
            characters[name] = try {
                val json = LocalFileStore.read("players/$name.json")
                val look = json?.let { JsonFileManager.fromJSONString<SavedLook>(it, SavedLook::class.java) }
                look?.appearence?.encodeChatHead(look.equipment ?: Equipment()) ?: byteArrayOf()
            } catch (error: Exception) {
                Logger.handle(LocalCharacters::class.java, "loadPortrait", error)
                byteArrayOf()
            }
        }
        return characters
    }

    private fun names(directory: String): List<String> {
        val folder = LocalFileStore.file(directory)
        if (!folder.exists())
            return emptyList()
        val files = folder.listFiles() ?: throw IOException("Could not read the $directory save directory")
        return files.asSequence()
            .filter { it.isFile && it.extension == "json" }
            .map { it.nameWithoutExtension }
            .filter { it.matches(LocalAccountStore.validName) }
            .toList()
    }
}
