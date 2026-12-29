package com.rs.net.guest

import com.rs.db.local.LocalAccountStore
import com.rs.db.local.LocalCharacters
import com.rs.db.local.LocalFileStore
import com.rs.game.World

/** The host's registry of guest saves, backed by this installation's saves and world. */
object GuestSaves {
    private val registry = GuestSaveRegistry(
        hostOwns = { name ->
            LocalFileStore.file("players/$name.json").exists() || LocalFileStore.file("accounts/$name.json").exists() ||
                LocalCharacters.isArchived(name)
        },
        isOwnerName = LocalAccountStore::isOwnerName,
        isOnline = World::containsPlayer,
        // Closing the game connection lets the world thread log the player out as usual.
        disconnectPlayer = { name -> World.getPlayerByUsername(name)?.session?.channel?.close() },
    )

    @JvmStatic
    fun get(): GuestSaveRegistry = registry
}
