package com.rs.net.guest

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import java.io.ByteArrayInputStream
import java.io.DataInputStream
import java.nio.ByteBuffer

class GuestSaveWireTest {
    @Test
    fun uploadRoundTrip() {
        val bytes = GuestSaveWire.encodeUpload("zabian", "{\"a\":1}")
        assertEquals(GuestSaveWire.TYPE, bytes[0].toInt())
        assertEquals(
            GuestSaveWire.UploadParse.Complete(1, "zabian", "{\"a\":1}", bytes.size - 1),
            GuestSaveWire.parseUpload(bytes, 1, bytes.size - 1)
        )
    }

    @Test
    fun emptySaveRoundTrip() {
        val bytes = GuestSaveWire.encodeUpload("new_guy", "")
        val parsed = GuestSaveWire.parseUpload(bytes, 1, bytes.size - 1) as GuestSaveWire.UploadParse.Complete
        assertEquals("", parsed.json)
        assertEquals("new_guy", parsed.username)
    }

    @Test
    fun partialUploadNeedsMore() {
        val bytes = GuestSaveWire.encodeUpload("zabian", "{\"a\":1}")
        for (length in 0 until bytes.size - 1)
            assertEquals(GuestSaveWire.UploadParse.NeedMore, GuestSaveWire.parseUpload(bytes, 1, length), "length $length")
    }

    @Test
    fun oversizeUploadRejected() {
        val name = "zabian".toByteArray()
        val header = ByteBuffer.allocate(1 + 4 + name.size + 4)
            .put(GuestSaveWire.VERSION.toByte()).putInt(name.size).put(name).putInt(GuestSaveWire.MAX_BYTES + 1)
            .array()
        assertEquals(
            GuestSaveWire.UploadParse.Rejected(GuestSaveWire.TOO_LARGE),
            GuestSaveWire.parseUpload(header, 0, header.size)
        )
    }

    @Test
    fun frameRoundTrip() {
        val json = "{\"skills\":[1,2,3]}"
        val input = DataInputStream(ByteArrayInputStream(GuestSaveWire.encodeFrame(json)))
        assertEquals(json, GuestSaveWire.readFrame(input))
        assertNull(GuestSaveWire.readFrame(input))
    }
}
