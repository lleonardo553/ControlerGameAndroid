package br.com.lleonardo553.controlergameandroid.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import br.com.lleonardo553.controlergameandroid.data.model.StickState
import br.com.lleonardo553.controlergameandroid.ui.theme.NeonAmber
import br.com.lleonardo553.controlergameandroid.ui.theme.NeonCyan
import br.com.lleonardo553.controlergameandroid.ui.theme.NeonEmerald
import br.com.lleonardo553.controlergameandroid.ui.theme.SurfaceCard

@Composable
fun StickVisualizerCanvas(
    stickState: StickState,
    deadzone: Float,
    trailPoints: List<Offset>,
    modifier: Modifier = Modifier,
) {
    Canvas(
        modifier = modifier.size(164.dp),
    ) {
        val radius = (size.minDimension / 2f) - 10f
        val center = Offset(size.width / 2f, size.height / 2f)

        // Fundo circular
        drawCircle(
            color = SurfaceCard,
            radius = radius,
            center = center,
        )

        // Anéis de referência (50% e 100%)
        drawCircle(
            color = Color(0xFF334155),
            radius = radius,
            center = center,
            style = Stroke(width = 2.5f),
        )
        drawCircle(
            color = Color(0xFF243047),
            radius = radius * 0.5f,
            center = center,
            style = Stroke(width = 1.5f),
        )

        // Eixos X e Y
        drawLine(
            color = Color(0xFF2E3C56),
            start = Offset(center.x - radius, center.y),
            end = Offset(center.x + radius, center.y),
            strokeWidth = 1.5f,
        )
        drawLine(
            color = Color(0xFF2E3C56),
            start = Offset(center.x, center.y - radius),
            end = Offset(center.x, center.y + radius),
            strokeWidth = 1.5f,
        )

        // Anel tracejado da Zona Morta (Deadzone)
        if (deadzone > 0.005f) {
            drawCircle(
                color = NeonAmber.copy(alpha = 0.75f),
                radius = (radius * deadzone.coerceIn(0f, 0.9f)),
                center = center,
                style = Stroke(
                    width = 2f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f),
                ),
            )
        }

        // Trilha de circularidade (se gravada)
        if (trailPoints.size >= 2) {
            for (i in 1 until trailPoints.size) {
                val p1 = trailPoints[i - 1]
                val p2 = trailPoints[i]
                drawLine(
                    color = NeonEmerald.copy(alpha = 0.55f),
                    start = Offset(center.x + p1.x * radius, center.y + p1.y * radius),
                    end = Offset(center.x + p2.x * radius, center.y + p2.y * radius),
                    strokeWidth = 2.5f,
                    cap = StrokeCap.Round,
                )
            }
        }

        // Posição Bruta (Raw) em cinza/âmbar discreto
        val rawPoint = Offset(
            x = center.x + stickState.rawX.coerceIn(-1f, 1f) * radius,
            y = center.y + stickState.rawY.coerceIn(-1f, 1f) * radius,
        )
        drawCircle(
            color = Color(0xFF94A3B8),
            radius = 5.5f,
            center = rawPoint,
        )

        // Vetor e ponto adaptado (Saída após deadzone e curva)
        val outPoint = Offset(
            x = center.x + stickState.processedX.coerceIn(-1f, 1f) * radius,
            y = center.y + stickState.processedY.coerceIn(-1f, 1f) * radius,
        )
        drawLine(
            color = NeonCyan.copy(alpha = 0.75f),
            start = center,
            end = outPoint,
            strokeWidth = 3.5f,
            cap = StrokeCap.Round,
        )
        drawCircle(
            color = if (stickState.inDeadzone) NeonAmber else NeonCyan,
            radius = 8.5f,
            center = outPoint,
        )
        drawCircle(
            color = Color.White,
            radius = 3.5f,
            center = outPoint,
        )
    }
}
