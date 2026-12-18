package com.rs.net.guest

import com.rs.db.local.LocalAccountStore
import com.rs.db.local.LocalFileStore
import com.rs.game.World

/** The host's registry of guest saves, backed by this installation's saves and world. */
object GuestSaves {
    private val registry = GuestSaveRegistry(
        hostOwns = { name ->
            LocalFileStore.file("players/$name.json").exists() || LocalFileStore.file("accounts/$name.json").exists()
        },
        isOwnerName = LocalAccountStore::isOwnerName,
        isOnline = World::containsPlayer,
        disconnectPlayer = { name -> World.getPlayerByUsername(name)?.forceLogout() },
    )

    @JvmStatic
    fun get(): GuestSaveRegistry = registry
}
