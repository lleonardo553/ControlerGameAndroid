package br.com.lleonardo553.controlergameandroid.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Gamepad
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import br.com.lleonardo553.controlergameandroid.data.model.ButtonMapping
import br.com.lleonardo553.controlergameandroid.data.model.ControllerProfile
import br.com.lleonardo553.controlergameandroid.data.model.GamepadButton
import br.com.lleonardo553.controlergameandroid.data.model.MappingActionType
import br.com.lleonardo553.controlergameandroid.data.model.ResponseCurve
import br.com.lleonardo553.controlergameandroid.engine.InputProcessor
import br.com.lleonardo553.controlergameandroid.ui.theme.BorderSubtle
import br.com.lleonardo553.controlergameandroid.ui.theme.NeonAmber
import br.com.lleonardo553.controlergameandroid.ui.theme.NeonCyan
import br.com.lleonardo553.controlergameandroid.ui.theme.NeonEmerald
import br.com.lleonardo553.controlergameandroid.ui.theme.NeonRed
import br.com.lleonardo553.controlergameandroid.ui.theme.SurfaceCard
import br.com.lleonardo553.controlergameandroid.ui.theme.SurfaceElevated
import br.com.lleonardo553.controlergameandroid.ui.theme.TextSecondary
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ConfigScreen(
    profiles: List<ControllerProfile>,
    activeProfile: ControllerProfile,
    capturingButtonActive: Boolean,
    capturedButtonForEdit: GamepadButton?,
    onSelectProfile: (String) -> Unit,
    onCreateProfile: (String) -> Unit,
    onDeleteProfile: (String) -> Unit,
    onResetProfiles: () -> Unit,
    onUpdateProfile: ((ControllerProfile) -> ControllerProfile) -> Unit,
    onUpdateButtonMapping: (ButtonMapping) -> Unit,
    onStartCaptureButton: () -> Unit,
    onCancelCaptureButton: () -> Unit,
    onClearCapturedButtonSelection: () -> Unit,
    onExportJson: () -> String,
    onImportJson: (String) -> Boolean,
) {
    var editingButton by remember { mutableStateOf<GamepadButton?>(null) }
    var showNewProfileDialog by remember { mutableStateOf(false) }
    var showJsonDialog by remember { mutableStateOf(false) }
    var showResetConfirm by remember { mutableStateOf(false) }

    if (capturedButtonForEdit != null && editingButton == null) {
        editingButton = capturedButtonForEdit
        onClearCapturedButtonSelection()
    }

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
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Tune, contentDescription = null, tint = NeonCyan)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Perfil em Edição: ${activeProfile.name}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f),
                        )
                        if (!activeProfile.isPreset) {
                            IconButton(onClick = { onDeleteProfile(activeProfile.id) }) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Excluir perfil", tint = NeonRed)
                            }
                        }
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        profiles.forEach { profile ->
                            FilterChip(
                                selected = profile.id == activeProfile.id,
                                onClick = { onSelectProfile(profile.id) },
                                label = { Text(profile.name) },
                            )
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        FilledTonalButton(
                            onClick = { showNewProfileDialog = true },
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Novo")
                        }
                        OutlinedButton(
                            onClick = { showJsonDialog = true },
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Backup")
                        }
                        OutlinedButton(
                            onClick = { showResetConfirm = true },
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(Icons.Rounded.Restore, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Padrão")
                        }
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
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "Ajustes Fáceis de Analógicos, Gatilhos e Vibração",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                    )

                    SliderSettingRow(
                        label = "Zona Morta — Analógico Esquerdo",
                        valueText = "${(activeProfile.leftDeadzone * 100).roundToInt()}%",
                        value = activeProfile.leftDeadzone,
                        range = 0f..0.40f,
                        onValueChange = { v -> onUpdateProfile { it.copy(leftDeadzone = v) } },
                    )

                    SliderSettingRow(
                        label = "Zona Morta — Analógico Direito",
                        valueText = "${(activeProfile.rightDeadzone * 100).roundToInt()}%",
                        value = activeProfile.rightDeadzone,
                        range = 0f..0.40f,
                        onValueChange = { v -> onUpdateProfile { it.copy(rightDeadzone = v) } },
                    )

                    SliderSettingRow(
                        label = "Sensibilidade dos Analógicos",
                        valueText = "${(activeProfile.sensitivity * 100).roundToInt()}%",
                        value = activeProfile.sensitivity,
                        range = 0.5f..2.0f,
                        onValueChange = { v -> onUpdateProfile { it.copy(sensitivity = v) } },
                    )

                    Text(
                        text = "Curva de Resposta",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        ResponseCurve.entries.forEach { curve ->
                            FilterChip(
                                selected = activeProfile.responseCurve == curve,
                                onClick = { onUpdateProfile { it.copy(responseCurve = curve) } },
                                label = { Text(curve.labelPtBr) },
                            )
                        }
                    }
                    Text(
                        text = activeProfile.responseCurve.descriptionPtBr,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                    )

                    SwitchSettingRow(
                        label = "Corrigir ✕ e ○ (estilo Xbox em jogos Android)",
                        checked = activeProfile.swapCrossCircleForPs4,
                        onCheckedChange = { c -> onUpdateProfile { it.copy(swapCrossCircleForPs4 = c) } },
                    )
                    SwitchSettingRow(
                        label = "Inverter Eixo Y do Analógico Esquerdo",
                        checked = activeProfile.invertLeftY,
                        onCheckedChange = { c -> onUpdateProfile { it.copy(invertLeftY = c) } },
                    )
                    SwitchSettingRow(
                        label = "Inverter Eixo Y do Analógico Direito (Mira)",
                        checked = activeProfile.invertRightY,
                        onCheckedChange = { c -> onUpdateProfile { it.copy(invertRightY = c) } },
                    )
                    SwitchSettingRow(
                        label = "Gatilho Rápido L2/R2 (Hair-Trigger)",
                        checked = activeProfile.hairTriggerEnabled,
                        onCheckedChange = { c -> onUpdateProfile { it.copy(hairTriggerEnabled = c) } },
                    )

                    if (activeProfile.hairTriggerEnabled) {
                        SliderSettingRow(
                            label = "Ponto de disparo L2/R2",
                            valueText = "${(activeProfile.triggerThreshold * 100).roundToInt()}%",
                            value = activeProfile.triggerThreshold,
                            range = 0.05f..0.80f,
                            onValueChange = { v -> onUpdateProfile { it.copy(triggerThreshold = v) } },
                        )
                    }

                    SliderSettingRow(
                        label = "Força Global da Vibração",
                        valueText = "${(activeProfile.vibrationIntensity * 100).roundToInt()}%",
                        value = activeProfile.vibrationIntensity,
                        range = 0f..1.0f,
                        onValueChange = { v -> onUpdateProfile { it.copy(vibrationIntensity = v) } },
                    )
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
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "Remapeamento de Botões",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "Toque em qualquer botão abaixo ou capture apertando direto no controle.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                    )
                    Button(
                        onClick = onStartCaptureButton,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Icon(Icons.Rounded.Gamepad, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Capturar Botão Pressionando no Controle")
                    }
                    Surface(
                        color = SurfaceElevated,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = "Nota Android (sem root): ações do sistema (Voltar/Início/Recentes/Print), mídia, volume e toques na tela (Overlay) funcionam em qualquer app quando o Adaptador de Acessibilidade está ativo.",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                            modifier = Modifier.padding(10.dp),
                        )
                    }
                }
            }
        }

        items(GamepadButton.entries, key = { it.name }) { button ->
            val resolved = InputProcessor.resolveMapping(button, activeProfile)
            val isCustomized = resolved.actionType != MappingActionType.DEFAULT
            Card(
                colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(
                    1.dp,
                    if (isCustomized) NeonCyan.copy(alpha = 0.55f) else BorderSubtle,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { editingButton = button },
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                ) {
                    Surface(
                        color = SurfaceElevated,
                        shape = RoundedCornerShape(8.dp),
                    ) {
                        Text(
                            text = button.psSymbol,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = NeonCyan,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = button.labelPtBr,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = resolved.describePtBr(),
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isCustomized) NeonEmerald else TextSecondary,
                        )
                    }
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = "Editar",
                        tint = NeonCyan,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
    }

    if (capturingButtonActive) {
        AlertDialog(
            onDismissRequest = onCancelCaptureButton,
            title = { Text("Aguardando Botão...") },
            text = {
                Text(
                    "Aperte agora no controle físico (PS4, Xbox ou gamepad) o botão que você deseja configurar.",
                    color = NeonAmber,
                )
            },
            confirmButton = {
                TextButton(onClick = onCancelCaptureButton) {
                    Text("Cancelar")
                }
            },
        )
    }

    editingButton?.let { button ->
        val currentMapping = InputProcessor.resolveMapping(button, activeProfile)
        ButtonMappingDialog(
            button = button,
            currentMapping = currentMapping,
            onDismiss = { editingButton = null },
            onSave = { newMapping ->
                onUpdateButtonMapping(newMapping)
                editingButton = null
            },
        )
    }

    if (showNewProfileDialog) {
        NewProfileDialog(
            onDismiss = { showNewProfileDialog = false },
            onCreate = { name ->
                onCreateProfile(name)
                showNewProfileDialog = false
            },
        )
    }

    if (showJsonDialog) {
        ProfileJsonDialog(
            exportedJson = onExportJson(),
            onDismiss = { showJsonDialog = false },
            onImport = { raw ->
                val ok = onImportJson(raw)
                if (ok) showJsonDialog = false
                ok
            },
        )
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text("Restaurar Perfis Padrão?") },
            text = { Text("Isso restaurará os 5 perfis predefinidos estilo DS4Windows e removerá perfis personalizados.") },
            confirmButton = {
                Button(onClick = {
                    onResetProfiles()
                    showResetConfirm = false
                }) {
                    Text("Restaurar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) {
                    Text("Cancelar")
                }
            },
        )
    }
}

