package br.com.lleonardo553.controlergameandroid.data.model

import android.view.KeyEvent
import kotlinx.serialization.Serializable
import java.util.Locale

object AppMetadata {
    const val PROJECT_NAME = "ControlerGameAndroid"
    const val VERSION_NAME = "1.0.0"
    const val DEVELOPER = "Leonardo Marcelino e Inteligência artificial"
    const val START_DATE = "27/11/2026"
    const val OFFICIAL_REPO_URL = "https://github.com/lleonardo553/ControlerGameAndroid"
    const val CREATOR_SITE_URL = "https://lleonardo553.netlify.app/"
}

enum class ControllerFamily(
    val displayName: String,
    val shortBadge: String,
) {
    DUALSHOCK_4("Sony DualShock 4 (PS4)", "PS4"),
    DUALSENSE("Sony DualSense (PS5)", "PS5"),
    XBOX("Controle Xbox (XInput)", "XBOX"),
    NINTENDO_SWITCH("Nintendo Switch Pro / Joy-Con", "SWITCH"),
    EIGHT_BIT_DO("Controle 8BitDo", "8BITDO"),
    GENERIC("Gamepad Genérico / HID", "GAMEPAD"),
}

enum class ConnectionType(val labelPtBr: String) {
    USB("USB (Cabo / OTG)"),
    BLUETOOTH("Bluetooth (Sem fio)"),
    DESCONHECIDA("Desconhecida"),
}

data class VibrationCapability(
    val supported: Boolean,
    val motorCount: Int,
    val supportsDualMotors: Boolean,
    val supportsDs4UsbHid: Boolean,
    val summaryPtBr: String,
)

data class BatteryStatus(
    val isPresent: Boolean = false,
    val percentage: Int? = null,
    val isCharging: Boolean = false,
)

data class ConnectedControllerInfo(
    val deviceId: Int,
    val name: String,
    val vendorId: Int,
    val productId: Int,
    val descriptor: String,
    val family: ControllerFamily,
    val connectionType: ConnectionType,
    val vibration: VibrationCapability,
    val battery: BatteryStatus,
    val supportedAxes: List<String>,
    val isExternal: Boolean,
) {
    val vidPidFormatted: String
        get() = String.format(Locale.US, "VID 0x%04X · PID 0x%04X", vendorId, productId)
}

@Serializable
enum class GamepadButton(
    val labelPtBr: String,
    val psSymbol: String,
    val xboxSymbol: String,
    val defaultKeyCode: Int,
) {
    SOUTH("Sul (✕ / A)", "✕", "A", KeyEvent.KEYCODE_BUTTON_A),
    EAST("Leste (○ / B)", "○", "B", KeyEvent.KEYCODE_BUTTON_B),
    WEST("Oeste (□ / X)", "□", "X", KeyEvent.KEYCODE_BUTTON_X),
    NORTH("Norte (△ / Y)", "△", "Y", KeyEvent.KEYCODE_BUTTON_Y),
    L1("Ombro Esquerdo (L1 / LB)", "L1", "LB", KeyEvent.KEYCODE_BUTTON_L1),
    R1("Ombro Direito (R1 / RB)", "R1", "RB", KeyEvent.KEYCODE_BUTTON_R1),
    L2("Gatilho Esquerdo (L2 / LT)", "L2", "LT", KeyEvent.KEYCODE_BUTTON_L2),
    R2("Gatilho Direito (R2 / RT)", "R2", "RT", KeyEvent.KEYCODE_BUTTON_R2),
    L3("Clique Analógico Esq. (L3 / LS)", "L3", "LS", KeyEvent.KEYCODE_BUTTON_THUMBL),
    R3("Clique Analógico Dir. (R3 / RS)", "R3", "RS", KeyEvent.KEYCODE_BUTTON_THUMBR),
    SHARE("Share / Back / Select", "SHARE", "VIEW", KeyEvent.KEYCODE_BUTTON_SELECT),
    OPTIONS("Options / Start / Menu", "OPTIONS", "MENU", KeyEvent.KEYCODE_BUTTON_START),
    PS("Botão PS / Xbox / Home", "PS", "XBOX", KeyEvent.KEYCODE_BUTTON_MODE),
    TOUCHPAD("Touchpad (PS4/PS5)", "TOUCH", "CAP", KeyEvent.KEYCODE_BUTTON_1),
    DPAD_UP("Direcional Cima", "▲", "▲", KeyEvent.KEYCODE_DPAD_UP),
    DPAD_DOWN("Direcional Baixo", "▼", "▼", KeyEvent.KEYCODE_DPAD_DOWN),
    DPAD_LEFT("Direcional Esquerda", "◀", "◀", KeyEvent.KEYCODE_DPAD_LEFT),
    DPAD_RIGHT("Direcional Direita", "▶", "▶", KeyEvent.KEYCODE_DPAD_RIGHT),
}

