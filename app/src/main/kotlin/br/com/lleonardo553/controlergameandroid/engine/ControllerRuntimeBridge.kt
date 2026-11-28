package br.com.lleonardo553.controlergameandroid.engine

import br.com.lleonardo553.controlergameandroid.data.model.ControllerProfile
import br.com.lleonardo553.controlergameandroid.data.model.GamepadButton
import br.com.lleonardo553.controlergameandroid.data.repository.DefaultProfiles
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Ponte em tempo real entre a interface principal e o Serviço de Acessibilidade / Overlay Flutuante.
 */
object ControllerRuntimeBridge {

    private val _activeProfile = MutableStateFlow(DefaultProfiles.builtInPresets().first())
    val activeProfile: StateFlow<ControllerProfile> = _activeProfile.asStateFlow()

    private val _isAccessibilityServiceConnected = MutableStateFlow(false)
    val isAccessibilityServiceConnected: StateFlow<Boolean> = _isAccessibilityServiceConnected.asStateFlow()

    private val _isAdapterActive = MutableStateFlow(true)
    val isAdapterActive: StateFlow<Boolean> = _isAdapterActive.asStateFlow()

    private val _isDiagnosticOrCaptureOpen = MutableStateFlow(false)
    val isDiagnosticOrCaptureOpen: StateFlow<Boolean> = _isDiagnosticOrCaptureOpen.asStateFlow()

    private val _isOverlayEditorVisible = MutableStateFlow(false)
    val isOverlayEditorVisible: StateFlow<Boolean> = _isOverlayEditorVisible.asStateFlow()

    private val _lastGlobalActionMessage = MutableStateFlow<String?>(null)
    val lastGlobalActionMessage: StateFlow<String?> = _lastGlobalActionMessage.asStateFlow()

    var onTouchPositionUpdatedFromOverlay: ((GamepadButton, Float, Float) -> Unit)? = null

    fun updateActiveProfile(profile: ControllerProfile) {
        _activeProfile.value = profile
    }

    fun setAccessibilityServiceConnected(connected: Boolean) {
        _isAccessibilityServiceConnected.value = connected
        if (!connected) {
            _isOverlayEditorVisible.value = false
        }
    }

    fun setAdapterActive(active: Boolean) {
        _isAdapterActive.value = active
    }

    fun setDiagnosticOrCaptureOpen(open: Boolean) {
        _isDiagnosticOrCaptureOpen.value = open
    }

    fun setOverlayEditorVisible(visible: Boolean) {
        _isOverlayEditorVisible.value = visible
    }

    fun notifyGlobalAction(message: String) {
        _lastGlobalActionMessage.value = message
    }
}
