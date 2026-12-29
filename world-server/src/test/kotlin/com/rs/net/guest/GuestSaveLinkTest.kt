package com.rs.net.guest

import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.io.DataInputStream
import java.io.DataOutputStream
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.ServerSocket
import java.net.Socket
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.LinkedBlockingQueue
import java.util.concurrent.TimeUnit
import kotlin.concurrent.thread

class GuestSaveLinkTest {
    private val server = ServerSocket(0, 1, InetAddress.getLoopbackAddress())
    private val target = InetSocketAddress(InetAddress.getLoopbackAddress(), server.localPort)
    private val writes = LinkedBlockingQueue<Pair<String, String>>()
    private val localSaves = mutableMapOf("players/zabian.json" to "{\"v\":1}")
    private val link = GuestSaveLink({ localSaves[it] }) { path, json -> writes += path to json }
    private val uploads = CopyOnWriteArrayList<GuestSaveWire.UploadParse.Complete>()

    @AfterEach
    fun cleanUp() {
        link.close()
        server.close()
    }

    /** Plays the host: reads one upload, replies with [status], then pushes [frames]. */
    private fun host(status: Int, vararg frames: ByteArray) = thread(isDaemon = true) {
        server.accept().use { socket: Socket ->
            val input = DataInputStream(socket.getInputStream())
            assertEquals(GuestSaveWire.TYPE, input.readUnsignedByte())
            val version = input.readUnsignedByte()
            val name = ByteArray(input.readInt()).also(input::readFully)
            val save = ByteArray(input.readInt()).also(input::readFully)
            uploads += GuestSaveWire.UploadParse.Complete(version, String(name), String(save), 0)
            val output = DataOutputStream(socket.getOutputStream())
            output.write(status)
            frames.forEach(output::write)
            output.flush()
            input.read() // hold the socket open until the guest closes it
        }
    }

    @Test
    fun uploadsLocalSaveAndWritesPushedFrames() {
        host(GuestSaveWire.ACCEPTED, GuestSaveWire.encodeFrame("{\"v\":2}"))
        assertNull(link.open(target, "zabian"))
        assertTrue(link.isAway("zabian"))
        assertFalse(link.isAway("another"))
        assertEquals("players/zabian.json" to "{\"v\":2}", writes.poll(2, TimeUnit.SECONDS))
        assertEquals("zabian", uploads.single().username)
        assertEquals("{\"v\":1}", uploads.single().json)
        link.close()
        assertFalse(link.isAway("zabian"))
    }

    @Test
    fun newCharacterUploadsEmptySave() {
        host(GuestSaveWire.ACCEPTED)
        assertNull(link.open(target, "fresh"))
        assertEquals("", uploads.single().json)
    }

    @Test
    fun rejectionReturnsMessage() {
        host(GuestSaveWire.HOST_CHARACTER)
        assertEquals("The host already has a character with that name.", link.open(target, "zabian"))
        assertFalse(link.isAway("zabian"))
        assertNull(writes.poll(200, TimeUnit.MILLISECONDS))
    }

    @Test
    fun corruptFrameKeepsPreviousSave() {
        host(GuestSaveWire.ACCEPTED, GuestSaveWire.encodeFrame("not json"), GuestSaveWire.encodeFrame("{\"v\":3}"))
        assertNull(link.open(target, "zabian"))
        assertEquals("players/zabian.json" to "{\"v\":3}", writes.poll(2, TimeUnit.SECONDS))
        assertTrue(writes.isEmpty())
    }

    @Test
    fun unreachableHostReturnsMessage() {
        val port = server.localPort
        server.close()
        assertEquals(
            "Could not reach the host's world.",
            link.open(InetSocketAddress(InetAddress.getLoopbackAddress(), port), "zabian")
        )
    }
}
