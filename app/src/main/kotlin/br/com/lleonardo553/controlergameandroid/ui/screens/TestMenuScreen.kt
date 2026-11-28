package br.com.lleonardo553.controlergameandroid.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Gamepad
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import br.com.lleonardo553.controlergameandroid.data.model.ConnectedControllerInfo
import br.com.lleonardo553.controlergameandroid.data.model.ControllerFamily
import br.com.lleonardo553.controlergameandroid.data.model.ControllerProfile
import br.com.lleonardo553.controlergameandroid.data.model.DriftAnalysis
import br.com.lleonardo553.controlergameandroid.data.model.LiveGamepadState
import br.com.lleonardo553.controlergameandroid.data.model.StickState
import br.com.lleonardo553.controlergameandroid.engine.VibrationTestPattern
import br.com.lleonardo553.controlergameandroid.ui.components.InteractiveControllerDiagram
import br.com.lleonardo553.controlergameandroid.ui.components.StickVisualizerCanvas
import br.com.lleonardo553.controlergameandroid.ui.theme.BorderSubtle
import br.com.lleonardo553.controlergameandroid.ui.theme.NeonAmber
import br.com.lleonardo553.controlergameandroid.ui.theme.NeonCyan
import br.com.lleonardo553.controlergameandroid.ui.theme.NeonEmerald
import br.com.lleonardo553.controlergameandroid.ui.theme.NeonRed
import br.com.lleonardo553.controlergameandroid.ui.theme.SurfaceCard
import br.com.lleonardo553.controlergameandroid.ui.theme.SurfaceElevated
import br.com.lleonardo553.controlergameandroid.ui.theme.TextSecondary
import java.util.Locale
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TestMenuScreen(
    primaryController: ConnectedControllerInfo?,
    activeProfile: ControllerProfile,
    liveState: LiveGamepadState,
    leftTrail: List<Offset>,
    rightTrail: List<Offset>,
    recordStickTrail: Boolean,
    driftAnalysis: DriftAnalysis,
    vibrationIntensityTest: Float,
    vibrationDurationMs: Long,
    allowPhoneFallback: Boolean,
    vibrationFeedback: String?,
    ds4UsbPresent: Boolean,
    ds4UsbPermissionGranted: Boolean,
    onClearEventHistory: () -> Unit,
    onSetRecordStickTrail: (Boolean) -> Unit,
    onClearStickTrails: () -> Unit,
    onStartDriftTest: () -> Unit,
    onApplyRecommendedDeadzones: () -> Unit,
    onSetVibrationIntensity: (Float) -> Unit,
    onSetVibrationDuration: (Long) -> Unit,
    onSetAllowPhoneFallback: (Boolean) -> Unit,
    onTriggerVibration: (VibrationTestPattern) -> Unit,
    onStopVibration: () -> Unit,
    onSelectLightbarColor: (Int, Int, Int) -> Unit,
    onRequestDs4UsbPermission: () -> Unit,
) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    val tabs = listOf("Botões", "Analógicos", "Vibração")

    Column(modifier = Modifier.fillMaxSize()) {
        PrimaryTabRow(
            selectedTabIndex = selectedTab,
            containerColor = SurfaceCard,
            contentColor = NeonCyan,
        ) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = {
                        Text(
                            text = title,
                            fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Medium,
                        )
                    },
                )
            }
        }

        when (selectedTab) {
            0 -> ButtonsTestTab(
                primaryController = primaryController,
                activeProfile = activeProfile,
                liveState = liveState,
                onClearEventHistory = onClearEventHistory,
            )
            1 -> AnalogSticksTestTab(
                activeProfile = activeProfile,
                liveState = liveState,
                leftTrail = leftTrail,
                rightTrail = rightTrail,
                recordStickTrail = recordStickTrail,
                driftAnalysis = driftAnalysis,
                onSetRecordStickTrail = onSetRecordStickTrail,
                onClearStickTrails = onClearStickTrails,
                onStartDriftTest = onStartDriftTest,
                onApplyRecommendedDeadzones = onApplyRecommendedDeadzones,
            )
            2 -> VibrationTestTab(
                primaryController = primaryController,
                activeProfile = activeProfile,
                vibrationIntensityTest = vibrationIntensityTest,
                vibrationDurationMs = vibrationDurationMs,
                allowPhoneFallback = allowPhoneFallback,
                vibrationFeedback = vibrationFeedback,
                ds4UsbPresent = ds4UsbPresent,
                ds4UsbPermissionGranted = ds4UsbPermissionGranted,
                onSetVibrationIntensity = onSetVibrationIntensity,
                onSetVibrationDuration = onSetVibrationDuration,
                onSetAllowPhoneFallback = onSetAllowPhoneFallback,
                onTriggerVibration = onTriggerVibration,
                onStopVibration = onStopVibration,
                onSelectLightbarColor = onSelectLightbarColor,
                onRequestDs4UsbPermission = onRequestDs4UsbPermission,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ButtonsTestTab(
    primaryController: ConnectedControllerInfo?,
    activeProfile: ControllerProfile,
    liveState: LiveGamepadState,
    onClearEventHistory: () -> Unit,
) {
    val lightbarColor = Color(
        red = activeProfile.lightbarRed.coerceIn(0, 255),
        green = activeProfile.lightbarGreen.coerceIn(0, 255),
        blue = activeProfile.lightbarBlue.coerceIn(0, 255),
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, BorderSubtle),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Gamepad, contentDescription = null, tint = NeonCyan)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Mapa Visual em Tempo Real",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    Text(
                        text = "Aperte qualquer botão, gatilho ou direcional no controle para testar.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    InteractiveControllerDiagram(
                        liveState = liveState,
                        family = primaryController?.family ?: ControllerFamily.DUALSHOCK_4,
                        lightbarColor = lightbarColor,
                    )
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, BorderSubtle),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "Botões Pressionados Agora (${liveState.pressedButtons.size})",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    if (liveState.pressedButtons.isEmpty()) {
                        Text(
                            text = "Nenhum botão pressionado no momento.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                        )
                    } else {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            liveState.pressedButtons.forEach { btn ->
                                Surface(
                                    color = NeonCyan.copy(alpha = 0.2f),
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, NeonCyan),
                                ) {
                                    Text(
                                        text = "${btn.psSymbol}  ${btn.labelPtBr}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = NeonCyan,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    )
                                }
                            }
                        }
                    }

                    if (liveState.lastRawKeyName != null) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Último sinal Android: ${liveState.lastRawKeyName} (código ${liveState.lastRawKeyCode})",
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = FontFamily.Monospace,
                            color = TextSecondary,
                        )
                    }
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, BorderSubtle),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = "Histórico Recente & Adaptação",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f),
                        )
                        TextButton(onClick = onClearEventHistory) {
                            Icon(Icons.Rounded.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Limpar")
                        }
                    }

                    if (liveState.eventHistory.isEmpty()) {
                        Text(
                            text = "Pressione botões no controle para conferir o código físico e a saída adaptada pelo perfil \"${activeProfile.name}\".",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            liveState.eventHistory.forEach { item ->
                                Surface(
                                    color = SurfaceElevated,
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Text(
                                            text = item.buttonName,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Bold,
                                        )
                                        Text(
                                            text = "Saída do perfil: ${item.mappedActionLabel}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = NeonEmerald,
                                        )
                                        Text(
                                            text = "${item.keyCodeName}  •  ScanCode: ${item.scanCode}",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontFamily = FontFamily.Monospace,
                                            color = TextSecondary,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AnalogSticksTestTab(
    activeProfile: ControllerProfile,
    liveState: LiveGamepadState,
    leftTrail: List<Offset>,
    rightTrail: List<Offset>,
    recordStickTrail: Boolean,
    driftAnalysis: DriftAnalysis,
    onSetRecordStickTrail: (Boolean) -> Unit,
    onClearStickTrails: () -> Unit,
    onStartDriftTest: () -> Unit,
    onApplyRecommendedDeadzones: () -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, BorderSubtle),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "Analógicos Esquerdo (LS) e Direito (RS)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "Ponto cinza = sinal bruto | Ponto azul = após Zona Morta e Curva (${activeProfile.responseCurve.labelPtBr}) | Anel amarelo = Zona Morta",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        StickColumn(
                            title = "Esquerdo (LS)",
                            stickState = liveState.leftStick,
                            deadzone = activeProfile.leftDeadzone,
                            trail = leftTrail,
                        )
                        StickColumn(
                            title = "Direito (RS)",
                            stickState = liveState.rightStick,
                            deadzone = activeProfile.rightDeadzone,
                            trail = rightTrail,
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = "Desenhar trilha de circularidade",
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.weight(1f),
                        )
                        Switch(
                            checked = recordStickTrail,
                            onCheckedChange = onSetRecordStickTrail,
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        OutlinedButton(onClick = onClearStickTrails) {
                            Text("Limpar")
                        }
                    }
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, BorderSubtle),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Speed, contentDescription = null, tint = NeonCyan)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Gatilhos Analógicos (L2 / R2)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    TriggerProgressRow(
                        label = "Gatilho Esquerdo (L2 / LT)",
                        value = liveState.leftTriggerRaw,
                        active = liveState.leftTriggerActive,
                    )
                    TriggerProgressRow(
                        label = "Gatilho Direito (R2 / RT)",
                        value = liveState.rightTriggerRaw,
                        active = liveState.rightTriggerActive,
                    )
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, BorderSubtle),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.BugReport, contentDescription = null, tint = NeonAmber)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Diagnóstico Automático de Drift",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    Text(
                        text = driftAnalysis.summaryPtBr,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (driftAnalysis.isMeasuring) NeonAmber else TextSecondary,
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Button(
                            onClick = onStartDriftTest,
                            enabled = !driftAnalysis.isMeasuring,
                            modifier = Modifier.weight(1f),
                        ) {
                            Text(if (driftAnalysis.isMeasuring) "Medindo (3s)..." else "Iniciar Teste de Drift")
                        }
                        if (driftAnalysis.completed) {
                            FilledTonalButton(onClick = onApplyRecommendedDeadzones) {
                                Text("Aplicar Zona Morta")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StickColumn(
    title: String,
    stickState: StickState,
    deadzone: Float,
    trail: List<Offset>,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
        )
        Spacer(modifier = Modifier.height(6.dp))
        StickVisualizerCanvas(
            stickState = stickState,
            deadzone = deadzone,
            trailPoints = trail,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Bruto: ${formatAxis(stickState.rawX)}, ${formatAxis(stickState.rawY)}",
            style = MaterialTheme.typography.labelSmall,
            fontFamily = FontFamily.Monospace,
            color = TextSecondary,
        )
        Text(
            text = "Saída: ${formatAxis(stickState.processedX)}, ${formatAxis(stickState.processedY)}",
            style = MaterialTheme.typography.labelSmall,
            fontFamily = FontFamily.Monospace,
            color = NeonCyan,
        )
        Text(
            text = "Força: ${(stickState.magnitudeProcessed * 100).roundToInt()}%  •  ${stickState.angleDegrees.roundToInt()}°",
            style = MaterialTheme.typography.labelSmall,
            color = if (stickState.inDeadzone) NeonAmber else NeonEmerald,
        )
    }
}

