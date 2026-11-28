package br.com.lleonardo553.controlergameandroid.service

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.util.TypedValue
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.TextView
import br.com.lleonardo553.controlergameandroid.data.model.ControllerProfile
import br.com.lleonardo553.controlergameandroid.data.model.GamepadButton
import br.com.lleonardo553.controlergameandroid.data.model.MappingActionType
import br.com.lleonardo553.controlergameandroid.engine.ControllerRuntimeBridge
import kotlin.math.roundToInt

/**
 * Gerencia marcadores flutuantes arrastáveis sobre a tela (via TYPE_ACCESSIBILITY_OVERLAY)
 * para o usuário posicionar toques virtuais diretamente sobre os botões de qualquer jogo.
 */
class FloatingOverlayManager(
    private val context: Context,
) {
    private val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
    private val markerViews = mutableMapOf<GamepadButton, View>()
    private var controlBarView: View? = null

    fun show(profile: ControllerProfile) {
        hide()
        showControlBar()
        profile.mappings.values
            .filter { it.actionType == MappingActionType.TOUCH_POINT }
            .forEach { mapping ->
                addDraggableMarker(
                    button = mapping.sourceButton,
                    xPercent = mapping.touchXPercent,
                    yPercent = mapping.touchYPercent,
                )
            }
    }

    fun hide() {
        controlBarView?.let { view ->
            runCatching { windowManager.removeView(view) }
        }
        controlBarView = null

        markerViews.values.forEach { view ->
            runCatching { windowManager.removeView(view) }
        }
        markerViews.clear()
    }

    private fun showControlBar() {
        val container = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(12), dp(8), dp(12), dp(8))
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#E60F172A"))
                cornerRadius = dp(20).toFloat()
                setStroke(dp(1), Color.parseColor("#38BDF8"))
            }
        }

        val title = TextView(context).apply {
            text = "Arraste os alvos sobre o jogo  •  "
            setTextColor(Color.WHITE)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
            typeface = Typeface.DEFAULT_BOLD
        }

        val closeBtn = TextView(context).apply {
            text = "Fechar Editor"
            setTextColor(Color.parseColor("#0F172A"))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
            typeface = Typeface.DEFAULT_BOLD
            setPadding(dp(10), dp(4), dp(10), dp(4))
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#38BDF8"))
                cornerRadius = dp(12).toFloat()
            }
            setOnClickListener {
                ControllerRuntimeBridge.setOverlayEditorVisible(false)
                hide()
            }
        }

        container.addView(title)
        container.addView(closeBtn)

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT,
        ).apply {
            gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
            y = dp(42)
        }

        runCatching {
            windowManager.addView(container, params)
            controlBarView = container
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun addDraggableMarker(
        button: GamepadButton,
        xPercent: Float,
        yPercent: Float,
    ) {
        val (screenW, screenH) = screenDimensions()
        val sizePx = dp(52)

        val marker = TextView(context).apply {
            text = button.psSymbol
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
            typeface = Typeface.DEFAULT_BOLD
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(Color.parseColor("#CC0284C7"))
                setStroke(dp(2), Color.parseColor("#BAE6FD"))
            }
        }

        val params = WindowManager.LayoutParams(
            sizePx,
            sizePx,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT,
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = (xPercent.coerceIn(0.03f, 0.97f) * screenW - sizePx / 2f).roundToInt()
            y = (yPercent.coerceIn(0.05f, 0.95f) * screenH - sizePx / 2f).roundToInt()
        }

        var initialX = 0
        var initialY = 0
        var initialTouchX = 0f
        var initialTouchY = 0f

        marker.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    initialX = params.x
                    initialY = params.y
                    initialTouchX = event.rawX
                    initialTouchY = event.rawY
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    params.x = (initialX + (event.rawX - initialTouchX)).roundToInt()
                    params.y = (initialY + (event.rawY - initialTouchY)).roundToInt()
                    runCatching { windowManager.updateViewLayout(marker, params) }
                    true
                }
                MotionEvent.ACTION_UP -> {
                    val centerX = (params.x + sizePx / 2f) / screenW.toFloat()
                    val centerY = (params.y + sizePx / 2f) / screenH.toFloat()
                    ControllerRuntimeBridge.onTouchPositionUpdatedFromOverlay?.invoke(
                        button,
                        centerX.coerceIn(0.02f, 0.98f),
                        centerY.coerceIn(0.02f, 0.98f),
                    )
                    true
                }
                else -> false
            }
        }

        runCatching {
            windowManager.addView(marker, params)
            markerViews[button] = marker
        }
    }

    private fun screenDimensions(): Pair<Int, Int> {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val bounds = windowManager.maximumWindowMetrics.bounds
            bounds.width().coerceAtLeast(1) to bounds.height().coerceAtLeast(1)
        } else {
            val metrics = context.resources.displayMetrics
            metrics.widthPixels.coerceAtLeast(1) to metrics.heightPixels.coerceAtLeast(1)
        }
    }

    private fun dp(value: Int): Int {
        return TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            value.toFloat(),
            context.resources.displayMetrics,
        ).roundToInt()
    }
}
