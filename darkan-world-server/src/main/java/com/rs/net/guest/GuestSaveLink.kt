package com.rs.net.guest

import com.google.gson.JsonParser
import com.rs.db.local.LocalFileStore
import com.rs.lib.util.Logger
import java.io.BufferedInputStream
import java.io.DataInputStream
import java.io.IOException
import java.net.InetSocketAddress
import java.net.Socket

/**
 * The joining player's end of a guest save link. It uploads the chosen character's local
 * save and then writes every save the host sends back.
 */
class GuestSaveLink(
    private val read: (String) -> String?,
    private val write: (String, String) -> Unit,
) {
    private var socket: Socket? = null

    /** Returns null once the host accepts the save, otherwise a message for the player. */
    @Synchronized
    fun open(target: InetSocketAddress, username: String): String? {
        close()
        val path = "players/$username.json"
        val connection = Socket()
        try {
            connection.connect(target, TIMEOUT_MS)
            connection.soTimeout = TIMEOUT_MS
            connection.getOutputStream().apply {
                write(GuestSaveWire.encodeUpload(username, read(path) ?: ""))
                flush()
            }
            val input = DataInputStream(BufferedInputStream(connection.getInputStream()))
            val status = input.read()
            if (status != GuestSaveWire.ACCEPTED) {
                connection.close()
                return if (status < 0) UNREACHABLE else GuestSaveWire.statusMessage(status)
            }
            connection.soTimeout = 0
            socket = connection
            Thread({ receive(connection, input, username, path) }, "guest-save-link-$username")
                .apply { isDaemon = true }
                .start()
            return null
        } catch (error: IOException) {
            connection.close()
            Logger.handle(GuestSaveLink::class.java, "open", "Could not open a guest save link to $target", error)
            return UNREACHABLE
        }
    }

    @Synchronized
    fun close() {
        socket?.close()
        socket = null
    }

    private fun receive(connection: Socket, input: DataInputStream, username: String, path: String) {
        try {
            while (true) {
                val json = GuestSaveWire.readFrame(input) ?: break
                if (isSave(json))
                    write(path, json)
                else
                    Logger.warn(GuestSaveLink::class.java, "receive", "Ignored an unreadable save for $username from the host.")
            }
        } catch (error: IOException) {
            if (!connection.isClosed)
                Logger.handle(GuestSaveLink::class.java, "receive", "Guest save link for $username closed", error)
        } finally {
            connection.close()
        }
    }

    private fun isSave(json: String): Boolean =
        runCatching { JsonParser.parseString(json).isJsonObject }.getOrDefault(false)

    private companion object {
        const val TIMEOUT_MS = 2500
        const val UNREACHABLE = "Could not reach the host's world."
    }
}

/** This installation's guest save link, reading and writing its own saves folder. */
object GuestSaveLinks {
    private val link = GuestSaveLink(LocalFileStore::read, LocalFileStore::writeAtomic)

    @JvmStatic
    fun local(): GuestSaveLink = link
}
