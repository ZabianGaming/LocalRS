package com.rs.db.local

import com.rs.net.guest.FakeGuestLink
import com.rs.net.guest.GuestSaveRegistry
import com.rs.net.guest.GuestSaveWire
import org.junit.jupiter.api.Assertions.assertArrayEquals
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.net.InetAddress

class LocalSaveRouterTest {
    private val peer = InetAddress.getByName("192.168.1.20")
    private val registry = GuestSaveRegistry({ false }, { false }, { false }, { })
    private val diskWrites = mutableListOf<Pair<String, String>>()
    private val router = LocalSaveRouter(registry, { it == "gone" }) { path, json -> diskWrites += path to json }

    @Test
    fun guestSaveGoesToLinkNotDisk() {
        val link = FakeGuestLink()
        registry.register("guest", peer, link, "{}")
        router.write("guest", true, "{}")
        assertArrayEquals(GuestSaveWire.encodeFrame("{}"), link.sent.single())
        assertTrue(diskWrites.isEmpty())
    }

    @Test
    fun hostSaveGoesToDisk() {
        router.write("host", false, "{}")
        assertEquals(listOf("players/host.json" to "{}"), diskWrites)
    }

    @Test
    fun closedGuestLinkNeverFallsBackToDisk() {
        val link = FakeGuestLink()
        registry.register("guest", peer, link, "{}")
        registry.claim("guest", peer)
        link.fireClose()
        router.write("guest", true, "{\"late\":true}")
        assertTrue(diskWrites.isEmpty())
    }

    @Test
    fun finishedGuestSaveNeverFallsBackToDisk() {
        val link = FakeGuestLink()
        registry.register("guest", peer, link, "{}")
        registry.claim("guest", peer)
        registry.finish("guest")
        router.write("guest", true, "{\"afterFinish\":true}")
        assertTrue(diskWrites.isEmpty())
    }

    @Test
    fun guestPlayerWithUnlinkedNameNeverWritesDisk() {
        router.write("someone_else", true, "{}")
        assertTrue(diskWrites.isEmpty())
    }

    @Test
    fun linkedNameStillRoutesToLinkWithoutFlag() {
        val link = FakeGuestLink()
        registry.register("guest", peer, link, "{}")
        router.write("guest", false, "{}")
        assertEquals(1, link.sent.size)
        assertTrue(diskWrites.isEmpty())
    }

    @Test
    fun archivedNameNeverWritesDisk() {
        router.write("gone", false, "{}")
        router.write("host", false, "{}")
        assertEquals(listOf("players/host.json" to "{}"), diskWrites)
    }
}