@Composable
private fun TriggerProgressRow(
    label: String,
    value: Float,
    active: Boolean,
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = "${(value * 100).roundToInt()}% ${if (active) "• DISPARADO" else ""}",
                style = MaterialTheme.typography.labelMedium,
                color = if (active) NeonEmerald else NeonCyan,
                fontWeight = FontWeight.Bold,
            )
        }
        LinearProgressIndicator(
            progress = { value.coerceIn(0f, 1f) },
            color = if (active) NeonEmerald else NeonCyan,
            trackColor = SurfaceElevated,
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(RoundedCornerShape(6.dp)),
        )
    }
}

@Composable
private fun VibrationTestTab(
    primaryController: ConnectedControllerInfo?,
    activeProfile: ControllerProfile,
    vibrationIntensityTest: Float,
    vibrationDurationMs: Long,
    allowPhoneFallback: Boolean,
    vibrationFeedback: String?,
    ds4UsbPresent: Boolean,
    ds4UsbPermissionGranted: Boolean,
    onSetVibrationIntensity: (Float) -> Unit,
    onSetVibrationDuration: (Long) -> Unit,
    onSetAllowPhoneFallback: (Boolean) -> Unit,
    onTriggerVibration: (VibrationTestPattern) -> Unit,
    onStopVibration: () -> Unit,
    onSelectLightbarColor: (Int, Int, Int) -> Unit,
    onRequestDs4UsbPermission: () -> Unit,
) {
    val supported = primaryController?.vibration?.supported == true || ds4UsbPermissionGranted

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(
                    1.dp,
                    if (supported) NeonEmerald.copy(alpha = 0.6f) else NeonAmber.copy(alpha = 0.5f),
                ),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (supported) Icons.Rounded.CheckCircle else Icons.Rounded.Warning,
                            contentDescription = null,
                            tint = if (supported) NeonEmerald else NeonAmber,
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (supported) {
                                "Vibração do Controle Detectada"
                            } else if (primaryController == null) {
                                "Nenhum Controle Conectado"
                            } else {
                                "Vibração Não Detectada no Controle"
                            },
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    Text(
                        text = primaryController?.vibration?.summaryPtBr
                            ?: "Conecte um controle para verificar automaticamente se ele possui motores de vibração.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                    )
                    if (ds4UsbPresent && !ds4UsbPermissionGranted) {
                        FilledTonalButton(
                            onClick = onRequestDs4UsbPermission,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text("Autorizar USB Direto DualShock 4 (Ativa Rumble Duplo + LED)")
                        }
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = "Simular no motor do celular se controle não vibrar",
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.weight(1f),
                        )
                        Switch(
                            checked = allowPhoneFallback,
                            onCheckedChange = onSetAllowPhoneFallback,
                        )
                    }
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, BorderSubtle),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Vibration, contentDescription = null, tint = NeonCyan)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Testar Motores e Padrões",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                        )
                    }

                    Text(
                        text = "Intensidade do teste: ${(vibrationIntensityTest * 100).roundToInt()}%",
                        style = MaterialTheme.typography.bodySmall,
                    )
                    Slider(
                        value = vibrationIntensityTest,
                        onValueChange = onSetVibrationIntensity,
                        valueRange = 0.1f..1.0f,
                    )

                    Text(
                        text = "Duração do pulso: ${vibrationDurationMs} ms",
                        style = MaterialTheme.typography.bodySmall,
                    )
                    Slider(
                        value = vibrationDurationMs.toFloat(),
                        onValueChange = { onSetVibrationDuration(it.toLong()) },
                        valueRange = 150f..2000f,
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Button(
                            onClick = { onTriggerVibration(VibrationTestPattern.LEFT_STRONG) },
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Motor Esq.")
                        }
                        Button(
                            onClick = { onTriggerVibration(VibrationTestPattern.RIGHT_WEAK) },
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Motor Dir.")
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        FilledTonalButton(
                            onClick = { onTriggerVibration(VibrationTestPattern.BOTH_CONTINUOUS) },
                            modifier = Modifier.weight(1f),
                        ) {
                            Text("Ambos (Forte)")
                        }
                        FilledTonalButton(
                            onClick = { onTriggerVibration(VibrationTestPattern.DOUBLE_PULSE) },
                            modifier = Modifier.weight(1f),
                        ) {
                            Text("Pulso Duplo")
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        FilledTonalButton(
                            onClick = { onTriggerVibration(VibrationTestPattern.HEARTBEAT) },
                            modifier = Modifier.weight(1f),
                        ) {
                            Text("Batimento")
                        }
                        Button(
                            onClick = onStopVibration,
                            colors = ButtonDefaults.buttonColors(containerColor = NeonRed, contentColor = Color(0xFF2B0505)),
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(Icons.Rounded.Stop, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Parar Tudo", fontWeight = FontWeight.Bold)
                        }
                    }

                    if (!vibrationFeedback.isNullOrBlank()) {
                        Surface(
                            color = SurfaceElevated,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = vibrationFeedback,
                                style = MaterialTheme.typography.bodySmall,
                                color = NeonCyan,
                                modifier = Modifier.padding(10.dp),
                            )
                        }
                    }
                }
            }
        }

        item {
            LightbarTestCard(
                activeProfile = activeProfile,
                ds4UsbPermissionGranted = ds4UsbPermissionGranted,
                onSelectLightbarColor = onSelectLightbarColor,
            )
        }
    }
}

