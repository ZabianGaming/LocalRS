package com.rs.net

import com.rs.lib.net.Session
import java.net.InetAddress
import java.net.InetSocketAddress

/** The offline world accepts localhost by default and one explicitly invited address when hosted. */
object LocalPeerAccess {
    private var invitedPeer: InetAddress? = null

    fun invite(address: InetAddress) {
        invitedPeer = address
    }

    @JvmStatic
    fun allows(session: Session): Boolean {
        val address = remoteAddress(session) ?: return false
        return address.isLoopbackAddress || address == invitedPeer
    }

    @JvmStatic
    fun isLocal(session: Session): Boolean = remoteAddress(session)?.isLoopbackAddress == true

    private fun remoteAddress(session: Session): InetAddress? =
        (session.channel.remoteAddress() as? InetSocketAddress)?.address

    fun privateIpv4(value: String): InetAddress {
        val parts = value.split('.')
        require(parts.size == 4) { "Enter a LAN or Tailscale IPv4 address." }
        val bytes = parts.map { part ->
            require(part.length in 1..3 && part.all { it in '0'..'9' } && part.toInt() in 0..255) {
                "Enter a LAN or Tailscale IPv4 address."
            }
            part.toInt().toByte()
        }.toByteArray()
        val address = InetAddress.getByAddress(bytes)
        val tailscale = (bytes[0].toInt() and 255) == 100 && (bytes[1].toInt() and 255) in 64..127
        require(address.isSiteLocalAddress || address.isLoopbackAddress || tailscale) {
            "Use a private LAN or Tailscale address."
        }
        return address
    }
}
