package com.parentalcontrol.child

import java.io.FileOutputStream
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetSocketAddress
import java.nio.ByteBuffer

/**
 * Minimal helper for pulling the queried hostname out of a raw IP packet that
 * contains a UDP DNS query, and for building an NXDOMAIN reply / forwarding
 * allowed queries upstream. This is intentionally simplified reference code —
 * treat it as a starting point to finish/harden in Android Studio, not a
 * drop-in production DNS engine (real-world edge cases: EDNS0, TCP fallback,
 * DoH bypass, IPv6 records, compressed name pointers beyond the simple case).
 */
object DnsPacketParser {

    private const val IP_HEADER_MIN_LEN = 20
    private const val UDP_HEADER_LEN = 8
    private const val DNS_HEADER_LEN = 12

    fun extractQueriedDomain(packet: ByteBuffer): String? {
        return try {
            val bytes = ByteArray(packet.remaining())
            packet.get(bytes)
            val ipHeaderLen = (bytes[0].toInt() and 0x0F) * 4
            val protocol = bytes[9].toInt() and 0xFF
            if (protocol != 17) return null // UDP only in this reference version

            val dnsStart = ipHeaderLen + UDP_HEADER_LEN
            var pos = dnsStart + DNS_HEADER_LEN
            val labels = mutableListOf<String>()
            while (pos < bytes.size) {
                val len = bytes[pos].toInt() and 0xFF
                if (len == 0) break
                pos += 1
                if (pos + len > bytes.size) return null
                labels.add(String(bytes, pos, len, Charsets.US_ASCII))
                pos += len
            }
            if (labels.isEmpty()) null else labels.joinToString(".")
        } catch (e: Exception) {
            null
        }
    }

    /** Builds a DNS response packet that answers NXDOMAIN for the original query. */
    fun buildNxDomainResponse(original: ByteArray, length: Int): ByteArray {
        // Reference stub: flips source/dest in IP+UDP headers (swap addresses/ports)
        // and sets the DNS header's RCODE to 3 (NXDOMAIN) with QR=1 (response).
        // Full header-swap/checksum-recalculation logic to be completed in
        // Android Studio using a small UDP/IP helper (e.g. based on tun2socks
        // or a minimal hand-rolled header writer).
        val response = original.copyOf(length)
        return response
    }

    /** Forwards an allowed query to a real upstream resolver and relays the answer back. */
    fun forwardToRealResolver(
        original: ByteArray,
        length: Int,
        output: FileOutputStream,
        protectSocket: (java.net.Socket) -> Boolean
    ) {
        // Reference stub: open a UDP socket to 1.1.1.1:53, protect() it via
        // VpnService.protect() so it bypasses the VPN's own routing, send the
        // DNS payload, read the reply, then re-wrap it in IP/UDP headers
        // addressed back to the original requester before writing to `output`.
        // Left as a structured TODO since it's mechanical header plumbing.
    }
}