@Composable
private fun SliderSettingRow(
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
) {
    Column {
        Row(modifier = Modifier.fillMaxWidth()) {
            Text(text = label, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
            Text(text = valueText, style = MaterialTheme.typography.labelMedium, color = NeonCyan, fontWeight = FontWeight.Bold)
        }
        Slider(value = value, onValueChange = onValueChange, valueRange = range)
    }
}

@Composable
private fun SwitchSettingRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(text = label, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun ButtonMappingDialog(
    button: GamepadButton,
    currentMapping: ButtonMapping,
    onDismiss: () -> Unit,
    onSave: (ButtonMapping) -> Unit,
) {
    var selectedAction by remember { mutableStateOf(currentMapping.actionType) }
    var targetButton by remember { mutableStateOf(currentMapping.targetButton ?: GamepadButton.SOUTH) }
    var touchX by remember { mutableFloatStateOf(currentMapping.touchXPercent) }
    var touchY by remember { mutableFloatStateOf(currentMapping.touchYPercent) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Configurar ${button.labelPtBr}") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                MappingActionType.entries.forEach { action ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedAction = action }
                            .padding(vertical = 2.dp),
                    ) {
                        RadioButton(
                            selected = selectedAction == action,
                            onClick = { selectedAction = action },
                        )
                        Text(text = action.labelPtBr, style = MaterialTheme.typography.bodySmall)
                    }
                }

                if (selectedAction == MappingActionType.SWAP_BUTTON) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Escolher botão de saída:", style = MaterialTheme.typography.labelLarge, color = NeonCyan)
                    GamepadButton.entries.forEach { candidate ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { targetButton = candidate },
                        ) {
                            RadioButton(
                                selected = targetButton == candidate,
                                onClick = { targetButton = candidate },
                            )
                            Text(candidate.labelPtBr, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }

                if (selectedAction == MappingActionType.TOUCH_POINT) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Posição do Toque na Tela (ou arraste no Editor Flutuante):",
                        style = MaterialTheme.typography.labelMedium,
                        color = NeonCyan,
                    )
                    Text("Horizontal (X): ${(touchX * 100).roundToInt()}%", style = MaterialTheme.typography.bodySmall)
                    Slider(value = touchX, onValueChange = { touchX = it }, valueRange = 0.05f..0.95f)
                    Text("Vertical (Y): ${(touchY * 100).roundToInt()}%", style = MaterialTheme.typography.bodySmall)
                    Slider(value = touchY, onValueChange = { touchY = it }, valueRange = 0.05f..0.95f)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        ButtonMapping(
                            sourceButton = button,
                            actionType = selectedAction,
                            targetButton = if (selectedAction == MappingActionType.SWAP_BUTTON) targetButton else null,
                            touchXPercent = touchX,
                            touchYPercent = touchY,
                        ),
                    )
                },
            ) {
                Text("Salvar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        },
    )
}

