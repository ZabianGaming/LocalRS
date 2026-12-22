package com.rs.net.guest

import com.rs.lib.util.Logger
import java.net.InetAddress

/** The host's end of one guest save link. */
interface GuestLink {
    fun send(bytes: ByteArray)
    fun close()
    fun onClose(action: () -> Unit)
}

/**
 * Saves that joining players brought to this host. A registered name stays guest-owned
 * until its player finishes, so a guest's progress is never written to the host's disk,
 * even after the link drops.
 */
class GuestSaveRegistry(
    private val hostOwns: (String) -> Boolean,
    private val isOwnerName: (String) -> Boolean,
    private val isOnline: (String) -> Boolean,
    private val disconnectPlayer: (String) -> Unit,
) {
    private class Entry(val peer: InetAddress, val link: GuestLink, var json: String?) {
        var claimed = false
        var linkOpen = true
    }

    private val entries = HashMap<String, Entry>()

    @Synchronized
    fun register(username: String, peer: InetAddress, link: GuestLink, json: String): Int {
        val status = when {
            !username.matches(VALID_NAME) -> GuestSaveWire.BAD_NAME
            isOwnerName(username) -> GuestSaveWire.OWNER_NAME
            hostOwns(username) -> GuestSaveWire.HOST_CHARACTER
            username in entries || isOnline(username) -> GuestSaveWire.IN_USE
            else -> GuestSaveWire.ACCEPTED
        }
        if (status != GuestSaveWire.ACCEPTED) return status
        val entry = Entry(peer, link, json)
        entries[username] = entry
        link.onClose { linkClosed(username, entry) }
        return status
    }

    /** Hands the uploaded save to login once, and only to the peer that uploaded it. */
    @Synchronized
    fun claim(username: String, peer: InetAddress): String? {
        val entry = entries[username] ?: return null
        if (entry.claimed || !entry.linkOpen || entry.peer != peer) return null
        entry.claimed = true
        return entry.json.also { entry.json = null }
    }

    @Synchronized
    fun isGuest(username: String): Boolean = username in entries

    @Synchronized
    fun isConnected(username: String): Boolean = entries[username]?.linkOpen == true

    fun send(username: String, json: String) {
        val entry = synchronized(this) { entries[username]?.takeIf { it.linkOpen } }
        if (entry == null) {
            Logger.warn(GuestSaveRegistry::class.java, "send", "Dropped a save for $username: its guest link is closed.")
            return
        }
        entry.link.send(GuestSaveWire.encodeFrame(json))
    }

    /** Called after a guest's final save. Releases the name and closes the link. */
    fun finish(username: String) {
        val entry = synchronized(this) { entries.remove(username) } ?: return
        entry.link.close()
    }

    private fun linkClosed(username: String, entry: Entry) {
        val disconnect = synchronized(this) {
            if (entries[username] !== entry) return
            entry.linkOpen = false
            if (!entry.claimed) {
                entries.remove(username)
                false
            } else true
        }
        if (disconnect) disconnectPlayer(username)
    }

    companion object {
        private val VALID_NAME = Regex("[a-z0-9_]{1,12}")
    }
}
