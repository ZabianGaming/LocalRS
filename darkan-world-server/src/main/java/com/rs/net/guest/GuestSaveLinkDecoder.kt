package com.rs.net.guest

import com.google.gson.JsonParser
import com.rs.lib.io.InputStream
import com.rs.lib.net.Decoder
import com.rs.lib.net.Session
import io.netty.buffer.Unpooled
import io.netty.channel.Channel
import io.netty.channel.ChannelFutureListener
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
        return GuestSaves.get().register(upload.username, peer, NettyGuestLink(session.channel), upload.json)
    }

    private fun isSave(json: String): Boolean =
        json.isEmpty() || runCatching { JsonParser.parseString(json).isJsonObject }.getOrDefault(false)

    /** The guest sends nothing after its upload. */
    private class DiscardDecoder(session: Session) : Decoder(session) {
        override fun decode(stream: InputStream): Int = stream.offset + stream.remaining
    }
}

/** The host's end of a guest save link on a Netty channel. */
internal class NettyGuestLink(private val channel: Channel) : GuestLink {
    override fun send(bytes: ByteArray) {
        channel.writeAndFlush(Unpooled.wrappedBuffer(bytes))
    }

    /** Closes only after every queued save has been written, so the final save arrives whole. */
    override fun close() {
        channel.writeAndFlush(Unpooled.EMPTY_BUFFER).addListener(ChannelFutureListener.CLOSE)
    }

    override fun onClose(action: () -> Unit) {
        channel.closeFuture().addListener { action() }
    }
}
