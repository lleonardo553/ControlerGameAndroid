package br.com.lleonardo553.controlergameandroid.engine

import android.view.InputDevice
import android.view.KeyEvent
import android.view.MotionEvent
import br.com.lleonardo553.controlergameandroid.data.model.ButtonMapping
import br.com.lleonardo553.controlergameandroid.data.model.ControllerProfile
import br.com.lleonardo553.controlergameandroid.data.model.GamepadButton
import br.com.lleonardo553.controlergameandroid.data.model.MappingActionType
import br.com.lleonardo553.controlergameandroid.data.model.ResponseCurve
import br.com.lleonardo553.controlergameandroid.data.model.StickState
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.hypot
import kotlin.math.pow

object InputProcessor {

    fun processStick(
        rawX: Float,
        rawY: Float,
        deadzone: Float,
        sensitivity: Float,
        curve: ResponseCurve,
        invertX: Boolean,
        invertY: Boolean,
    ): StickState {
        val clampedRawX = rawX.coerceIn(-1f, 1f)
        val clampedRawY = rawY.coerceIn(-1f, 1f)
        val safeDeadzone = deadzone.coerceIn(0f, 0.90f)
        val magRaw = hypot(clampedRawX, clampedRawY).coerceAtMost(1f)

        val angleRad = atan2(clampedRawY.toDouble(), clampedRawX.toDouble())
        val angleDeg = ((Math.toDegrees(angleRad) + 360.0) % 360.0).toFloat()

        if (magRaw <= safeDeadzone || magRaw < 0.0001f) {
            return StickState(
                rawX = clampedRawX,
                rawY = clampedRawY,
                processedX = 0f,
                processedY = 0f,
                magnitudeRaw = magRaw,
                magnitudeProcessed = 0f,
                angleDegrees = angleDeg,
                inDeadzone = true,
            )
        }

        // Re-escala suave do intervalo [deadzone .. 1.0] para [0.0 .. 1.0] estilo DS4Windows
        val normalizedMag = ((magRaw - safeDeadzone) / (1f - safeDeadzone)).coerceIn(0f, 1f)
        val curvedMag = applyResponseCurve(normalizedMag, curve)
        val scaledMag = (curvedMag * sensitivity).coerceIn(0f, 1f)

        val unitX = clampedRawX / magRaw
        val unitY = clampedRawY / magRaw

        var outX = (unitX * scaledMag).coerceIn(-1f, 1f)
        var outY = (unitY * scaledMag).coerceIn(-1f, 1f)

        if (invertX) outX = -outX
        if (invertY) outY = -outY

        return StickState(
            rawX = clampedRawX,
            rawY = clampedRawY,
            processedX = outX,
            processedY = outY,
            magnitudeRaw = magRaw,
            magnitudeProcessed = hypot(outX, outY).coerceIn(0f, 1f),
            angleDegrees = angleDeg,
            inDeadzone = false,
        )
    }

    fun applyResponseCurve(normalizedValue: Float, curve: ResponseCurve): Float {
        val t = normalizedValue.coerceIn(0f, 1f)
        return when (curve) {
            ResponseCurve.LINEAR -> t
            ResponseCurve.PRECISA -> t.pow(1.65f)
            ResponseCurve.AGRESSIVA -> t.pow(0.72f)
        }
    }

    fun isTriggerPressed(rawValue: Float, profile: ControllerProfile): Boolean {
        val threshold = if (profile.hairTriggerEnabled) {
            profile.triggerThreshold.coerceIn(0.05f, 0.80f)
        } else {
            0.50f
        }
        return rawValue.coerceIn(0f, 1f) >= threshold
    }

    fun recommendDeadzone(maxObservedRestOffset: Float): Float {
        val padded = (maxObservedRestOffset + 0.03f).coerceIn(0.05f, 0.35f)
        return kotlin.math.ceil(padded * 100f) / 100f
    }

    fun keyCodeToGamepadButton(keyCode: Int): GamepadButton? {
        return when (keyCode) {
            KeyEvent.KEYCODE_BUTTON_A -> GamepadButton.SOUTH
            KeyEvent.KEYCODE_BUTTON_B -> GamepadButton.EAST
            KeyEvent.KEYCODE_BUTTON_X -> GamepadButton.WEST
            KeyEvent.KEYCODE_BUTTON_Y -> GamepadButton.NORTH
            KeyEvent.KEYCODE_BUTTON_L1 -> GamepadButton.L1
            KeyEvent.KEYCODE_BUTTON_R1 -> GamepadButton.R1
            KeyEvent.KEYCODE_BUTTON_L2 -> GamepadButton.L2
            KeyEvent.KEYCODE_BUTTON_R2 -> GamepadButton.R2
            KeyEvent.KEYCODE_BUTTON_THUMBL -> GamepadButton.L3
            KeyEvent.KEYCODE_BUTTON_THUMBR -> GamepadButton.R3
            KeyEvent.KEYCODE_BUTTON_SELECT -> GamepadButton.SHARE
            KeyEvent.KEYCODE_BUTTON_START -> GamepadButton.OPTIONS
            KeyEvent.KEYCODE_BUTTON_MODE -> GamepadButton.PS
            KeyEvent.KEYCODE_BUTTON_1, KeyEvent.KEYCODE_BUTTON_12 -> GamepadButton.TOUCHPAD
            KeyEvent.KEYCODE_DPAD_UP -> GamepadButton.DPAD_UP
            KeyEvent.KEYCODE_DPAD_DOWN -> GamepadButton.DPAD_DOWN
            KeyEvent.KEYCODE_DPAD_LEFT -> GamepadButton.DPAD_LEFT
            KeyEvent.KEYCODE_DPAD_RIGHT -> GamepadButton.DPAD_RIGHT
            else -> null
        }
    }

