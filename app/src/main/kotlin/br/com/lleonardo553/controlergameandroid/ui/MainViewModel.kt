package br.com.lleonardo553.controlergameandroid.ui

import android.app.Application
import android.content.ComponentName
import android.content.Context
import android.provider.Settings
import android.view.KeyEvent
import android.view.MotionEvent
import androidx.compose.ui.geometry.Offset
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import br.com.lleonardo553.controlergameandroid.ControlerGameApplication
import br.com.lleonardo553.controlergameandroid.data.model.ButtonEventLog
import br.com.lleonardo553.controlergameandroid.data.model.ButtonMapping
import br.com.lleonardo553.controlergameandroid.data.model.ConnectedControllerInfo
import br.com.lleonardo553.controlergameandroid.data.model.ControllerProfile
import br.com.lleonardo553.controlergameandroid.data.model.DriftAnalysis
import br.com.lleonardo553.controlergameandroid.data.model.GamepadButton
import br.com.lleonardo553.controlergameandroid.data.model.LiveGamepadState
import br.com.lleonardo553.controlergameandroid.data.model.MappingActionType
import br.com.lleonardo553.controlergameandroid.data.repository.DefaultProfiles
import br.com.lleonardo553.controlergameandroid.data.repository.ProfileStorePayload
import br.com.lleonardo553.controlergameandroid.engine.ControllerRuntimeBridge
import br.com.lleonardo553.controlergameandroid.engine.InputProcessor
import br.com.lleonardo553.controlergameandroid.engine.VibrationTestPattern
import br.com.lleonardo553.controlergameandroid.service.GamepadAdapterAccessibilityService
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import kotlin.math.roundToInt

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as ControlerGameApplication
    private val repository = app.profileRepository
    private val detector = app.controllerDetector
    private val ds4Driver = app.ds4UsbDriver
    private val vibrationManager = app.vibrationManager

    val controllers: StateFlow<List<ConnectedControllerInfo>> = detector.controllers
    val isAdapterActive: StateFlow<Boolean> = ControllerRuntimeBridge.isAdapterActive
    val isOverlayEditorVisible: StateFlow<Boolean> = ControllerRuntimeBridge.isOverlayEditorVisible
    val lastGlobalActionMessage: StateFlow<String?> = ControllerRuntimeBridge.lastGlobalActionMessage

    private val _profiles = MutableStateFlow<List<ControllerProfile>>(emptyList())
    val profiles: StateFlow<List<ControllerProfile>> = _profiles.asStateFlow()

    private val _activeProfile = MutableStateFlow(DefaultProfiles.builtInPresets().first())
    val activeProfile: StateFlow<ControllerProfile> = _activeProfile.asStateFlow()

    private val _liveState = MutableStateFlow(LiveGamepadState())
    val liveState: StateFlow<LiveGamepadState> = _liveState.asStateFlow()

    private val _leftTrail = MutableStateFlow<List<Offset>>(emptyList())
    val leftTrail: StateFlow<List<Offset>> = _leftTrail.asStateFlow()

    private val _rightTrail = MutableStateFlow<List<Offset>>(emptyList())
    val rightTrail: StateFlow<List<Offset>> = _rightTrail.asStateFlow()

    private val _recordStickTrail = MutableStateFlow(true)
    val recordStickTrail: StateFlow<Boolean> = _recordStickTrail.asStateFlow()

    private val _driftAnalysis = MutableStateFlow(DriftAnalysis())
    val driftAnalysis: StateFlow<DriftAnalysis> = _driftAnalysis.asStateFlow()

    private val _isAccessibilityEnabled = MutableStateFlow(false)
    val isAccessibilityEnabled: StateFlow<Boolean> = _isAccessibilityEnabled.asStateFlow()

    private val _ds4UsbPresent = MutableStateFlow(false)
    val ds4UsbPresent: StateFlow<Boolean> = _ds4UsbPresent.asStateFlow()

    private val _ds4UsbPermissionGranted = MutableStateFlow(false)
    val ds4UsbPermissionGranted: StateFlow<Boolean> = _ds4UsbPermissionGranted.asStateFlow()

    private val _vibrationIntensityTest = MutableStateFlow(1.0f)
    val vibrationIntensityTest: StateFlow<Float> = _vibrationIntensityTest.asStateFlow()

    private val _vibrationDurationMs = MutableStateFlow(500L)
    val vibrationDurationMs: StateFlow<Long> = _vibrationDurationMs.asStateFlow()

    private val _allowPhoneFallback = MutableStateFlow(false)
    val allowPhoneFallback: StateFlow<Boolean> = _allowPhoneFallback.asStateFlow()

    private val _vibrationFeedback = MutableStateFlow<String?>(null)
    val vibrationFeedback: StateFlow<String?> = _vibrationFeedback.asStateFlow()

    private val _capturingButtonActive = MutableStateFlow(false)
    val capturingButtonActive: StateFlow<Boolean> = _capturingButtonActive.asStateFlow()

    private val _capturedButtonForEdit = MutableStateFlow<GamepadButton?>(null)
    val capturedButtonForEdit: StateFlow<GamepadButton?> = _capturedButtonForEdit.asStateFlow()

    private val _statusToast = MutableStateFlow<String?>(null)
    val statusToast: StateFlow<String?> = _statusToast.asStateFlow()

    private var driftJob: Job? = null

    init {
        val store = repository.loadStore()
        _profiles.value = store.profiles
        val initialActive = store.profiles.firstOrNull { it.id == store.activeProfileId }
            ?: store.profiles.first()
        setActiveProfileInternal(initialActive, persist = false)

        ControllerRuntimeBridge.onTouchPositionUpdatedFromOverlay = { button, xPct, yPct ->
            updateButtonMapping(
                ButtonMapping(
                    sourceButton = button,
                    actionType = MappingActionType.TOUCH_POINT,
                    touchXPercent = xPct,
                    touchYPercent = yPct,
                ),
            )
        }

        viewModelScope.launch {
            ControllerRuntimeBridge.isAccessibilityServiceConnected.collect {
                refreshSystemStates()
            }
        }
    }

    fun startHardwareMonitoring() {
        detector.startListening()
        refreshSystemStates()
    }

    fun stopHardwareMonitoring() {
        detector.stopListening()
        vibrationManager.stopAll(
            _activeProfile.value.lightbarRed,
            _activeProfile.value.lightbarGreen,
            _activeProfile.value.lightbarBlue,
        )
    }

    fun refreshSystemStates() {
        detector.refreshControllers()
        val connectedByBridge = ControllerRuntimeBridge.isAccessibilityServiceConnected.value
        val enabledInSettings = isAccessibilityServiceEnabledInSettings(app)
        _isAccessibilityEnabled.value = connectedByBridge || enabledInSettings

        val ds4 = ds4Driver.findConnectedDualShock4()
        _ds4UsbPresent.value = ds4 != null
        _ds4UsbPermissionGranted.value = ds4 != null && ds4Driver.hasPermission(ds4)

        if (ds4 != null && ds4Driver.hasPermission(ds4)) {
            val p = _activeProfile.value
            vibrationManager.applyDs4LightbarColor(p.lightbarRed, p.lightbarGreen, p.lightbarBlue)
        }
    }

    fun requestDs4UsbPermission() {
        val device = ds4Driver.findConnectedDualShock4()
        if (device == null) {
            _statusToast.value = "Nenhum controle PS4 (DualShock 4) detectado via cabo USB OTG."
            return
        }
        if (ds4Driver.hasPermission(device)) {
            refreshSystemStates()
            _statusToast.value = "Controle USB Direto do DualShock 4 já está liberado!"
        } else {
            ds4Driver.requestPermission(device)
        }
    }

    fun onUsbPermissionResult(granted: Boolean) {
        refreshSystemStates()
        _statusToast.value = if (granted) {
            "Acesso USB Direto ao DualShock 4 autorizado! LED RGB e vibração dupla liberados."
        } else {
            "Permissão USB negada. Você ainda pode usar o controle normalmente via sistema Android."
        }
    }

    fun setDiagnosticModeActive(active: Boolean) {
        ControllerRuntimeBridge.setDiagnosticOrCaptureOpen(active)
    }

    fun setAdapterActive(active: Boolean) {
        ControllerRuntimeBridge.setAdapterActive(active)
    }

    fun toggleOverlayEditor() {
        if (!_isAccessibilityEnabled.value) {
            _statusToast.value = "Ative primeiro o Adaptador nas Configurações de Acessibilidade."
            return
        }
        val next = !ControllerRuntimeBridge.isOverlayEditorVisible.value
        ControllerRuntimeBridge.setOverlayEditorVisible(next)
    }

    fun selectProfile(profileId: String) {
        val found = _profiles.value.firstOrNull { it.id == profileId } ?: return
        setActiveProfileInternal(found, persist = true)
        _statusToast.value = "Perfil ativado: ${found.name}"
    }

    fun updateActiveProfile(transform: (ControllerProfile) -> ControllerProfile) {
        val updated = transform(_activeProfile.value)
        val newList = _profiles.value.map { if (it.id == updated.id) updated else it }
        _profiles.value = newList
        setActiveProfileInternal(updated, persist = true)
    }

    fun updateButtonMapping(mapping: ButtonMapping) {
        updateActiveProfile { profile ->
            val nextMappings = profile.mappings.toMutableMap()
            if (mapping.actionType == MappingActionType.DEFAULT) {
                nextMappings.remove(mapping.sourceButton)
            } else {
                nextMappings[mapping.sourceButton] = mapping
            }
            profile.copy(mappings = nextMappings)
        }
    }

    fun createCustomProfile(name: String, baseOnCurrent: Boolean = true) {
        val trimmed = name.trim().ifBlank { "Meu Perfil ${(_profiles.value.size + 1)}" }
        val base = if (baseOnCurrent) _activeProfile.value else DefaultProfiles.builtInPresets().first()
        val created = base.copy(
            id = "custom_${UUID.randomUUID().toString().take(8)}",
            name = trimmed,
            description = "Perfil personalizado criado no aplicativo.",
            isPreset = false,
        )
        val newList = _profiles.value + created
        _profiles.value = newList
        setActiveProfileInternal(created, persist = true)
        _statusToast.value = "Perfil \"$trimmed\" criado com sucesso."
    }

    fun deleteProfile(profileId: String) {
        val target = _profiles.value.firstOrNull { it.id == profileId } ?: return
        if (target.isPreset) {
            _statusToast.value = "Perfis predefinidos não podem ser excluídos (você pode editá-los ou restaurar)."
            return
        }
        val remaining = _profiles.value.filterNot { it.id == profileId }
        if (remaining.isEmpty()) return
        _profiles.value = remaining
        val nextActive = if (_activeProfile.value.id == profileId) remaining.first() else _activeProfile.value
        setActiveProfileInternal(nextActive, persist = true)
        _statusToast.value = "Perfil removido."
    }

    fun resetAllProfiles() {
        val reset = repository.resetToDefaults()
        _profiles.value = reset.profiles
        setActiveProfileInternal(reset.profiles.first(), persist = false)
        _statusToast.value = "Perfis padrão estilo DS4Windows restaurados."
    }

    fun exportActiveProfileJson(): String = DefaultProfiles.encodeProfile(_activeProfile.value)

    fun importProfileJson(rawJson: String): Boolean {
        val decoded = DefaultProfiles.decodeProfile(rawJson) ?: return false
        val imported = decoded.copy(
            id = "import_${UUID.randomUUID().toString().take(8)}",
            name = "${decoded.name} (Importado)",
            isPreset = false,
        )
        _profiles.value = _profiles.value + imported
        setActiveProfileInternal(imported, persist = true)
        _statusToast.value = "Perfil \"${imported.name}\" importado!"
        return true
    }

    fun startCaptureButtonMode() {
        _capturedButtonForEdit.value = null
        _capturingButtonActive.value = true
        setDiagnosticModeActive(true)
    }

    fun cancelCaptureButtonMode() {
        _capturingButtonActive.value = false
        setDiagnosticModeActive(false)
    }

    fun clearCapturedButtonSelection() {
        _capturedButtonForEdit.value = null
    }

    fun clearToast() {
        _statusToast.value = null
    }

    // --- Processamento de Hardware (Botões, Analógicos, Gatilhos, Drift) ---

    fun onHardwareKeyEvent(event: KeyEvent, interceptGamepadKeys: Boolean): Boolean {
        if (!InputProcessor.isGamepadOrControllerKeyEvent(event)) return false

        val button = InputProcessor.keyCodeToGamepadButton(event.keyCode)
        val isDown = event.action == KeyEvent.ACTION_DOWN
        val isUp = event.action == KeyEvent.ACTION_UP

        if (button != null && _capturingButtonActive.value && isDown && event.repeatCount == 0) {
            _capturingButtonActive.value = false
            _capturedButtonForEdit.value = button
            return true
        }

        if (isDown && event.repeatCount == 0) {
            val profile = _activeProfile.value
            val mappedLabel = button?.let {
                InputProcessor.resolveMapping(it, profile).describePtBr()
            } ?: "Tecla não mapeada"

            val log = ButtonEventLog(
                timestampMs = System.currentTimeMillis(),
                buttonName = button?.labelPtBr ?: "Código ${event.keyCode}",
                androidKeyCode = event.keyCode,
                keyCodeName = KeyEvent.keyCodeToString(event.keyCode),
                scanCode = event.scanCode,
                mappedActionLabel = mappedLabel,
                isPressed = true,
            )

            _liveState.update { state ->
                val nextPressed = if (button != null) state.pressedButtons + button else state.pressedButtons
                state.copy(
                    pressedButtons = nextPressed,
                    lastEvent = log,
                    eventHistory = (listOf(log) + state.eventHistory).take(10),
                    lastRawKeyCode = event.keyCode,
                    lastRawKeyName = KeyEvent.keyCodeToString(event.keyCode),
                )
            }
        } else if (isUp) {
            _liveState.update { state ->
                val nextPressed = if (button != null) state.pressedButtons - button else state.pressedButtons
                state.copy(
                    pressedButtons = nextPressed,
                    lastRawKeyCode = event.keyCode,
                    lastRawKeyName = KeyEvent.keyCodeToString(event.keyCode),
                )
            }
        }

        return interceptGamepadKeys
    }

    fun onHardwareMotionEvent(event: MotionEvent): Boolean {
        val axes = InputProcessor.extractAxes(event)
        val profile = _activeProfile.value

        val leftStick = InputProcessor.processStick(
            rawX = axes.leftX,
            rawY = axes.leftY,
            deadzone = profile.leftDeadzone,
            sensitivity = profile.sensitivity,
            curve = profile.responseCurve,
            invertX = profile.invertLeftX,
            invertY = profile.invertLeftY,
        )

        val rightStick = InputProcessor.processStick(
            rawX = axes.rightX,
            rawY = axes.rightY,
            deadzone = profile.rightDeadzone,
            sensitivity = profile.sensitivity,
            curve = profile.responseCurve,
            invertX = profile.invertRightX,
            invertY = profile.invertRightY,
        )

        val l2Active = InputProcessor.isTriggerPressed(axes.leftTrigger, profile)
        val r2Active = InputProcessor.isTriggerPressed(axes.rightTrigger, profile)

        _liveState.update { state ->
            val updatedButtons = state.pressedButtons.toMutableSet()
            // D-Pad Hat Axes
            if (axes.hatX < -0.5f) updatedButtons.add(GamepadButton.DPAD_LEFT) else updatedButtons.remove(GamepadButton.DPAD_LEFT)
            if (axes.hatX > 0.5f) updatedButtons.add(GamepadButton.DPAD_RIGHT) else updatedButtons.remove(GamepadButton.DPAD_RIGHT)
            if (axes.hatY < -0.5f) updatedButtons.add(GamepadButton.DPAD_UP) else updatedButtons.remove(GamepadButton.DPAD_UP)
            if (axes.hatY > 0.5f) updatedButtons.add(GamepadButton.DPAD_DOWN) else updatedButtons.remove(GamepadButton.DPAD_DOWN)

            // Gatilhos como estado lógico
            if (l2Active) updatedButtons.add(GamepadButton.L2) else updatedButtons.remove(GamepadButton.L2)
            if (r2Active) updatedButtons.add(GamepadButton.R2) else updatedButtons.remove(GamepadButton.R2)

            state.copy(
                pressedButtons = updatedButtons,
                leftStick = leftStick,
                rightStick = rightStick,
                leftTriggerRaw = axes.leftTrigger,
                rightTriggerRaw = axes.rightTrigger,
                leftTriggerActive = l2Active,
                rightTriggerActive = r2Active,
            )
        }

        if (_recordStickTrail.value) {
            if (leftStick.magnitudeRaw > 0.05f) {
                _leftTrail.update { (it + Offset(leftStick.rawX, leftStick.rawY)).takeLast(220) }
            }
            if (rightStick.magnitudeRaw > 0.05f) {
                _rightTrail.update { (it + Offset(rightStick.rawX, rightStick.rawY)).takeLast(220) }
            }
        }

        if (_driftAnalysis.value.isMeasuring) {
            _driftAnalysis.update { drift ->
                drift.copy(
                    leftMaxOffset = maxOf(drift.leftMaxOffset, leftStick.magnitudeRaw),
                    rightMaxOffset = maxOf(drift.rightMaxOffset, rightStick.magnitudeRaw),
                )
            }
        }

        return true
    }

    fun clearEventHistory() {
        _liveState.update { it.copy(eventHistory = emptyList(), lastEvent = null) }
    }

    fun setRecordStickTrail(enabled: Boolean) {
        _recordStickTrail.value = enabled
    }

    fun clearStickTrails() {
        _leftTrail.value = emptyList()
        _rightTrail.value = emptyList()
    }

    fun startDriftMeasurement() {
        driftJob?.cancel()
        val initialLeft = _liveState.value.leftStick.magnitudeRaw
        val initialRight = _liveState.value.rightStick.magnitudeRaw
        _driftAnalysis.value = DriftAnalysis(
            isMeasuring = true,
            completed = false,
            leftMaxOffset = initialLeft,
            rightMaxOffset = initialRight,
            summaryPtBr = "Medindo repouso por 3 segundos... Não toque nos analógicos!",
        )
        driftJob = viewModelScope.launch {
            delay(3000L)
            val measured = _driftAnalysis.value
            val recLeft = InputProcessor.recommendDeadzone(measured.leftMaxOffset)
            val recRight = InputProcessor.recommendDeadzone(measured.rightMaxOffset)
            val hasDrift = measured.leftMaxOffset > 0.06f || measured.rightMaxOffset > 0.06f
            val summary = if (hasDrift) {
                "Drift detectado! Desvio Esq: ${(measured.leftMaxOffset * 100).roundToInt()}% | Dir: ${(measured.rightMaxOffset * 100).roundToInt()}%. Recomendamos Zona Morta de ${(recLeft * 100).roundToInt()}% (Esq) e ${(recRight * 100).roundToInt()}% (Dir)."
            } else {
                "Excelente! Analógicos estáveis em repouso (Esq: ${(measured.leftMaxOffset * 100).roundToInt()}% | Dir: ${(measured.rightMaxOffset * 100).roundToInt()}%). Sem drift perceptível."
            }
            _driftAnalysis.value = measured.copy(
                isMeasuring = false,
                completed = true,
                recommendedLeftDeadzone = recLeft,
                recommendedRightDeadzone = recRight,
                summaryPtBr = summary,
            )
        }
    }

    fun applyRecommendedDeadzones() {
        val analysis = _driftAnalysis.value
        updateActiveProfile {
            it.copy(
                leftDeadzone = analysis.recommendedLeftDeadzone,
                rightDeadzone = analysis.recommendedRightDeadzone,
            )
        }
        _statusToast.value = "Zona Morta recomendada aplicada ao perfil atual!"
    }

    // --- Testes de Vibração & LED ---

    fun setTestVibrationIntensity(value: Float) {
        _vibrationIntensityTest.value = value.coerceIn(0.1f, 1f)
    }

    fun setTestVibrationDuration(ms: Long) {
        _vibrationDurationMs.value = ms.coerceIn(150L, 2000L)
    }

    fun setAllowPhoneFallback(allow: Boolean) {
        _allowPhoneFallback.value = allow
    }

    fun testVibration(pattern: VibrationTestPattern) {
        val profile = _activeProfile.value
        val effectiveIntensity = (_vibrationIntensityTest.value * profile.vibrationIntensity)
            .coerceIn(0.05f, 1f)
        val result = vibrationManager.triggerTest(
            deviceId = controllers.value.firstOrNull()?.deviceId,
            pattern = pattern,
            intensity = effectiveIntensity,
            durationMs = _vibrationDurationMs.value,
            ledRed = profile.lightbarRed,
            ledGreen = profile.lightbarGreen,
            ledBlue = profile.lightbarBlue,
            allowPhoneFallback = _allowPhoneFallback.value,
        )
        _vibrationFeedback.value = result.messagePtBr
    }

    fun stopVibration() {
        val p = _activeProfile.value
        vibrationManager.stopAll(p.lightbarRed, p.lightbarGreen, p.lightbarBlue)
        _vibrationFeedback.value = "Vibração interrompida."
    }

    fun setLightbarColor(red: Int, green: Int, blue: Int) {
        updateActiveProfile {
            it.copy(lightbarRed = red, lightbarGreen = green, lightbarBlue = blue)
        }
        val applied = vibrationManager.applyDs4LightbarColor(red, green, blue)
        if (applied) {
            _vibrationFeedback.value = "Cor da barra LED atualizada no DualShock 4!"
        }
    }

    private fun setActiveProfileInternal(profile: ControllerProfile, persist: Boolean) {
        _activeProfile.value = profile
        ControllerRuntimeBridge.updateActiveProfile(profile)
        if (persist) {
            repository.saveStore(
                ProfileStorePayload(
                    activeProfileId = profile.id,
                    profiles = _profiles.value,
                ),
            )
        }
        val ds4 = ds4Driver.findConnectedDualShock4()
        if (ds4 != null && ds4Driver.hasPermission(ds4)) {
            vibrationManager.applyDs4LightbarColor(
                profile.lightbarRed,
                profile.lightbarGreen,
                profile.lightbarBlue,
            )
        }
    }

    private fun isAccessibilityServiceEnabledInSettings(context: Context): Boolean {
        val component = ComponentName(context, GamepadAdapterAccessibilityService::class.java)
        val fullName = component.flattenToString()
        val shortName = component.flattenToShortString()
        val enabled = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES,
        ) ?: return false
        return enabled.split(':').any {
            it.equals(fullName, ignoreCase = true) || it.equals(shortName, ignoreCase = true)
        }
    }

    override fun onCleared() {
        stopHardwareMonitoring()
        ds4Driver.closeConnection()
        super.onCleared()
    }
}
