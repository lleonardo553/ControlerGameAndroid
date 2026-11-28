package br.com.lleonardo553.controlergameandroid.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.com.lleonardo553.controlergameandroid.data.model.ControllerFamily
import br.com.lleonardo553.controlergameandroid.data.model.GamepadButton
import br.com.lleonardo553.controlergameandroid.data.model.LiveGamepadState
import br.com.lleonardo553.controlergameandroid.ui.theme.NeonCyan
import br.com.lleonardo553.controlergameandroid.ui.theme.NeonEmerald
import br.com.lleonardo553.controlergameandroid.ui.theme.PsCircleRed
import br.com.lleonardo553.controlergameandroid.ui.theme.PsCrossBlue
import br.com.lleonardo553.controlergameandroid.ui.theme.PsSquarePink
import br.com.lleonardo553.controlergameandroid.ui.theme.PsTriangleGreen
import br.com.lleonardo553.controlergameandroid.ui.theme.SurfaceCard
import br.com.lleonardo553.controlergameandroid.ui.theme.SurfaceElevated

@Composable
fun InteractiveControllerDiagram(
    liveState: LiveGamepadState,
    family: ControllerFamily,
    lightbarColor: Color,
    modifier: Modifier = Modifier,
) {
    val textMeasurer = rememberTextMeasurer()
    val useXboxLabels = family == ControllerFamily.XBOX

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(230.dp),
    ) {
        val w = size.width
        val h = size.height
        val pressed = liveState.pressedButtons

        // Gatilhos L2 / R2 no topo
        drawTriggerBar(
            topLeft = Offset(w * 0.14f, h * 0.04f),
            size = Size(w * 0.16f, h * 0.11f),
            progress = if (GamepadButton.L2 in pressed) 1f else liveState.leftTriggerRaw,
            active = liveState.leftTriggerActive || GamepadButton.L2 in pressed,
            label = if (useXboxLabels) "LT" else "L2",
            textMeasurer = textMeasurer,
        )
        drawTriggerBar(
            topLeft = Offset(w * 0.70f, h * 0.04f),
            size = Size(w * 0.16f, h * 0.11f),
            progress = if (GamepadButton.R2 in pressed) 1f else liveState.rightTriggerRaw,
            active = liveState.rightTriggerActive || GamepadButton.R2 in pressed,
            label = if (useXboxLabels) "RT" else "R2",
            textMeasurer = textMeasurer,
        )

        // Ombros L1 / R1
        drawPillButton(
            topLeft = Offset(w * 0.14f, h * 0.17f),
            size = Size(w * 0.16f, h * 0.09f),
            active = GamepadButton.L1 in pressed,
            label = if (useXboxLabels) "LB" else "L1",
            activeColor = NeonCyan,
            textMeasurer = textMeasurer,
        )
        drawPillButton(
            topLeft = Offset(w * 0.70f, h * 0.17f),
            size = Size(w * 0.16f, h * 0.09f),
            active = GamepadButton.R1 in pressed,
            label = if (useXboxLabels) "RB" else "R1",
            activeColor = NeonCyan,
            textMeasurer = textMeasurer,
        )

        // Silhueta principal do controle
        val bodyPath = Path().apply {
            moveTo(w * 0.22f, h * 0.28f)
            lineTo(w * 0.78f, h * 0.28f)
            cubicTo(w * 0.89f, h * 0.28f, w * 0.94f, h * 0.48f, w * 0.95f, h * 0.76f)
            cubicTo(w * 0.96f, h * 0.93f, w * 0.84f, h * 0.98f, w * 0.76f, h * 0.87f)
            lineTo(w * 0.67f, h * 0.74f)
            lineTo(w * 0.33f, h * 0.74f)
            lineTo(w * 0.24f, h * 0.87f)
            cubicTo(w * 0.16f, h * 0.98f, w * 0.04f, h * 0.93f, w * 0.05f, h * 0.76f)
            cubicTo(w * 0.06f, h * 0.48f, w * 0.11f, h * 0.28f, w * 0.22f, h * 0.28f)
            close()
        }
        drawPath(path = bodyPath, color = SurfaceCard)
        drawPath(
            path = bodyPath,
            color = Color(0xFF3B4D70),
            style = Stroke(width = 3f),
        )

        // Barra Lightbar LED estilo DualShock 4 + Touchpad
        val touchpadColor = if (GamepadButton.TOUCHPAD in pressed) NeonCyan.copy(alpha = 0.45f) else SurfaceElevated
        drawRoundRect(
            color = touchpadColor,
            topLeft = Offset(w * 0.38f, h * 0.31f),
            size = Size(w * 0.24f, h * 0.18f),
            cornerRadius = CornerRadius(14f, 14f),
        )
        drawRoundRect(
            color = lightbarColor,
            topLeft = Offset(w * 0.40f, h * 0.285f),
            size = Size(w * 0.20f, 7f),
            cornerRadius = CornerRadius(6f, 6f),
        )

        // Share / PS / Options
        drawSmallCircleButton(
            center = Offset(w * 0.34f, h * 0.37f),
            radius = h * 0.042f,
            active = GamepadButton.SHARE in pressed,
            label = "SH",
            activeColor = NeonCyan,
            textMeasurer = textMeasurer,
        )
        drawSmallCircleButton(
            center = Offset(w * 0.66f, h * 0.37f),
            radius = h * 0.042f,
            active = GamepadButton.OPTIONS in pressed,
            label = "OP",
            activeColor = NeonCyan,
            textMeasurer = textMeasurer,
        )
        drawSmallCircleButton(
            center = Offset(w * 0.50f, h * 0.59f),
            radius = h * 0.05f,
            active = GamepadButton.PS in pressed,
            label = if (useXboxLabels) "XB" else "PS",
            activeColor = NeonCyan,
            textMeasurer = textMeasurer,
        )

        // D-Pad (Esquerda)
        val dpadCenter = Offset(w * 0.23f, h * 0.48f)
        val dpadStep = h * 0.095f
        val dpadSize = h * 0.075f
        drawDpadCell(
            center = Offset(dpadCenter.x, dpadCenter.y - dpadStep),
            size = dpadSize,
            active = GamepadButton.DPAD_UP in pressed,
            label = "▲",
            textMeasurer = textMeasurer,
        )
        drawDpadCell(
            center = Offset(dpadCenter.x, dpadCenter.y + dpadStep),
            size = dpadSize,
            active = GamepadButton.DPAD_DOWN in pressed,
            label = "▼",
            textMeasurer = textMeasurer,
        )
        drawDpadCell(
            center = Offset(dpadCenter.x - dpadStep, dpadCenter.y),
            size = dpadSize,
            active = GamepadButton.DPAD_LEFT in pressed,
            label = "◀",
            textMeasurer = textMeasurer,
        )
        drawDpadCell(
            center = Offset(dpadCenter.x + dpadStep, dpadCenter.y),
            size = dpadSize,
            active = GamepadButton.DPAD_RIGHT in pressed,
            label = "▶",
            textMeasurer = textMeasurer,
        )

        // Botões de ação (Direita)
        val faceCenter = Offset(w * 0.77f, h * 0.48f)
        val faceStep = h * 0.105f
        val faceR = h * 0.055f

        drawSmallCircleButton(
            center = Offset(faceCenter.x, faceCenter.y - faceStep),
            radius = faceR,
            active = GamepadButton.NORTH in pressed,
            label = if (useXboxLabels) "Y" else "△",
            activeColor = PsTriangleGreen,
            textMeasurer = textMeasurer,
        )
        drawSmallCircleButton(
            center = Offset(faceCenter.x + faceStep, faceCenter.y),
            radius = faceR,
            active = GamepadButton.EAST in pressed,
            label = if (useXboxLabels) "B" else "○",
            activeColor = PsCircleRed,
            textMeasurer = textMeasurer,
        )
        drawSmallCircleButton(
            center = Offset(faceCenter.x, faceCenter.y + faceStep),
            radius = faceR,
            active = GamepadButton.SOUTH in pressed,
            label = if (useXboxLabels) "A" else "✕",
            activeColor = PsCrossBlue,
            textMeasurer = textMeasurer,
        )
        drawSmallCircleButton(
            center = Offset(faceCenter.x - faceStep, faceCenter.y),
            radius = faceR,
            active = GamepadButton.WEST in pressed,
            label = if (useXboxLabels) "X" else "□",
            activeColor = PsSquarePink,
            textMeasurer = textMeasurer,
        )

        // Analógicos LS (L3) e RS (R3)
        drawStickSocket(
            center = Offset(w * 0.37f, h * 0.65f),
            radius = h * 0.11f,
            stickX = liveState.leftStick.processedX,
            stickY = liveState.leftStick.processedY,
            clicked = GamepadButton.L3 in pressed,
            label = "L3",
            textMeasurer = textMeasurer,
        )
        drawStickSocket(
            center = Offset(w * 0.63f, h * 0.65f),
            radius = h * 0.11f,
            stickX = liveState.rightStick.processedX,
            stickY = liveState.rightStick.processedY,
            clicked = GamepadButton.R3 in pressed,
            label = "R3",
            textMeasurer = textMeasurer,
        )
    }
}