@Composable
private fun NewProfileDialog(
    onDismiss: () -> Unit,
    onCreate: (String) -> Unit,
) {
    var name by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Novo Perfil Personalizado") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("O novo perfil copiará as configurações atuais para você personalizar livremente.")
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nome do Perfil (ex: COD Mobile, Rocket League)") },
                    singleLine = true,
                )
            }
        },
        confirmButton = {
            Button(onClick = { onCreate(name) }) {
                Text("Criar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        },
    )
}

@Composable
private fun ProfileJsonDialog(
    exportedJson: String,
    onDismiss: () -> Unit,
    onImport: (String) -> Boolean,
) {
    var jsonInput by remember { mutableStateOf(exportedJson) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Exportar / Importar Perfil (JSON)") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Copie o JSON abaixo para salvar backup ou cole outro JSON válido para importar.",
                    style = MaterialTheme.typography.bodySmall,
                )
                OutlinedTextField(
                    value = jsonInput,
                    onValueChange = {
                        jsonInput = it
                        errorMsg = null
                    },
                    maxLines = 8,
                    modifier = Modifier.fillMaxWidth(),
                )
                if (errorMsg != null) {
                    Text(errorMsg!!, color = NeonRed, style = MaterialTheme.typography.labelSmall)
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                if (!onImport(jsonInput)) {
                    errorMsg = "JSON inválido. Verifique a estrutura do perfil."
                }
            }) {
                Text("Importar como Novo")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Fechar")
            }
        },
    )
}
