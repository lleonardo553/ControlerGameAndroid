package br.com.lleonardo553.controlergameandroid.engine

import android.content.Context
import android.hardware.BatteryState
import android.hardware.input.InputManager
import android.hardware.usb.UsbManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.view.InputDevice
import android.view.MotionEvent
import br.com.lleonardo553.controlergameandroid.data.model.BatteryStatus
import br.com.lleonardo553.controlergameandroid.data.model.ConnectedControllerInfo
import br.com.lleonardo553.controlergameandroid.data.model.VibrationCapability
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.roundToInt

class ControllerDetector(
    context: Context,
) {
    private val appContext = context.applicationContext
    private val inputManager = appContext.getSystemService(Context.INPUT_SERVICE) as InputManager
    private val usbManager = appContext.getSystemService(Context.USB_SERVICE) as? UsbManager

    private val _controllers = MutableStateFlow<List<ConnectedControllerInfo>>(emptyList())
    val controllers: StateFlow<List<ConnectedControllerInfo>> = _controllers.asStateFlow()

    private val deviceListener = object : InputManager.InputDeviceListener {
        override fun onInputDeviceAdded(deviceId: Int) = refreshControllers()
        override fun onInputDeviceRemoved(deviceId: Int) = refreshControllers()
        override fun onInputDeviceChanged(deviceId: Int) = refreshControllers()
    }

    private var registered = false

    fun startListening() {
        if (!registered) {
            inputManager.registerInputDeviceListener(deviceListener, Handler(Looper.getMainLooper()))
            registered = true
        }
        refreshControllers()
    }

    fun stopListening() {
        if (registered) {
            inputManager.unregisterInputDeviceListener(deviceListener)
            registered = false
        }
    }

    fun refreshControllers() {
        val usbIds = usbManager?.deviceList?.values
            ?.map { it.vendorId to it.productId }
            ?.toSet()
            ?: emptySet()

        val detected = InputDevice.getDeviceIds()
            .toList()
            .mapNotNull { id -> InputDevice.getDevice(id) }
            .filter { isPhysicalGamepad(it) }
            .map { device -> buildControllerInfo(device, usbIds) }

        _controllers.value = detected
    }

    fun getPrimaryInputDevice(preferredDeviceId: Int? = null): InputDevice? {
        if (preferredDeviceId != null) {
            InputDevice.getDevice(preferredDeviceId)?.let { device ->
                if (isPhysicalGamepad(device)) return device
            }
        }
        val firstId = _controllers.value.firstOrNull()?.deviceId ?: return null
        return InputDevice.getDevice(firstId)
    }

    private fun isPhysicalGamepad(device: InputDevice): Boolean {
        if (device.isVirtual) return false
        val sources = device.sources
        val hasGamepad = (sources and InputDevice.SOURCE_GAMEPAD) == InputDevice.SOURCE_GAMEPAD
        val hasJoystick = (sources and InputDevice.SOURCE_JOYSTICK) == InputDevice.SOURCE_JOYSTICK
        return hasGamepad || hasJoystick
    }

    private fun buildControllerInfo(
        device: InputDevice,
        usbIds: Set<Pair<Int, Int>>,
    ): ConnectedControllerInfo {
        val vid = device.vendorId
        val pid = device.productId
        val family = ControllerCatalog.identifyFamily(vid, pid, device.name)
        val isUsbAttached = (vid to pid) in usbIds
        val connectionType = ControllerCatalog.inferConnectionType(
            isUsbDeviceAttached = isUsbAttached,
            descriptor = device.descriptor,
            deviceName = device.name,
        )
        val supportsDs4Usb = isUsbAttached && ControllerCatalog.isDualShock4Usb(vid, pid)
        val vibration = inspectVibration(device, supportsDs4Usb)
        val battery = inspectBattery(device)
        val axes = device.motionRanges
            .map { MotionEvent.axisToString(it.axis) }
            .distinct()
            .sorted()

        val isExternal = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            device.isExternal
        } else {
            true
        }

        return ConnectedControllerInfo(
            deviceId = device.id,
            name = device.name.ifBlank { family.displayName },
            vendorId = vid,
            productId = pid,
            descriptor = device.descriptor,
            family = family,
            connectionType = connectionType,
            vibration = vibration,
            battery = battery,
            supportedAxes = axes,
            isExternal = isExternal,
        )
    }

    private fun inspectVibration(
        device: InputDevice,
        supportsDs4Usb: Boolean,
    ): VibrationCapability {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vm = device.vibratorManager
            val ids = vm.vibratorIds
            val activeCount = ids.count { id -> vm.getVibrator(id).hasVibrator() }
            if (activeCount > 0 || supportsDs4Usb) {
                val motors = maxOf(activeCount, if (supportsDs4Usb) 2 else 0)
                val dual = motors >= 2
                val msg = buildString {
                    append("Vibração suportada pelo controle")
                    if (dual) append(" (2 motores independentes: Esquerdo e Direito)")
                    else append(" (1 motor padrão)")
                    if (supportsDs4Usb) append(" + Controle USB Direto DS4")
                }
                return VibrationCapability(
                    supported = true,
                    motorCount = motors,
                    supportsDualMotors = dual,
                    supportsDs4UsbHid = supportsDs4Usb,
                    summaryPtBr = msg,
                )
            }
        } else {
            @Suppress("DEPRECATION")
            val hasLegacyVibrator = device.vibrator.hasVibrator()
            if (hasLegacyVibrator || supportsDs4Usb) {
                val motors = if (supportsDs4Usb) 2 else 1
                return VibrationCapability(
                    supported = true,
                    motorCount = motors,
                    supportsDualMotors = supportsDs4Usb,
                    supportsDs4UsbHid = supportsDs4Usb,
                    summaryPtBr = if (supportsDs4Usb) {
                        "Vibração suportada via USB Direto DualShock 4 (2 motores)"
                    } else {
                        "Vibração suportada pelo controle (API padrão Android)"
                    },
                )
            }
        }

        return VibrationCapability(
            supported = false,
            motorCount = 0,
            supportsDualMotors = false,
            supportsDs4UsbHid = false,
            summaryPtBr = "Este controle não informou motor de vibração compatível via sistema. Dica: em controles PS4, conecte via cabo USB OTG ou use Android 12+ para habilitar rumble.",
        )
    }

    private fun inspectBattery(device: InputDevice): BatteryStatus {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
            return BatteryStatus(isPresent = false)
        }
        val state = device.batteryState
        if (!state.isPresent) return BatteryStatus(isPresent = false)
        val cap = state.capacity
        val pct = if (!cap.isNaN() && cap in 0f..1f) (cap * 100f).roundToInt() else null
        return BatteryStatus(
            isPresent = true,
            percentage = pct,
            isCharging = state.status == BatteryState.STATUS_CHARGING,
        )
    }
}
