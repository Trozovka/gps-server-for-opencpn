package com.trozovka.gpsserver.core.network

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class NetworkInterfacesTest {
    @Test
    fun usbTetheringIsShownAsUsbCable() {
        assertEquals(NetworkInterfaces.USB, NetworkInterfaces.kindOf("rndis0"))
        assertEquals(NetworkInterfaces.USB, NetworkInterfaces.kindOf("usb0"))
        assertEquals(NetworkInterfaces.USB, NetworkInterfaces.kindOf("ncm0"))
    }

    @Test
    fun wifiAndHotspot() {
        assertEquals(NetworkInterfaces.WIFI, NetworkInterfaces.kindOf("wlan0"))
        assertEquals(NetworkInterfaces.HOTSPOT, NetworkInterfaces.kindOf("swlan0"))
        assertEquals(NetworkInterfaces.HOTSPOT, NetworkInterfaces.kindOf("ap0"))
    }

    @Test
    fun mobileDataAndVpnAreLeftOut() {
        listOf("rmnet_data0", "ccmni1", "v4-rmnet_data0", "tun0", "dummy0").forEach {
            assertNull(it, NetworkInterfaces.kindOf(it))
        }
    }

    @Test
    fun unknownNetworksAreStillShown() {
        assertEquals(NetworkInterfaces.OTHER, NetworkInterfaces.kindOf("eth0"))
    }

    @Test
    fun usbCableComesFirst() {
        val sorted = NetworkInterfaces.sorted(
            listOf(
                PhoneAddress("10.0.0.5", NetworkInterfaces.WIFI),
                PhoneAddress("172.16.1.1", NetworkInterfaces.OTHER),
                PhoneAddress("192.168.42.129", NetworkInterfaces.USB),
                PhoneAddress("10.0.0.5", NetworkInterfaces.WIFI),
            ),
        )
        assertEquals(listOf("192.168.42.129", "10.0.0.5", "172.16.1.1"), sorted.map { it.address })
    }

    @Test
    fun playBuildShowsTheAddressWithoutTheWordUsb() {
        val shown = NetworkInterfaces.withoutUsbWords(
            listOf(PhoneAddress("192.168.42.129", NetworkInterfaces.USB), PhoneAddress("10.0.0.5", NetworkInterfaces.WIFI)),
        )
        assertEquals(listOf("10.0.0.5", "192.168.42.129"), shown.map { it.address })
        assertEquals(listOf(NetworkInterfaces.WIFI, NetworkInterfaces.OTHER), shown.map { it.kind })
    }
}
