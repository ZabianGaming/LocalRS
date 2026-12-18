package com.rs.net.guest

import io.netty.bootstrap.Bootstrap
import io.netty.channel.ChannelInitializer
import io.netty.channel.nio.NioEventLoopGroup
import io.netty.channel.socket.SocketChannel
import io.netty.channel.socket.nio.NioSocketChannel
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import java.io.DataInputStream
import java.net.InetAddress
import java.net.ServerSocket
import java.util.concurrent.CompletableFuture
import java.util.concurrent.TimeUnit
import kotlin.concurrent.thread

class NettyGuestLinkTest {
    @Test
    fun finishDeliversTheWholeFinalSaveBeforeClosing() {
        val json = "{\"bank\":\"" + "x".repeat(4 * 1024 * 1024) + "\"}"
        val received = CompletableFuture<String?>()
        ServerSocket(0, 1, InetAddress.getLoopbackAddress()).use { server ->
            thread(isDaemon = true) {
                server.accept().use { socket ->
                    socket.receiveBufferSize = 4096
                    Thread.sleep(500) // a slow guest leaves most of the frame queued on the host
                    received.complete(runCatching { GuestSaveWire.readFrame(DataInputStream(socket.getInputStream())) }.getOrNull())
                }
            }
            val group = NioEventLoopGroup(1)
            try {
                val channel = Bootstrap().group(group).channel(NioSocketChannel::class.java)
                    .handler(object : ChannelInitializer<SocketChannel>() {
                        override fun initChannel(ch: SocketChannel) {}
                    })
                    .connect(server.localSocketAddress).sync().channel()
                val link = NettyGuestLink(channel)
                link.send(GuestSaveWire.encodeFrame(json))
                link.close()
                assertEquals(json.length, received.get(20, TimeUnit.SECONDS)?.length)
            } finally {
                group.shutdownGracefully(0, 1, TimeUnit.SECONDS)
            }
        }
    }
}
