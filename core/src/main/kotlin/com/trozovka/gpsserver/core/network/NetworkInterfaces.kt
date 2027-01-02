package com.trozovka.gpsserver.core.network

import java.net.Inet4Address
import java.net.NetworkInterface

/** One address of this phone that a laptop can reach, and how the laptop is joined to it. */
data class PhoneAddress(val address: String, val kind: String)

/**
 * The phone's IPv4 addresses a laptop can use. The server itself listens on all of them (0.0.0.0),
 * so a laptop on a USB cable (USB tethering), on the same Wi-Fi or on the phone's hotspot all work.
 */
object NetworkInterfaces {

    const val USB = "USB cable"
    const val WIFI = "Wi-Fi"
    const val HOTSPOT = "Hotspot"
    const val OTHER = "Other"

    /**
     * What a network of the phone is, from its Android interface name. Null for networks a laptop
     * can never reach: mobile data and VPN.
     */
    fun kindOf(interfaceName: String): String? {
        val name = interfaceName.lowercase()
        return when {
            listOf("rndis", "usb", "ncm").any { name.startsWith(it) } -> USB
            listOf("swlan", "ap", "softap").any { name.startsWith(it) } -> HOTSPOT
            name.startsWith("wlan") -> WIFI
            listOf("rmnet", "r_rmnet", "rev_rmnet", "ccmni", "pdp", "seth", "v4-", "clat", "dummy", "tun", "ppp", "ipsec")
                .any { name.startsWith(it) } -> null
            else -> OTHER
        }
    }

    /**
     * The Google Play build says nothing about a USB cable yet: such an address still shows there, as "Other".
     */
    fun withoutUsbWords(addresses: List<PhoneAddress>): List<PhoneAddress> =
        sorted(addresses.map { if (it.kind == USB) it.copy(kind = OTHER) else it })

    /** The addresses as this build names them. */
    fun listAddressesFor(packageName: String): List<PhoneAddress> =
        listAddresses().let { if (packageName.endsWith(".play")) withoutUsbWords(it) else it }

    /** USB cable first (the drawing on the first page), then Wi-Fi, hotspot and anything else. */
    fun sorted(addresses: List<PhoneAddress>): List<PhoneAddress> {
        val order = listOf(USB, WIFI, HOTSPOT, OTHER)
        return addresses.distinctBy { it.address }.sortedBy { order.indexOf(it.kind) }
    }

    fun listAddresses(): List<PhoneAddress> {
        return try {
            sorted(
                NetworkInterface.getNetworkInterfaces().asSequence()
                    .filter { it.isUp && !it.isLoopback }
                    .flatMap { iface ->
                        val kind = kindOf(iface.name ?: "") ?: return@flatMap emptySequence()
                        iface.inetAddresses.asSequence()
                            .filterIsInstance<Inet4Address>()
                            .mapNotNull { it.hostAddress }
                            .map { PhoneAddress(it, kind) }
                    }
                    .toList(),
            )
        } catch (e: Exception) {
            emptyList()
        }
    }

    /** Only the address numbers, as older callers used them. */
    fun listIPv4Addresses(): List<String> = listAddresses().map { it.address }
}
