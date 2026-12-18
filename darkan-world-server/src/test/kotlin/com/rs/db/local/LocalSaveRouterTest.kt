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
    private val router = LocalSaveRouter(registry) { path, json -> diskWrites += path to json }

    @Test
    fun guestSaveGoesToLinkNotDisk() {
        val link = FakeGuestLink()
        registry.register("guest", peer, link, "{}")
        router.write("guest", "{}")
        assertArrayEquals(GuestSaveWire.encodeFrame("{}"), link.sent.single())
        assertTrue(diskWrites.isEmpty())
    }

    @Test
    fun hostSaveGoesToDisk() {
        router.write("host", "{}")
        assertEquals(listOf("players/host.json" to "{}"), diskWrites)
    }

    @Test
    fun closedGuestLinkNeverFallsBackToDisk() {
        val link = FakeGuestLink()
        registry.register("guest", peer, link, "{}")
        registry.claim("guest", peer)
        link.fireClose()
        router.write("guest", "{\"late\":true}")
        assertTrue(diskWrites.isEmpty())
    }
}
