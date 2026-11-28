package br.com.lleonardo553.controlergameandroid

import br.com.lleonardo553.controlergameandroid.data.model.ConnectionType
import br.com.lleonardo553.controlergameandroid.data.model.ControllerFamily
import br.com.lleonardo553.controlergameandroid.engine.ControllerCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ControllerCatalogTest {

    @Test
    fun `identifica Sony DualShock 4 v1 e v2 corretamente`() {
        assertEquals(
            ControllerFamily.DUALSHOCK_4,
            ControllerCatalog.identifyFamily(0x054C, 0x05C4, "Wireless Controller"),
        )
        assertEquals(
            ControllerFamily.DUALSHOCK_4,
            ControllerCatalog.identifyFamily(0x054C, 0x09CC, "Sony Interactive Entertainment Wireless Controller"),
        )
        assertTrue(ControllerCatalog.isDualShock4Usb(0x054C, 0x09CC))
    }

    @Test
    fun `identifica DualSense Xbox e Switch Pro`() {
        assertEquals(
            ControllerFamily.DUALSENSE,
            ControllerCatalog.identifyFamily(0x054C, 0x0CE6, "DualSense Wireless Controller"),
        )
        assertEquals(
            ControllerFamily.XBOX,
            ControllerCatalog.identifyFamily(0x045E, 0x0B13, "Xbox Wireless Controller"),
        )
        assertEquals(
            ControllerFamily.NINTENDO_SWITCH,
            ControllerCatalog.identifyFamily(0x057E, 0x2009, "Pro Controller"),
        )
        assertFalse(ControllerCatalog.isDualShock4Usb(0x045E, 0x0B13))
    }

    @Test
    fun `infere tipo de conexao USB ou Bluetooth`() {
        assertEquals(
            ConnectionType.USB,
            ControllerCatalog.inferConnectionType(true, "bt-desc", "Wireless Controller"),
        )
        assertEquals(
            ConnectionType.BLUETOOTH,
            ControllerCatalog.inferConnectionType(false, "bluetooth-hid", "Wireless Controller"),
        )
    }
}
