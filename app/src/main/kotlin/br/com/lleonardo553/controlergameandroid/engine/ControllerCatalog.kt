package br.com.lleonardo553.controlergameandroid.engine

import br.com.lleonardo553.controlergameandroid.data.model.ConnectionType
import br.com.lleonardo553.controlergameandroid.data.model.ControllerFamily

object ControllerCatalog {

    const val VENDOR_SONY = 0x054C
    const val VENDOR_MICROSOFT = 0x045E
    const val VENDOR_NINTENDO = 0x057E
    const val VENDOR_8BITDO = 0x2DC8
    const val VENDOR_LOGITECH = 0x046D

    val DS4_PRODUCT_IDS = setOf(0x05C4, 0x09CC, 0x0BA0)
    val DUALSENSE_PRODUCT_IDS = setOf(0x0CE6, 0x0DF2)

    fun identifyFamily(vendorId: Int, productId: Int, deviceName: String): ControllerFamily {
        val lowerName = deviceName.lowercase()
        return when {
            vendorId == VENDOR_SONY && productId in DS4_PRODUCT_IDS -> ControllerFamily.DUALSHOCK_4
            vendorId == VENDOR_SONY && productId in DUALSENSE_PRODUCT_IDS -> ControllerFamily.DUALSENSE
            vendorId == VENDOR_SONY -> {
                if ("dualsense" in lowerName) ControllerFamily.DUALSENSE else ControllerFamily.DUALSHOCK_4
            }
            vendorId == VENDOR_MICROSOFT || "xbox" in lowerName -> ControllerFamily.XBOX
            vendorId == VENDOR_NINTENDO || "pro controller" in lowerName || "joy-con" in lowerName ->
                ControllerFamily.NINTENDO_SWITCH
            vendorId == VENDOR_8BITDO || "8bitdo" in lowerName -> ControllerFamily.EIGHT_BIT_DO
            "dualshock" in lowerName || "wireless controller" in lowerName && "ps4" in lowerName ->
                ControllerFamily.DUALSHOCK_4
            "dualsense" in lowerName -> ControllerFamily.DUALSENSE
            else -> ControllerFamily.GENERIC
        }
    }

    fun isDualShock4Usb(vendorId: Int, productId: Int): Boolean {
        return vendorId == VENDOR_SONY && (productId == 0x05C4 || productId == 0x09CC)
    }

    fun inferConnectionType(
        isUsbDeviceAttached: Boolean,
        descriptor: String,
        deviceName: String,
    ): ConnectionType {
        if (isUsbDeviceAttached) return ConnectionType.USB
        val descLower = descriptor.lowercase()
        val nameLower = deviceName.lowercase()
        return when {
            "usb" in descLower || "/dev/bus/usb" in descLower -> ConnectionType.USB
            "bluetooth" in descLower || "bt" in descLower || "wireless" in nameLower ->
                ConnectionType.BLUETOOTH
            else -> ConnectionType.BLUETOOTH
        }
    }
}
