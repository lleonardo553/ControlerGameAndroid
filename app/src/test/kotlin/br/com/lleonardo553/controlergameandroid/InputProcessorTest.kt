package br.com.lleonardo553.controlergameandroid

import br.com.lleonardo553.controlergameandroid.data.model.ButtonMapping
import br.com.lleonardo553.controlergameandroid.data.model.ControllerProfile
import br.com.lleonardo553.controlergameandroid.data.model.GamepadButton
import br.com.lleonardo553.controlergameandroid.data.model.MappingActionType
import br.com.lleonardo553.controlergameandroid.data.model.ResponseCurve
import br.com.lleonardo553.controlergameandroid.engine.InputProcessor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class InputProcessorTest {

    @Test
    fun `stick dentro da zona morta retorna zero`() {
        val state = InputProcessor.processStick(
            rawX = 0.05f,
            rawY = -0.04f,
            deadzone = 0.10f,
            sensitivity = 1.0f,
            curve = ResponseCurve.LINEAR,
            invertX = false,
            invertY = false,
        )

        assertTrue(state.inDeadzone)
        assertEquals(0f, state.processedX, 0.0001f)
        assertEquals(0f, state.processedY, 0.0001f)
        assertEquals(0f, state.magnitudeProcessed, 0.0001f)
    }

    @Test
    fun `stick fora da zona morta reescala suavemente e aplica inversao`() {
        val state = InputProcessor.processStick(
            rawX = 0.55f,
            rawY = 0f,
            deadzone = 0.10f,
            sensitivity = 1.0f,
            curve = ResponseCurve.LINEAR,
            invertX = true,
            invertY = false,
        )

        assertFalse(state.inDeadzone)
        // (0.55 - 0.10) / (1.0 - 0.10) = 0.50, com inversao = -0.50
        assertEquals(-0.50f, state.processedX, 0.001f)
        assertEquals(0f, state.processedY, 0.001f)
    }

    @Test
    fun `curva precisa reduz sensibilidade inicial e curva agressiva acelera`() {
        val linear = InputProcessor.applyResponseCurve(0.5f, ResponseCurve.LINEAR)
        val precisa = InputProcessor.applyResponseCurve(0.5f, ResponseCurve.PRECISA)
        val agressiva = InputProcessor.applyResponseCurve(0.5f, ResponseCurve.AGRESSIVA)

        assertTrue(precisa < linear)
        assertTrue(agressiva > linear)
    }

    @Test
    fun `gatilho rapido dispara no limiar configurado`() {
        val profileNormal = ControllerProfile(
            id = "normal",
            name = "Normal",
            description = "",
            hairTriggerEnabled = false,
            triggerThreshold = 0.15f,
        )
        val profileHair = profileNormal.copy(hairTriggerEnabled = true)

        assertFalse(InputProcessor.isTriggerPressed(0.20f, profileNormal))
        assertTrue(InputProcessor.isTriggerPressed(0.20f, profileHair))
    }

    @Test
    fun `recomendacao de zona morta adiciona margem de seguranca`() {
        val recommended = InputProcessor.recommendDeadzone(0.09f)
        assertEquals(0.12f, recommended, 0.001f)
    }

    @Test
    fun `resolucao de mapeamento prioriza configuracao explicita e troca PS4`() {
        val profileWithSwap = ControllerProfile(
            id = "swap",
            name = "Swap",
            description = "",
            swapCrossCircleForPs4 = true,
            mappings = mapOf(
                GamepadButton.NORTH to ButtonMapping(
                    sourceButton = GamepadButton.NORTH,
                    actionType = MappingActionType.SYSTEM_HOME,
                ),
            ),
        )

        val southResolved = InputProcessor.resolveMapping(GamepadButton.SOUTH, profileWithSwap)
        val northResolved = InputProcessor.resolveMapping(GamepadButton.NORTH, profileWithSwap)

        assertEquals(MappingActionType.SWAP_BUTTON, southResolved.actionType)
        assertEquals(GamepadButton.EAST, southResolved.targetButton)
        assertEquals(MappingActionType.SYSTEM_HOME, northResolved.actionType)
    }
}
