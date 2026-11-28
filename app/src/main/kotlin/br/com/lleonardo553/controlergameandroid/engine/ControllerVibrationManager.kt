package br.com.lleonardo553.controlergameandroid.engine

import android.content.Context
import android.os.Build
import android.os.CombinedVibration
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.InputDevice
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

enum class VibrationTestPattern(val labelPtBr: String) {
    LEFT_STRONG("Motor Esquerdo (Forte)"),
    RIGHT_WEAK("Motor Direito (Leve)"),
    BOTH_CONTINUOUS("Ambos os Motores"),
    DOUBLE_PULSE("Pulso Duplo"),
    HEARTBEAT("Batimento / Ritmo"),
}

data class VibrationExecutionResult(
    val executedOnController: Boolean,
    val executedOnPhoneFallback: Boolean,
    val messagePtBr: String,
)

class ControllerVibrationManager(
    context: Context,
    private val detector: ControllerDetector,
    val ds4UsbDriver: DualShock4UsbDriver,
) {
    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var activeJob: Job? = null

    fun triggerTest(
        deviceId: Int?,
        pattern: VibrationTestPattern,
        intensity: Float,
        durationMs: Long,
        ledRed: Int,
        ledGreen: Int,
        ledBlue: Int,
        allowPhoneFallback: Boolean,
    ): VibrationExecutionResult {
        stopAll(ledRed, ledGreen, ledBlue)

        val safeIntensity = intensity.coerceIn(0.05f, 1f)
        val safeDuration = durationMs.coerceIn(100L, 3000L)
        val ds4Device = ds4UsbDriver.findConnectedDualShock4()

        if (ds4Device != null && ds4UsbDriver.hasPermission(ds4Device)) {
            runDs4UsbPattern(pattern, safeIntensity, safeDuration, ledRed, ledGreen, ledBlue)
            return VibrationExecutionResult(
                executedOnController = true,
                executedOnPhoneFallback = false,
                messagePtBr = "Testando ${pattern.labelPtBr} via USB Direto DualShock 4 (${(safeIntensity * 100).roundToInt()}%).",
            )
        }

        val inputDevice = detector.getPrimaryInputDevice(deviceId)
        if (inputDevice != null && hasControllerVibrator(inputDevice)) {
            runAndroidControllerPattern(inputDevice, pattern, safeIntensity, safeDuration)
            return VibrationExecutionResult(
                executedOnController = true,
                executedOnPhoneFallback = false,
                messagePtBr = "Testando ${pattern.labelPtBr} no controle conectado (${(safeIntensity * 100).roundToInt()}%).",
            )
        }

        if (allowPhoneFallback) {
            runPhoneFallbackPattern(pattern, safeIntensity, safeDuration)
            return VibrationExecutionResult(
                executedOnController = false,
                executedOnPhoneFallback = true,
                messagePtBr = "Controle sem motor detectado — simulando padrão no motor do celular.",
            )
        }

        return VibrationExecutionResult(
            executedOnController = false,
            executedOnPhoneFallback = false,
            messagePtBr = "O controle conectado não reportou suporte a vibração. Ative a simulação no celular se quiser testar o padrão.",
        )
    }

    fun applyDs4LightbarColor(red: Int, green: Int, blue: Int): Boolean {
        val device = ds4UsbDriver.findConnectedDualShock4() ?: return false
        if (!ds4UsbDriver.hasPermission(device)) return false
        return ds4UsbDriver.sendOutputReport(
            leftMotor = 0,
            rightMotor = 0,
            red = red,
            green = green,
            blue = blue,
        )
    }

    fun stopAll(ledRed: Int = 0, ledGreen: Int = 102, ledBlue: Int = 255) {
        activeJob?.cancel()
        activeJob = null

        val ds4Device = ds4UsbDriver.findConnectedDualShock4()
        if (ds4Device != null && ds4UsbDriver.hasPermission(ds4Device)) {
            ds4UsbDriver.sendOutputReport(0, 0, ledRed, ledGreen, ledBlue)
        }

        detector.getPrimaryInputDevice()?.let { device ->
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                device.vibratorManager.cancel()
            } else {
                @Suppress("DEPRECATION")
                device.vibrator.cancel()
            }
        }

        getPhoneVibrator()?.cancel()
    }

    private fun hasControllerVibrator(device: InputDevice): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vm = device.vibratorManager
            vm.vibratorIds.any { vm.getVibrator(it).hasVibrator() }
        } else {
            @Suppress("DEPRECATION")
            device.vibrator.hasVibrator()
        }
    }

    private fun runDs4UsbPattern(
        pattern: VibrationTestPattern,
        intensity: Float,
        durationMs: Long,
        r: Int,
        g: Int,
        b: Int,
    ) {
        val power = (intensity * 255f).roundToInt().coerceIn(1, 255)
        activeJob = scope.launch {
            when (pattern) {
                VibrationTestPattern.LEFT_STRONG -> {
                    ds4UsbDriver.sendOutputReport(power, 0, r, g, b)
                    delay(durationMs)
                }
                VibrationTestPattern.RIGHT_WEAK -> {
                    ds4UsbDriver.sendOutputReport(0, power, r, g, b)
                    delay(durationMs)
                }
                VibrationTestPattern.BOTH_CONTINUOUS -> {
                    ds4UsbDriver.sendOutputReport(power, power, r, g, b)
                    delay(durationMs)
                }
                VibrationTestPattern.DOUBLE_PULSE -> {
                    repeat(2) {
                        ds4UsbDriver.sendOutputReport(power, (power * 0.7f).roundToInt(), r, g, b)
                        delay(180L)
                        ds4UsbDriver.sendOutputReport(0, 0, r, g, b)
                        delay(140L)
                    }
                }
                VibrationTestPattern.HEARTBEAT -> {
                    repeat(3) {
                        ds4UsbDriver.sendOutputReport(power, 0, r, g, b)
                        delay(120L)
                        ds4UsbDriver.sendOutputReport(0, power, r, g, b)
                        delay(120L)
                        ds4UsbDriver.sendOutputReport(0, 0, r, g, b)
                        delay(320L)
                    }
                }
            }
            ds4UsbDriver.sendOutputReport(0, 0, r, g, b)
        }
    }

    private fun runAndroidControllerPattern(
        device: InputDevice,
        pattern: VibrationTestPattern,
        intensity: Float,
        durationMs: Long,
    ) {
        val amplitude = (intensity * 255f).roundToInt().coerceIn(1, 255)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vm = device.vibratorManager
            val ids = vm.vibratorIds.filter { vm.getVibrator(it).hasVibrator() }
            if (ids.isEmpty()) return

            val effect = buildVibrationEffect(pattern, amplitude, durationMs)
            if (ids.size >= 2) {
                val leftId = ids[0]
                val rightId = ids[1]
                val combo = when (pattern) {
                    VibrationTestPattern.LEFT_STRONG ->
                        CombinedVibration.startParallel().addVibrator(leftId, effect).combine()
                    VibrationTestPattern.RIGHT_WEAK ->
                        CombinedVibration.startParallel().addVibrator(rightId, effect).combine()
                    else -> CombinedVibration.createParallel(effect)
                }
                vm.vibrate(combo)
            } else {
                vm.vibrate(CombinedVibration.createParallel(effect))
            }
        } else {
            @Suppress("DEPRECATION")
            val vibrator = device.vibrator
            if (vibrator.hasVibrator()) {
                vibrator.vibrate(buildVibrationEffect(pattern, amplitude, durationMs))
            }
        }
    }

    private fun runPhoneFallbackPattern(
        pattern: VibrationTestPattern,
        intensity: Float,
        durationMs: Long,
    ) {
        val amplitude = (intensity * 255f).roundToInt().coerceIn(1, 255)
        val vibrator = getPhoneVibrator() ?: return
        if (!vibrator.hasVibrator()) return
        vibrator.vibrate(buildVibrationEffect(pattern, amplitude, durationMs))
    }

    private fun buildVibrationEffect(
        pattern: VibrationTestPattern,
        amplitude: Int,
        durationMs: Long,
    ): VibrationEffect {
        return when (pattern) {
            VibrationTestPattern.LEFT_STRONG,
            VibrationTestPattern.RIGHT_WEAK,
            VibrationTestPattern.BOTH_CONTINUOUS ->
                VibrationEffect.createOneShot(durationMs, amplitude)
            VibrationTestPattern.DOUBLE_PULSE ->
                VibrationEffect.createWaveform(
                    longArrayOf(0L, 180L, 140L, 180L),
                    intArrayOf(0, amplitude, 0, amplitude),
                    -1,
                )
            VibrationTestPattern.HEARTBEAT ->
                VibrationEffect.createWaveform(
                    longArrayOf(0L, 120L, 100L, 140L, 280L, 120L, 100L, 140L),
                    intArrayOf(0, amplitude, 0, (amplitude * 0.7f).roundToInt().coerceAtLeast(1), 0, amplitude, 0, (amplitude * 0.7f).roundToInt().coerceAtLeast(1)),
                    -1,
                )
        }
    }

    private fun getPhoneVibrator(): Vibrator? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vm = appContext.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            vm?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            appContext.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }
}