    fun resolveMapping(
        button: GamepadButton,
        profile: ControllerProfile,
    ): ButtonMapping {
        val explicit = profile.mappings[button]
        if (explicit != null && explicit.actionType != MappingActionType.DEFAULT) {
            return explicit
        }

        if (profile.swapCrossCircleForPs4) {
            when (button) {
                GamepadButton.SOUTH -> return ButtonMapping(
                    sourceButton = button,
                    actionType = MappingActionType.SWAP_BUTTON,
                    targetButton = GamepadButton.EAST,
                )
                GamepadButton.EAST -> return ButtonMapping(
                    sourceButton = button,
                    actionType = MappingActionType.SWAP_BUTTON,
                    targetButton = GamepadButton.SOUTH,
                )
                else -> Unit
            }
        }

        return ButtonMapping(sourceButton = button, actionType = MappingActionType.DEFAULT)
    }

    fun isGamepadOrControllerKeyEvent(event: KeyEvent): Boolean {
        val sources = event.source
        val isFromControllerSource =
            (sources and InputDevice.SOURCE_GAMEPAD) == InputDevice.SOURCE_GAMEPAD ||
                (sources and InputDevice.SOURCE_JOYSTICK) == InputDevice.SOURCE_JOYSTICK ||
                (sources and InputDevice.SOURCE_DPAD) == InputDevice.SOURCE_DPAD
        if (isFromControllerSource) return true
        return KeyEvent.isGamepadButton(event.keyCode)
    }

    data class ExtractedMotionAxes(
        val leftX: Float,
        val leftY: Float,
        val rightX: Float,
        val rightY: Float,
        val leftTrigger: Float,
        val rightTrigger: Float,
        val hatX: Float,
        val hatY: Float,
    )

    fun extractAxes(event: MotionEvent): ExtractedMotionAxes {
        val device = event.device
        val leftX = getCenteredAxis(event, device, MotionEvent.AXIS_X)
        val leftY = getCenteredAxis(event, device, MotionEvent.AXIS_Y)

        val hasZ = device?.getMotionRange(MotionEvent.AXIS_Z, event.source) != null
        val hasRz = device?.getMotionRange(MotionEvent.AXIS_RZ, event.source) != null

        val rightX: Float
        val rightY: Float
        if (hasZ && hasRz) {
            rightX = getCenteredAxis(event, device, MotionEvent.AXIS_Z)
            rightY = getCenteredAxis(event, device, MotionEvent.AXIS_RZ)
        } else {
            rightX = getCenteredAxis(event, device, MotionEvent.AXIS_RX)
            rightY = getCenteredAxis(event, device, MotionEvent.AXIS_RY)
        }

        val lTrigger = maxOf(
            event.getAxisValue(MotionEvent.AXIS_LTRIGGER),
            event.getAxisValue(MotionEvent.AXIS_BRAKE),
        ).coerceIn(0f, 1f)

        val rTrigger = maxOf(
            event.getAxisValue(MotionEvent.AXIS_RTRIGGER),
            event.getAxisValue(MotionEvent.AXIS_GAS),
        ).coerceIn(0f, 1f)

        val hatX = event.getAxisValue(MotionEvent.AXIS_HAT_X)
        val hatY = event.getAxisValue(MotionEvent.AXIS_HAT_Y)

        return ExtractedMotionAxes(
            leftX = leftX,
            leftY = leftY,
            rightX = rightX,
            rightY = rightY,
            leftTrigger = lTrigger,
            rightTrigger = rTrigger,
            hatX = hatX,
            hatY = hatY,
        )
    }

    private fun getCenteredAxis(
        event: MotionEvent,
        device: InputDevice?,
        axis: Int,
    ): Float {
        val value = event.getAxisValue(axis)
        val range = device?.getMotionRange(axis, event.source)
        val flat = range?.flat ?: 0.02f
        return if (abs(value) > flat) value else 0f
    }
}
