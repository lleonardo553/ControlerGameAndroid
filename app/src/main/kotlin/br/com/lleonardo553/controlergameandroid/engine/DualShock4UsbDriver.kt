package br.com.lleonardo553.controlergameandroid.engine

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.hardware.usb.UsbConstants
import android.hardware.usb.UsbDevice
import android.hardware.usb.UsbDeviceConnection
import android.hardware.usb.UsbEndpoint
import android.hardware.usb.UsbInterface
import android.hardware.usb.UsbManager
import android.os.Build

/**
 * Driver USB HID direto para controle Sony DualShock 4 (PS4) conectado via cabo USB OTG.
 * Envia o Output Report 0x05 oficial (motores de vibração esquerdo/direito + barra de LED RGB).
 */
class DualShock4UsbDriver(
    context: Context,
) {
    private val appContext = context.applicationContext
    private val usbManager = appContext.getSystemService(Context.USB_SERVICE) as? UsbManager

    private var activeConnection: UsbDeviceConnection? = null
    private var activeInterface: UsbInterface? = null
    private var activeOutEndpoint: UsbEndpoint? = null
    private var connectedDeviceName: String? = null

    fun findConnectedDualShock4(): UsbDevice? {
        val list = usbManager?.deviceList?.values ?: return null
        return list.firstOrNull { ControllerCatalog.isDualShock4Usb(it.vendorId, it.productId) }
    }

    fun hasPermission(device: UsbDevice): Boolean {
        return usbManager?.hasPermission(device) == true
    }

    fun requestPermission(device: UsbDevice) {
        val manager = usbManager ?: return
        val intent = Intent(ACTION_USB_PERMISSION).setPackage(appContext.packageName)
        val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
        } else {
            PendingIntent.FLAG_UPDATE_CURRENT
        }
        val pendingIntent = PendingIntent.getBroadcast(
            appContext,
            device.deviceId,
            intent,
            flags,
        )
        manager.requestPermission(device, pendingIntent)
    }

    @Synchronized
    fun sendOutputReport(
        leftMotor: Int,
        rightMotor: Int,
        red: Int,
        green: Int,
        blue: Int,
        flashOn: Int = 0,
        flashOff: Int = 0,
    ): Boolean {
        val device = findConnectedDualShock4() ?: run {
            closeConnection()
            return false
        }
        val manager = usbManager ?: return false
        if (!manager.hasPermission(device)) return false

        if (!ensureOpen(device)) return false
        val connection = activeConnection ?: return false
        val endpoint = activeOutEndpoint ?: return false

        // Sony DualShock 4 USB Output Report 0x05 (32 bytes)
        val report = ByteArray(32)
        report[0] = 0x05
        report[1] = 0xFF.toByte() // Habilita motores, lightbar e flash
        report[2] = 0x04
        report[3] = 0x00
        report[4] = rightMotor.coerceIn(0, 255).toByte() // Motor fraco / alta frequência
        report[5] = leftMotor.coerceIn(0, 255).toByte()  // Motor forte / baixa frequência
        report[6] = red.coerceIn(0, 255).toByte()
        report[7] = green.coerceIn(0, 255).toByte()
        report[8] = blue.coerceIn(0, 255).toByte()
        report[9] = flashOn.coerceIn(0, 255).toByte()
        report[10] = flashOff.coerceIn(0, 255).toByte()

        val transferred = connection.bulkTransfer(endpoint, report, report.size, 200)
        return transferred >= 0
    }

    @Synchronized
    fun closeConnection() {
        runCatching {
            activeInterface?.let { activeConnection?.releaseInterface(it) }
            activeConnection?.close()
        }
        activeConnection = null
        activeInterface = null
        activeOutEndpoint = null
        connectedDeviceName = null
    }

    private fun ensureOpen(device: UsbDevice): Boolean {
        if (activeConnection != null && activeOutEndpoint != null && connectedDeviceName == device.deviceName) {
            return true
        }
        closeConnection()

        val manager = usbManager ?: return false
        for (i in 0 until device.interfaceCount) {
            val usbInterface = device.getInterface(i)
            if (usbInterface.interfaceClass != UsbConstants.USB_CLASS_HID) continue

            var outEndpoint: UsbEndpoint? = null
            for (e in 0 until usbInterface.endpointCount) {
                val ep = usbInterface.getEndpoint(e)
                if (ep.type == UsbConstants.USB_ENDPOINT_XFER_INT && ep.direction == UsbConstants.USB_DIR_OUT) {
                    outEndpoint = ep
                    break
                }
            }
            if (outEndpoint == null) continue

            val connection = manager.openDevice(device) ?: return false
            if (!connection.claimInterface(usbInterface, true)) {
                connection.close()
                continue
            }

            activeConnection = connection
            activeInterface = usbInterface
            activeOutEndpoint = outEndpoint
            connectedDeviceName = device.deviceName
            return true
        }
        return false
    }

    companion object {
        const val ACTION_USB_PERMISSION =
            "br.com.lleonardo553.controlergameandroid.USB_DS4_PERMISSION"
    }
}
