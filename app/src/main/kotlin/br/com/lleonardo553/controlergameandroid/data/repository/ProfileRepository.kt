package br.com.lleonardo553.controlergameandroid.data.repository

import android.content.Context
import br.com.lleonardo553.controlergameandroid.data.model.ButtonMapping
import br.com.lleonardo553.controlergameandroid.data.model.ControllerProfile
import br.com.lleonardo553.controlergameandroid.data.model.GamepadButton
import br.com.lleonardo553.controlergameandroid.data.model.MappingActionType
import br.com.lleonardo553.controlergameandroid.data.model.ResponseCurve
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File

@Serializable
data class ProfileStorePayload(
    val activeProfileId: String,
    val profiles: List<ControllerProfile>,
)

object DefaultProfiles {
    val jsonFormat = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    fun builtInPresets(): List<ControllerProfile> = listOf(
        ControllerProfile(
            id = "preset_ps4_default",
            name = "Padrão PS4 (DualShock 4)",
            description = "Configuração equilibrada estilo DS4Windows com LED azul PlayStation, zona morta 8% e vibração total.",
            isPreset = true,
            leftDeadzone = 0.08f,
            rightDeadzone = 0.08f,
            triggerThreshold = 0.15f,
            hairTriggerEnabled = false,
            sensitivity = 1.0f,
            responseCurve = ResponseCurve.LINEAR,
            vibrationIntensity = 1.0f,
            lightbarRed = 0,
            lightbarGreen = 102,
            lightbarBlue = 255,
        ),
        ControllerProfile(
            id = "preset_xbox_xinput",
            name = "Modo Xbox / Jogos Android",
            description = "Adapta controles PS4/Genéricos para layout XInput ABXY padrão de jogos Android e Cloud Gaming.",
            isPreset = true,
            leftDeadzone = 0.09f,
            rightDeadzone = 0.09f,
            triggerThreshold = 0.12f,
            hairTriggerEnabled = false,
            sensitivity = 1.0f,
            responseCurve = ResponseCurve.LINEAR,
            swapCrossCircleForPs4 = true,
            vibrationIntensity = 1.0f,
            lightbarRed = 16,
            lightbarGreen = 185,
            lightbarBlue = 70,
            mappings = mapOf(
                GamepadButton.SHARE to ButtonMapping(
                    sourceButton = GamepadButton.SHARE,
                    actionType = MappingActionType.SYSTEM_BACK,
                ),
            ),
        ),
        ControllerProfile(
            id = "preset_fps_precision",
            name = "Mira Precisa (FPS / Ação)",
            description = "Curva suave no analógico direito, zona morta reduzida (5%) e gatilho rápido L2/R2 em 15%.",
            isPreset = true,
            leftDeadzone = 0.06f,
            rightDeadzone = 0.05f,
            triggerThreshold = 0.15f,
            hairTriggerEnabled = true,
            sensitivity = 1.15f,
            responseCurve = ResponseCurve.PRECISA,
            vibrationIntensity = 0.85f,
            lightbarRed = 239,
            lightbarGreen = 68,
            lightbarBlue = 68,
        ),
        ControllerProfile(
            id = "preset_media_tv",
            name = "Mídia & Android TV",
            description = "Use seu controle no sofá: Voltar, Início, Play/Pause, Volume e troca de faixas pelos botões.",
            isPreset = true,
            leftDeadzone = 0.12f,
            rightDeadzone = 0.12f,
            triggerThreshold = 0.20f,
            sensitivity = 0.9f,
            responseCurve = ResponseCurve.LINEAR,
            vibrationIntensity = 0.4f,
            lightbarRed = 168,
            lightbarGreen = 85,
            lightbarBlue = 247,
            mappings = mapOf(
                GamepadButton.SOUTH to ButtonMapping(GamepadButton.SOUTH, MappingActionType.MEDIA_PLAY_PAUSE),
                GamepadButton.EAST to ButtonMapping(GamepadButton.EAST, MappingActionType.SYSTEM_BACK),
                GamepadButton.PS to ButtonMapping(GamepadButton.PS, MappingActionType.SYSTEM_HOME),
                GamepadButton.OPTIONS to ButtonMapping(GamepadButton.OPTIONS, MappingActionType.SYSTEM_RECENTS),
                GamepadButton.L1 to ButtonMapping(GamepadButton.L1, MappingActionType.MEDIA_PREVIOUS),
                GamepadButton.R1 to ButtonMapping(GamepadButton.R1, MappingActionType.MEDIA_NEXT),
                GamepadButton.L2 to ButtonMapping(GamepadButton.L2, MappingActionType.VOLUME_DOWN),
                GamepadButton.R2 to ButtonMapping(GamepadButton.R2, MappingActionType.VOLUME_UP),
            ),
        ),
        ControllerProfile(
            id = "preset_touch_overlay",
            name = "Toque na Tela (Jogos Mobile)",
            description = "Mapeamento inicial de botões para toques na tela (ajuste as posições no Editor Flutuante).",
            isPreset = true,
            leftDeadzone = 0.08f,
            rightDeadzone = 0.08f,
            triggerThreshold = 0.15f,
            hairTriggerEnabled = true,
            sensitivity = 1.1f,
            responseCurve = ResponseCurve.AGRESSIVA,
            vibrationIntensity = 0.9f,
            lightbarRed = 56,
            lightbarGreen = 189,
            lightbarBlue = 248,
            mappings = mapOf(
                GamepadButton.SOUTH to ButtonMapping(GamepadButton.SOUTH, MappingActionType.TOUCH_POINT, touchXPercent = 0.85f, touchYPercent = 0.78f),
                GamepadButton.EAST to ButtonMapping(GamepadButton.EAST, MappingActionType.TOUCH_POINT, touchXPercent = 0.91f, touchYPercent = 0.62f),
                GamepadButton.WEST to ButtonMapping(GamepadButton.WEST, MappingActionType.TOUCH_POINT, touchXPercent = 0.76f, touchYPercent = 0.65f),
                GamepadButton.NORTH to ButtonMapping(GamepadButton.NORTH, MappingActionType.TOUCH_POINT, touchXPercent = 0.83f, touchYPercent = 0.48f),
                GamepadButton.R1 to ButtonMapping(GamepadButton.R1, MappingActionType.TOUCH_POINT, touchXPercent = 0.88f, touchYPercent = 0.34f),
                GamepadButton.L1 to ButtonMapping(GamepadButton.L1, MappingActionType.TOUCH_POINT, touchXPercent = 0.14f, touchYPercent = 0.34f),
            ),
        ),
    )