@Composable
private fun LightbarTestCard(
    activeProfile: ControllerProfile,
    ds4UsbPermissionGranted: Boolean,
    onSelectLightbarColor: (Int, Int, Int) -> Unit,
) {
    val swatches = listOf(
        Triple("Azul PS4", Color(0xFF0066FF), Triple(0, 102, 255)),
        Triple("Verde Xbox", Color(0xFF10B946), Triple(16, 185, 70)),
        Triple("Vermelho", Color(0xFFEF4444), Triple(239, 68, 68)),
        Triple("Roxo Neon", Color(0xFFA855F7), Triple(168, 85, 247)),
        Triple("Ciano", Color(0xFF38BDF8), Triple(56, 189, 248)),
        Triple("Branco", Color(0xFFFFFFFF), Triple(255, 255, 255)),
        Triple("Desligado", Color(0xFF0F172A), Triple(0, 0, 0)),
    )

    Card(
        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, BorderSubtle),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Lightbulb, contentDescription = null, tint = NeonCyan)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Barra de Luz RGB (DualShock 4 USB)",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                )
            }
            Text(
                text = if (ds4UsbPermissionGranted) {
                    "Conectado e autorizado! Toque em uma cor para atualizar o LED do PS4 em tempo real."
                } else {
                    "Escolha a cor do perfil (aplicada instantaneamente quando o PS4 estiver conectado via USB OTG)."
                },
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                swatches.forEach { (_, color, rgb) ->
                    val isSelected = activeProfile.lightbarRed == rgb.first &&
                        activeProfile.lightbarGreen == rgb.second &&
                        activeProfile.lightbarBlue == rgb.third
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(color)
                            .border(
                                width = if (isSelected) 3.dp else 1.dp,
                                color = if (isSelected) NeonCyan else Color(0xFF64748B),
                                shape = CircleShape,
                            )
                            .clickable {
                                onSelectLightbarColor(rgb.first, rgb.second, rgb.third)
                            },
                    )
                }
            }
        }
    }
}

private fun formatAxis(value: Float): String {
    val sign = if (value >= 0f) "+" else "-"
    return "$sign${String.format(Locale.US, "%.2f", kotlin.math.abs(value))}"
}