private fun DrawScope.drawTriggerBar(
    topLeft: Offset,
    size: Size,
    progress: Float,
    active: Boolean,
    label: String,
    textMeasurer: TextMeasurer,
) {
    drawRoundRect(
        color = SurfaceElevated,
        topLeft = topLeft,
        size = size,
        cornerRadius = CornerRadius(10f, 10f),
    )
    val clamped = progress.coerceIn(0f, 1f)
    if (clamped > 0.01f) {
        drawRoundRect(
            color = if (active) NeonEmerald else NeonCyan,
            topLeft = topLeft,
            size = Size(size.width * clamped, size.height),
            cornerRadius = CornerRadius(10f, 10f),
        )
    }
    drawRoundRect(
        color = if (active) NeonEmerald else Color(0xFF475569),
        topLeft = topLeft,
        size = size,
        cornerRadius = CornerRadius(10f, 10f),
        style = Stroke(width = 2f),
    )
    drawCenteredText(
        text = "$label ${(clamped * 100).toInt()}%",
        center = Offset(topLeft.x + size.width / 2f, topLeft.y + size.height / 2f),
        color = Color.White,
        textMeasurer = textMeasurer,
        fontSizeSp = 10f,
    )
}

private fun DrawScope.drawPillButton(
    topLeft: Offset,
    size: Size,
    active: Boolean,
    label: String,
    activeColor: Color,
    textMeasurer: TextMeasurer,
) {
    drawRoundRect(
        color = if (active) activeColor else SurfaceElevated,
        topLeft = topLeft,
        size = size,
        cornerRadius = CornerRadius(12f, 12f),
    )
    drawRoundRect(
        color = if (active) Color.White else Color(0xFF475569),
        topLeft = topLeft,
        size = size,
        cornerRadius = CornerRadius(12f, 12f),
        style = Stroke(width = 2f),
    )
    drawCenteredText(
        text = label,
        center = Offset(topLeft.x + size.width / 2f, topLeft.y + size.height / 2f),
        color = if (active) Color(0xFF061626) else Color.White,
        textMeasurer = textMeasurer,
        fontSizeSp = 11f,
    )
}