@Serializable
enum class ResponseCurve(
    val labelPtBr: String,
    val descriptionPtBr: String,
) {
    LINEAR("Linear (1:1)", "Resposta fiel e direta, igual ao movimento físico do analógico."),
    PRECISA("Precisa (FPS)", "Mais controle nos movimentos leves para mira fina e menor tremor."),
    AGRESSIVA("Rápida (Ação)", "Atinge velocidade máxima mais cedo com inclinações médias."),
}

@Serializable
enum class MappingActionType(
    val labelPtBr: String,
    val shortTag: String,
) {
    DEFAULT("Padrão do controle", "Padrão"),
    SWAP_BUTTON("Trocar por outro botão", "Trocar"),
    SYSTEM_BACK("Sistema: Voltar", "Voltar"),
    SYSTEM_HOME("Sistema: Tela Inicial", "Início"),
    SYSTEM_RECENTS("Sistema: Apps Recentes", "Recentes"),
    SYSTEM_NOTIFICATIONS("Sistema: Notificações", "Notif."),
    SYSTEM_SCREENSHOT("Sistema: Capturar Tela", "Print"),
    MEDIA_PLAY_PAUSE("Mídia: Play / Pausar", "Play/Pause"),
    MEDIA_NEXT("Mídia: Próxima Faixa", "Próxima"),
    MEDIA_PREVIOUS("Mídia: Faixa Anterior", "Anterior"),
    VOLUME_UP("Áudio: Aumentar Volume", "Vol +"),
    VOLUME_DOWN("Áudio: Diminuir Volume", "Vol -"),
    TOUCH_POINT("Toque na Tela (Overlay)", "Toque"),
    DISABLED("Desativar botão", "Desligado"),
}

@Serializable
data class ButtonMapping(
    val sourceButton: GamepadButton,
    val actionType: MappingActionType = MappingActionType.DEFAULT,
    val targetButton: GamepadButton? = null,
    val touchXPercent: Float = 0.5f,
    val touchYPercent: Float = 0.5f,
) {
    fun describePtBr(): String = when (actionType) {
        MappingActionType.DEFAULT -> "Padrão (${sourceButton.psSymbol} / ${sourceButton.xboxSymbol})"
        MappingActionType.SWAP_BUTTON -> "Adaptado -> ${targetButton?.labelPtBr ?: "Outro"}"
        MappingActionType.TOUCH_POINT ->
            "Toque na tela (${(touchXPercent * 100).toInt()}%, ${(touchYPercent * 100).toInt()}%)"
        else -> actionType.labelPtBr
    }
}

@Serializable
data class ControllerProfile(
    val id: String,
    val name: String,
    val description: String,
    val isPreset: Boolean = false,
    val leftDeadzone: Float = 0.08f,
    val rightDeadzone: Float = 0.08f,
    val triggerThreshold: Float = 0.15f,
    val hairTriggerEnabled: Boolean = false,
    val sensitivity: Float = 1.0f,
    val responseCurve: ResponseCurve = ResponseCurve.LINEAR,
    val invertLeftX: Boolean = false,
    val invertLeftY: Boolean = false,
    val invertRightX: Boolean = false,
    val invertRightY: Boolean = false,
    val swapCrossCircleForPs4: Boolean = false,
    val vibrationIntensity: Float = 1.0f,
    val lightbarRed: Int = 0,
    val lightbarGreen: Int = 122,
    val lightbarBlue: Int = 255,
    val mappings: Map<GamepadButton, ButtonMapping> = emptyMap(),
)

data class StickState(
    val rawX: Float = 0f,
    val rawY: Float = 0f,
    val processedX: Float = 0f,
    val processedY: Float = 0f,
    val magnitudeRaw: Float = 0f,
    val magnitudeProcessed: Float = 0f,
    val angleDegrees: Float = 0f,
    val inDeadzone: Boolean = true,
)

data class ButtonEventLog(
    val timestampMs: Long,
    val buttonName: String,
    val androidKeyCode: Int,
    val keyCodeName: String,
    val scanCode: Int,
    val mappedActionLabel: String,
    val isPressed: Boolean,
)

data class DriftAnalysis(
    val isMeasuring: Boolean = false,
    val completed: Boolean = false,
    val leftMaxOffset: Float = 0f,
    val rightMaxOffset: Float = 0f,
    val recommendedLeftDeadzone: Float = 0.08f,
    val recommendedRightDeadzone: Float = 0.08f,
    val summaryPtBr: String = "Deixe os analógicos parados e toque em Iniciar Teste de Drift.",
)

data class LiveGamepadState(
    val pressedButtons: Set<GamepadButton> = emptySet(),
    val leftStick: StickState = StickState(),
    val rightStick: StickState = StickState(),
    val leftTriggerRaw: Float = 0f,
    val rightTriggerRaw: Float = 0f,
    val leftTriggerActive: Boolean = false,
    val rightTriggerActive: Boolean = false,
    val lastEvent: ButtonEventLog? = null,
    val eventHistory: List<ButtonEventLog> = emptyList(),
    val lastRawKeyCode: Int? = null,
    val lastRawKeyName: String? = null,
)
