package com.rs.db.local

import com.rs.lib.util.Logger
import com.rs.net.guest.GuestSaveRegistry
import com.rs.net.guest.GuestSaves

/** Sends a guest's save back over its link and writes everyone else's to this installation. */
class LocalSaveRouter(
    private val registry: GuestSaveRegistry,
    private val isArchived: (String) -> Boolean,
    private val disk: (String, String) -> Unit,
) {
    /**
     * A guest player's save never reaches this installation's disk, even after its link is
     * finished or if its name no longer matches the link it joined through.
     */
    fun write(username: String, guest: Boolean, json: String) {
        if (guest || registry.isGuest(username))
            registry.send(username, json)
        else if (isArchived(username))
            Logger.warn(LocalSaveRouter::class.java, "write", "Dropped a late save for $username: the character was deleted.")
        else
            disk("players/$username.json", json)
    }
}

object LocalSaves {
    private val router = LocalSaveRouter(GuestSaves.get(), LocalCharacters::isArchived, LocalFileStore::writeAtomic)

    @JvmStatic
    fun router(): LocalSaveRouter = router
}
