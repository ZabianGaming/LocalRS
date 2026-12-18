package com.rs.net.guest

import org.junit.jupiter.api.Assertions.assertArrayEquals
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.net.InetAddress

class FakeGuestLink : GuestLink {
    val events = mutableListOf<String>()
    val sent = mutableListOf<ByteArray>()
    private val closeActions = mutableListOf<() -> Unit>()
    var closed = false

    override fun send(bytes: ByteArray) {
        sent += bytes
        events += "send"
    }

    override fun close() {
        if (closed) return
        events += "close"
        fireClose()
    }

    override fun onClose(action: () -> Unit) {
        closeActions += action
    }

    fun fireClose() {
        closed = true
        closeActions.forEach { it() }
    }
}

class GuestSaveRegistryTest {
    private val peer = InetAddress.getByName("192.168.1.20")
    private val otherPeer = InetAddress.getByName("192.168.1.21")
    private val hostNames = mutableSetOf("hostguy")
    private val online = mutableSetOf<String>()
    private val disconnected = mutableListOf<String>()
    private val registry = GuestSaveRegistry(
        hostOwns = { it in hostNames },
        isOwnerName = { it == "root" },
        isOnline = { it in online },
        disconnectPlayer = { disconnected += it }
    )

    @Test
    fun registerAcceptsUnknownName() {
        assertEquals(GuestSaveWire.ACCEPTED, registry.register("zabian", peer, FakeGuestLink(), "{}"))
        assertTrue(registry.isGuest("zabian"))
    }

    @Test
    fun rejectsHostCharacter() {
        assertEquals(GuestSaveWire.HOST_CHARACTER, registry.register("hostguy", peer, FakeGuestLink(), "{}"))
        assertFalse(registry.isGuest("hostguy"))
    }

    @Test
    fun rejectsOwnerName() {
        assertEquals(GuestSaveWire.OWNER_NAME, registry.register("root", peer, FakeGuestLink(), "{}"))
    }

    @Test
    fun rejectsOnlineName() {
        online += "busy"
        assertEquals(GuestSaveWire.IN_USE, registry.register("busy", peer, FakeGuestLink(), "{}"))
    }

    @Test
    fun rejectsSecondRegistration() {
        registry.register("zabian", peer, FakeGuestLink(), "{}")
        assertEquals(GuestSaveWire.IN_USE, registry.register("zabian", peer, FakeGuestLink(), "{}"))
    }

    @Test
    fun rejectsInvalidName() {
        assertEquals(GuestSaveWire.BAD_NAME, registry.register("Bad Name", peer, FakeGuestLink(), "{}"))
    }

    @Test
    fun claimOnceFromSamePeer() {
        registry.register("zabian", peer, FakeGuestLink(), "{\"v\":1}")
        assertNull(registry.claim("zabian", otherPeer))
        assertEquals("{\"v\":1}", registry.claim("zabian", peer))
        assertNull(registry.claim("zabian", peer))
    }

    @Test
    fun sendWritesFrame() {
        val link = FakeGuestLink()
        registry.register("zabian", peer, link, "{}")
        registry.send("zabian", "{\"v\":2}")
        assertArrayEquals(GuestSaveWire.encodeFrame("{\"v\":2}"), link.sent.single())
    }

    @Test
    fun closedLinkKeepsNameGuestOwnedUntilFinished() {
        val link = FakeGuestLink()
        registry.register("zabian", peer, link, "{}")
        registry.claim("zabian", peer)
        link.fireClose()
        assertTrue(registry.isGuest("zabian"))
        assertEquals(listOf("zabian"), disconnected)
        registry.send("zabian", "{}")
        assertTrue(link.sent.isEmpty())
        registry.finish("zabian")
        assertFalse(registry.isGuest("zabian"))
    }

    @Test
    fun closeWithoutLoginReleases() {
        val link = FakeGuestLink()
        registry.register("zabian", peer, link, "{}")
        link.fireClose()
        assertFalse(registry.isGuest("zabian"))
        assertTrue(disconnected.isEmpty())
        assertEquals(GuestSaveWire.ACCEPTED, registry.register("zabian", peer, FakeGuestLink(), "{}"))
    }

    @Test
    fun finishSendsThenCloses() {
        val link = FakeGuestLink()
        registry.register("zabian", peer, link, "{}")
        registry.claim("zabian", peer)
        registry.send("zabian", "{\"final\":true}")
        registry.finish("zabian")
        assertEquals(listOf("send", "close"), link.events)
        assertFalse(registry.isGuest("zabian"))
        assertTrue(disconnected.isEmpty())
    }

    @Test
    fun finishIgnoresHostCharacters() {
        registry.finish("hostguy")
        assertFalse(registry.isGuest("hostguy"))
    }
}
