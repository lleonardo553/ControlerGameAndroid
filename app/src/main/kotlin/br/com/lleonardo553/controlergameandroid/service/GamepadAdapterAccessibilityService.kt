package br.com.lleonardo553.controlergameandroid.service

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.content.Context
import android.graphics.Path
import android.media.AudioManager
import android.os.Build
import android.view.KeyEvent
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import br.com.lleonardo553.controlergameandroid.data.model.ButtonMapping
import br.com.lleonardo553.controlergameandroid.data.model.GamepadButton
import br.com.lleonardo553.controlergameandroid.data.model.MappingActionType
import br.com.lleonardo553.controlergameandroid.engine.ControllerRuntimeBridge
import br.com.lleonardo553.controlergameandroid.engine.InputProcessor
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

/**
 * Serviço de Acessibilidade do ControlerGameAndroid.
 * Permite aplicar remapeamentos globais de botões, atalhos do Android, mídia/volume
 * e toques virtuais na tela (sem necessidade de root).
 */
class GamepadAdapterAccessibilityService : AccessibilityService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var overlayObserverJob: Job? = null
    private var overlayManager: FloatingOverlayManager? = null
    private var audioManager: AudioManager? = null
    private var windowManager: WindowManager? = null

    override fun onServiceConnected() {
        super.onServiceConnected()
        audioManager = getSystemService(Context.AUDIO_SERVICE) as? AudioManager
        windowManager = getSystemService(Context.WINDOW_SERVICE) as? WindowManager
        overlayManager = FloatingOverlayManager(this)
        ControllerRuntimeBridge.setAccessibilityServiceConnected(true)

        overlayObserverJob?.cancel()
        overlayObserverJob = serviceScope.launch {
            combine(
                ControllerRuntimeBridge.isOverlayEditorVisible,
                ControllerRuntimeBridge.activeProfile,
            ) { visible, profile -> visible to profile }
                .collect { (visible, profile) ->
                    if (visible) {
                        overlayManager?.show(profile)
                    } else {
                        overlayManager?.hide()
                    }
                }
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // Interceptação orientada a eventos de controle via onKeyEvent
    }

    override fun onInterrupt() {
        overlayManager?.hide()
    }

    override fun onDestroy() {
        ControllerRuntimeBridge.setAccessibilityServiceConnected(false)
        overlayObserverJob?.cancel()
        overlayManager?.hide()
        serviceScope.cancel()
        super.onDestroy()
    }

    override fun onKeyEvent(event: KeyEvent): Boolean {
        if (!ControllerRuntimeBridge.isAdapterActive.value) return false
        if (ControllerRuntimeBridge.isDiagnosticOrCaptureOpen.value) return false
        if (!InputProcessor.isGamepadOrControllerKeyEvent(event)) return false

        val button = InputProcessor.keyCodeToGamepadButton(event.keyCode) ?: return false
        val profile = ControllerRuntimeBridge.activeProfile.value
        val mapping = InputProcessor.resolveMapping(button, profile)

        if (mapping.actionType == MappingActionType.DEFAULT) {
            return false
        }

        if (event.action == KeyEvent.ACTION_UP) {
            // Consome a liberação do botão para não disparar ação duplicada no app alvo
            return mapping.actionType != MappingActionType.SWAP_BUTTON
        }

        if (event.action != KeyEvent.ACTION_DOWN || event.repeatCount > 0) {
            return mapping.actionType != MappingActionType.SWAP_BUTTON
        }

        return executeMapping(mapping)
    }

    private fun executeMapping(mapping: ButtonMapping): Boolean {
        return when (mapping.actionType) {
            MappingActionType.DEFAULT -> false
            MappingActionType.DISABLED -> {
                ControllerRuntimeBridge.notifyGlobalAction("Botão ${mapping.sourceButton.psSymbol} bloqueado pelo perfil.")
                true
            }
            MappingActionType.SYSTEM_BACK -> {
                performGlobalAction(GLOBAL_ACTION_BACK)
                ControllerRuntimeBridge.notifyGlobalAction("Ação: Voltar")
                true
            }
            MappingActionType.SYSTEM_HOME -> {
                performGlobalAction(GLOBAL_ACTION_HOME)
                ControllerRuntimeBridge.notifyGlobalAction("Ação: Tela Inicial")
                true
            }
            MappingActionType.SYSTEM_RECENTS -> {
                performGlobalAction(GLOBAL_ACTION_RECENTS)
                ControllerRuntimeBridge.notifyGlobalAction("Ação: Apps Recentes")
                true
            }
            MappingActionType.SYSTEM_NOTIFICATIONS -> {
                performGlobalAction(GLOBAL_ACTION_NOTIFICATIONS)
                ControllerRuntimeBridge.notifyGlobalAction("Ação: Notificações")
                true
            }
            MappingActionType.SYSTEM_SCREENSHOT -> {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    performGlobalAction(GLOBAL_ACTION_TAKE_SCREENSHOT)
                    ControllerRuntimeBridge.notifyGlobalAction("Ação: Captura de Tela")
                }
                true
            }
            MappingActionType.VOLUME_UP -> {
                audioManager?.adjustStreamVolume(
                    AudioManager.STREAM_MUSIC,
                    AudioManager.ADJUST_RAISE,
                    AudioManager.FLAG_SHOW_UI,
                )
                ControllerRuntimeBridge.notifyGlobalAction("Volume +")
                true
            }
            MappingActionType.VOLUME_DOWN -> {
                audioManager?.adjustStreamVolume(
                    AudioManager.STREAM_MUSIC,
                    AudioManager.ADJUST_LOWER,
                    AudioManager.FLAG_SHOW_UI,
                )
                ControllerRuntimeBridge.notifyGlobalAction("Volume -")
                true
            }
            MappingActionType.MEDIA_PLAY_PAUSE -> {
                dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE)
                ControllerRuntimeBridge.notifyGlobalAction("Mídia: Play / Pause")
                true
            }
            MappingActionType.MEDIA_NEXT -> {
                dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_NEXT)
                ControllerRuntimeBridge.notifyGlobalAction("Mídia: Próxima")
                true
            }
            MappingActionType.MEDIA_PREVIOUS -> {
                dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_PREVIOUS)
                ControllerRuntimeBridge.notifyGlobalAction("Mídia: Anterior")
                true
            }
            MappingActionType.TOUCH_POINT -> {
                performScreenTap(mapping.touchXPercent, mapping.touchYPercent)
                ControllerRuntimeBridge.notifyGlobalAction(
                    "Toque virtual (${(mapping.touchXPercent * 100).toInt()}%, ${(mapping.touchYPercent * 100).toInt()}%)",
                )
                true
            }
            MappingActionType.SWAP_BUTTON -> {
                val target = mapping.targetButton
                if (target == GamepadButton.EAST) {
                    performGlobalAction(GLOBAL_ACTION_BACK)
                    true
                } else {
                    false
                }
            }
        }
    }

    private fun dispatchMediaKey(mediaKeyCode: Int) {
        val manager = audioManager ?: return
        manager.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, mediaKeyCode))
        manager.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_UP, mediaKeyCode))
    }

    private fun performScreenTap(xPercent: Float, yPercent: Float) {
        val (w, h) = screenDimensions()
        val px = (xPercent.coerceIn(0.01f, 0.99f) * w)
        val py = (yPercent.coerceIn(0.01f, 0.99f) * h)

        val path = Path().apply {
            moveTo(px, py)
        }
        val stroke = GestureDescription.StrokeDescription(path, 0L, 55L)
        val gesture = GestureDescription.Builder().addStroke(stroke).build()
        dispatchGesture(gesture, null, null)
    }

    private fun screenDimensions(): Pair<Int, Int> {
        val wm = windowManager
        return if (wm != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val bounds = wm.maximumWindowMetrics.bounds
            bounds.width().coerceAtLeast(1) to bounds.height().coerceAtLeast(1)
        } else {
            val metrics = resources.displayMetrics
            metrics.widthPixels.coerceAtLeast(1) to metrics.heightPixels.coerceAtLeast(1)
        }
    }
}