private fun DrawScope.drawSmallCircleButton(
    center: Offset,
    radius: Float,
    active: Boolean,
    label: String,
    activeColor: Color,
    textMeasurer: TextMeasurer,
) {
    if (active) {
        drawCircle(
            color = activeColor.copy(alpha = 0.35f),
            radius = radius * 1.35f,
            center = center,
        )
    }
    drawCircle(
        color = if (active) activeColor else SurfaceElevated,
        radius = radius,
        center = center,
    )
    drawCircle(
        color = if (active) Color.White else activeColor.copy(alpha = 0.7f),
        radius = radius,
        center = center,
        style = Stroke(width = 2f),
    )
    drawCenteredText(
        text = label,
        center = center,
        color = if (active) Color(0xFF081220) else Color.White,
        textMeasurer = textMeasurer,
        fontSizeSp = 11f,
    )
}

private fun DrawScope.drawDpadCell(
    center: Offset,
    size: Float,
    active: Boolean,
    label: String,
    textMeasurer: TextMeasurer,
) {
    val half = size / 2f
    drawRoundRect(
        color = if (active) NeonCyan else SurfaceElevated,
        topLeft = Offset(center.x - half, center.y - half),
        size = Size(size, size),
        cornerRadius = CornerRadius(8f, 8f),
    )
    drawCenteredText(
        text = label,
        center = center,
        color = if (active) Color(0xFF061626) else Color.White,
        textMeasurer = textMeasurer,
        fontSizeSp = 10f,
    )
}

private fun DrawScope.drawStickSocket(
    center: Offset,
    radius: Float,
    stickX: Float,
    stickY: Float,
    clicked: Boolean,
    label: String,
    textMeasurer: TextMeasurer,
) {
    drawCircle(
        color = Color(0xFF0B1324),
        radius = radius,
        center = center,
    )
    drawCircle(
        color = if (clicked) NeonEmerald else Color(0xFF475569),
        radius = radius,
        center = center,
        style = Stroke(width = if (clicked) 3.5f else 2f),
    )
    val knobPos = Offset(
        x = center.x + stickX.coerceIn(-1f, 1f) * (radius * 0.58f),
        y = center.y + stickY.coerceIn(-1f, 1f) * (radius * 0.58f),
    )
    drawLine(
        color = NeonCyan.copy(alpha = 0.5f),
        start = center,
        end = knobPos,
        strokeWidth = 3f,
        cap = StrokeCap.Round,
    )
    drawCircle(
        color = if (clicked) NeonEmerald else NeonCyan,
        radius = radius * 0.45f,
        center = knobPos,
    )
    drawCenteredText(
        text = label,
        center = knobPos,
        color = Color(0xFF061626),
        textMeasurer = textMeasurer,
        fontSizeSp = 9f,
    )
}

private fun DrawScope.drawCenteredText(
    text: String,
    center: Offset,
    color: Color,
    textMeasurer: TextMeasurer,
    fontSizeSp: Float,
) {
    val result = textMeasurer.measure(
        text = text,
        style = TextStyle(
            color = color,
            fontSize = fontSizeSp.sp,
            fontWeight = FontWeight.Bold,
        ),
    )
    drawText(
        textLayoutResult = result,
        topLeft = Offset(
            x = center.x - result.size.width / 2f,
            y = center.y - result.size.height / 2f,
        ),
    )
}
