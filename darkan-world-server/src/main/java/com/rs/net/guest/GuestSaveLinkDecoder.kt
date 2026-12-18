package com.rs.net.guest

import com.google.gson.JsonParser
import com.rs.lib.io.InputStream
import com.rs.lib.net.Decoder
import com.rs.lib.net.Session
import io.netty.buffer.Unpooled
import java.net.InetSocketAddress

/** Accepts a joining player's save on the host's game port (connection type 16). */
object GuestSaveLinkDecoder {
    /** Called after the type byte was read. Returns 0 until the whole upload has arrived. */
    @JvmStatic
    fun decode(session: Session, stream: InputStream): Int {
        val start = stream.offset
        val parsed = GuestSaveWire.parseUpload(stream.buffer, start, stream.remaining)
        val status = when (parsed) {
            GuestSaveWire.UploadParse.NeedMore -> return 0
            is GuestSaveWire.UploadParse.Rejected -> parsed.status
            is GuestSaveWire.UploadParse.Complete -> register(session, parsed)
        }
        session.write(Unpooled.wrappedBuffer(byteArrayOf(status.toByte())))
        if (status != GuestSaveWire.ACCEPTED) {
            session.channel.close()
            return -1
        }
        session.setDecoder(DiscardDecoder(session))
        return start + (parsed as GuestSaveWire.UploadParse.Complete).consumed
    }

    private fun register(session: Session, upload: GuestSaveWire.UploadParse.Complete): Int {
        if (!isSave(upload.json)) return GuestSaveWire.BAD_SAVE
        val peer = (session.channel.remoteAddress() as? InetSocketAddress)?.address ?: return GuestSaveWire.BAD_NAME
        return GuestSaves.get().register(upload.username, peer, NettyGuestLink(session), upload.json)
    }

    private fun isSave(json: String): Boolean =
        json.isEmpty() || runCatching { JsonParser.parseString(json).isJsonObject }.getOrDefault(false)

    private class NettyGuestLink(private val session: Session) : GuestLink {
        override fun send(bytes: ByteArray) {
            session.write(Unpooled.wrappedBuffer(bytes))
        }

        override fun close() {
            session.channel.close()
        }

        override fun onClose(action: () -> Unit) {
            session.channel.closeFuture().addListener { action() }
        }
    }

    /** The guest sends nothing after its upload. */
    private class DiscardDecoder(session: Session) : Decoder(session) {
        override fun decode(stream: InputStream): Int = stream.offset + stream.remaining
    }
}
