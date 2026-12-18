package com.rs.db.local

import com.rs.net.guest.GuestSaveRegistry
import com.rs.net.guest.GuestSaves

/** Sends a guest's save back over its link and writes everyone else's to this installation. */
class LocalSaveRouter(
    private val registry: GuestSaveRegistry,
    private val disk: (String, String) -> Unit,
) {
    fun write(username: String, json: String) {
        if (registry.isGuest(username))
            registry.send(username, json)
        else
            disk("players/$username.json", json)
    }
}

object LocalSaves {
    private val router = LocalSaveRouter(GuestSaves.get(), LocalFileStore::writeAtomic)

    @JvmStatic
    fun router(): LocalSaveRouter = router
}