    fun encodeProfile(profile: ControllerProfile): String = jsonFormat.encodeToString(profile)

    fun decodeProfile(rawJson: String): ControllerProfile? =
        runCatching { jsonFormat.decodeFromString<ControllerProfile>(rawJson) }.getOrNull()

    fun encodeStore(payload: ProfileStorePayload): String = jsonFormat.encodeToString(payload)

    fun decodeStore(rawJson: String): ProfileStorePayload? =
        runCatching { jsonFormat.decodeFromString<ProfileStorePayload>(rawJson) }.getOrNull()
}

class ProfileRepository(context: Context) {

    private val storageFile = File(context.filesDir, "controler_profiles_v1.json")

    fun loadStore(): ProfileStorePayload {
        if (!storageFile.exists()) {
            val initial = createInitialStore()
            saveStore(initial)
            return initial
        }
        val raw = runCatching { storageFile.readText() }.getOrNull()
        val parsed = raw?.let { DefaultProfiles.decodeStore(it) }
        if (parsed == null || parsed.profiles.isEmpty()) {
            val fallback = createInitialStore()
            saveStore(fallback)
            return fallback
        }
        return parsed
    }

    fun saveStore(payload: ProfileStorePayload) {
        runCatching {
            storageFile.writeText(DefaultProfiles.encodeStore(payload))
        }
    }

    fun resetToDefaults(): ProfileStorePayload {
        val initial = createInitialStore()
        saveStore(initial)
        return initial
    }

    private fun createInitialStore(): ProfileStorePayload {
        val presets = DefaultProfiles.builtInPresets()
        return ProfileStorePayload(
            activeProfileId = presets.first().id,
            profiles = presets,
        )
    }
}
