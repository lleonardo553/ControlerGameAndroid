package br.com.lleonardo553.controlergameandroid.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Gamepad
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Usb
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import br.com.lleonardo553.controlergameandroid.data.model.ConnectedControllerInfo
import br.com.lleonardo553.controlergameandroid.data.model.ConnectionType
import br.com.lleonardo553.controlergameandroid.data.model.ControllerProfile
import br.com.lleonardo553.controlergameandroid.ui.theme.BorderSubtle
import br.com.lleonardo553.controlergameandroid.ui.theme.NeonAmber
import br.com.lleonardo553.controlergameandroid.ui.theme.NeonCyan
import br.com.lleonardo553.controlergameandroid.ui.theme.NeonEmerald
import br.com.lleonardo553.controlergameandroid.ui.theme.SurfaceCard
import br.com.lleonardo553.controlergameandroid.ui.theme.SurfaceElevated
import br.com.lleonardo553.controlergameandroid.ui.theme.TextSecondary

@Composable
fun HomeScreen(
    controllers: List<ConnectedControllerInfo>,
    profiles: List<ControllerProfile>,
    activeProfile: ControllerProfile,
    ds4UsbPresent: Boolean,
    ds4UsbPermissionGranted: Boolean,
    isAccessibilityEnabled: Boolean,
    isAdapterActive: Boolean,
    isOverlayEditorVisible: Boolean,
    lastGlobalActionMessage: String?,
    onRefreshControllers: () -> Unit,
    onRequestDs4UsbPermission: () -> Unit,
    onOpenTestMenu: () -> Unit,
    onSelectProfile: (String) -> Unit,
    onToggleAdapterActive: (Boolean) -> Unit,
    onOpenAccessibilitySettings: () -> Unit,
    onToggleOverlayEditor: () -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            ControllerStatusCard(
                controllers = controllers,
                ds4UsbPresent = ds4UsbPresent,
                ds4UsbPermissionGranted = ds4UsbPermissionGranted,
                onRefresh = onRefreshControllers,
                onRequestDs4UsbPermission = onRequestDs4UsbPermission,
                onOpenTestMenu = onOpenTestMenu,
            )
        }

        item {
            AdapterServiceCard(
                isAccessibilityEnabled = isAccessibilityEnabled,
                isAdapterActive = isAdapterActive,
                isOverlayEditorVisible = isOverlayEditorVisible,
                lastGlobalActionMessage = lastGlobalActionMessage,
                onToggleAdapterActive = onToggleAdapterActive,
                onOpenAccessibilitySettings = onOpenAccessibilitySettings,
                onToggleOverlayEditor = onToggleOverlayEditor,
            )
        }

        item {
            Text(
                text = "Perfis Rápidos (Estilo DS4Windows)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "Escolha com 1 toque como o controle deve se comportar:",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
            )
        }

        items(profiles, key = { it.id }) { profile ->
            val selected = profile.id == activeProfile.id
            ProfileQuickCard(
                profile = profile,
                selected = selected,
                onClick = { onSelectProfile(profile.id) },
            )
        }

        item {
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun ControllerStatusCard(
    controllers: List<ConnectedControllerInfo>,
    ds4UsbPresent: Boolean,
    ds4UsbPermissionGranted: Boolean,
    onRefresh: () -> Unit,
    onRequestDs4UsbPermission: () -> Unit,
    onOpenTestMenu: () -> Unit,
) {
    val primary = controllers.firstOrNull()

    Card(
        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(
            width = 1.dp,
            color = if (primary != null) NeonCyan.copy(alpha = 0.55f) else BorderSubtle,
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(
                    imageVector = Icons.Rounded.SportsEsports,
                    contentDescription = null,
                    tint = if (primary != null) NeonCyan else TextSecondary,
                    modifier = Modifier.size(30.dp),
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (primary != null) primary.family.displayName else "Nenhum controle conectado",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = if (primary != null) primary.name else "Conecte via Bluetooth ou cabo USB OTG",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                    )
                }
                IconButton(onClick = onRefresh) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "Atualizar controles",
                        tint = NeonCyan,
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (primary != null) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    StatusBadge(
                        icon = if (primary.connectionType == ConnectionType.USB) Icons.Rounded.Usb else Icons.Rounded.Bluetooth,
                        label = primary.connectionType.labelPtBr,
                        tint = NeonCyan,
                    )
                    if (primary.battery.isPresent && primary.battery.percentage != null) {
                        StatusBadge(
                            icon = Icons.Rounded.BatteryStd,
                            label = "${primary.battery.percentage}%",
                            tint = NeonEmerald,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = if (primary.vibration.supported) Icons.Rounded.Vibration else Icons.Rounded.Warning,
                        contentDescription = null,
                        tint = if (primary.vibration.supported) NeonEmerald else NeonAmber,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = if (primary.vibration.supported) {
                            "Vibração detectada (${primary.vibration.motorCount} motor${if (primary.vibration.motorCount > 1) "es" else ""})"
                        } else {
                            "Sem motor de vibração reportado pelo Android"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = if (primary.vibration.supported) NeonEmerald else NeonAmber,
                    )
                }

                Text(
                    text = "${primary.vidPidFormatted}  •  ${controllers.size} dispositivo(s) ativo(s)",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                    modifier = Modifier.padding(top = 4.dp),
                )

                if (ds4UsbPresent && !ds4UsbPermissionGranted) {
                    Spacer(modifier = Modifier.height(10.dp))
                    FilledTonalButton(
                        onClick = onRequestDs4UsbPermission,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Icon(Icons.Rounded.Lightbulb, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Liberar USB Direto PS4 (LED RGB e Vibração Dupla)")
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = onOpenTestMenu,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(Icons.Rounded.Gamepad, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Abrir Menu de Testes (Botões, Analógicos e Vibração)")
                }
            } else {
                Surface(
                    color = SurfaceElevated,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = "Como conectar rápido:",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = NeonCyan,
                        )
                        Text(
                            text = "• PS4 (DualShock 4): Segure os botões SHARE + PS por 3 segundos até a barra de luz piscar rápido e pareie no Bluetooth do celular.",
                            style = MaterialTheme.typography.bodySmall,
                        )
                        Text(
                            text = "• Xbox / Genérico: Ligue o modo pareamento ou conecte usando um adaptador USB OTG.",
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedButton(
                    onClick = onOpenTestMenu,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Abrir Menu de Testes Mesmo Assim")
                }
            }
        }
    }
}

@Composable
private fun StatusBadge(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    tint: Color,
) {
    Surface(
        color = tint.copy(alpha = 0.14f),
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, tint.copy(alpha = 0.4f)),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(14.dp),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = tint,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

@Composable
private fun AdapterServiceCard(
    isAccessibilityEnabled: Boolean,
    isAdapterActive: Boolean,
    isOverlayEditorVisible: Boolean,
    lastGlobalActionMessage: String?,
    onToggleAdapterActive: (Boolean) -> Unit,
    onOpenAccessibilitySettings: () -> Unit,
    onToggleOverlayEditor: () -> Unit,
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, BorderSubtle),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(
                    imageVector = Icons.Rounded.AccessibilityNew,
                    contentDescription = null,
                    tint = if (isAccessibilityEnabled) NeonEmerald else NeonAmber,
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Adaptador Global (Sem Root)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = if (isAccessibilityEnabled) {
                            "Serviço de acessibilidade conectado"
                        } else {
                            "Ative para mapear botões para toques na tela e atalhos"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isAccessibilityEnabled) NeonEmerald else TextSecondary,
                    )
                }
                if (isAccessibilityEnabled) {
                    Switch(
                        checked = isAdapterActive,
                        onCheckedChange = onToggleAdapterActive,
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (!isAccessibilityEnabled) {
                Button(
                    onClick = onOpenAccessibilitySettings,
                    colors = ButtonDefaults.buttonColors(containerColor = NeonAmber, contentColor = Color(0xFF1F1600)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Ativar nas Configurações de Acessibilidade", fontWeight = FontWeight.Bold)
                }
            } else {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    FilledTonalButton(
                        onClick = onToggleOverlayEditor,
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(Icons.Rounded.TouchApp, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isOverlayEditorVisible) "Fechar Alvos na Tela" else "Posicionar Toques (Overlay)")
                    }
                }
                if (!lastGlobalActionMessage.isNullOrBlank()) {
                    Text(
                        text = "Última ação global: $lastGlobalActionMessage",
                        style = MaterialTheme.typography.labelSmall,
                        color = NeonCyan,
                        modifier = Modifier.padding(top = 6.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun ProfileQuickCard(
    profile: ControllerProfile,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (selected) Color(0xFF112A45) else SurfaceCard,
        ),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) NeonCyan else BorderSubtle,
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(14.dp),
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = profile.name,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (selected) NeonCyan else MaterialTheme.colorScheme.onSurface,
                    )
                    if (selected) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = "Ativo",
                            tint = NeonCyan,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = profile.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    AssistChip(
                        onClick = onClick,
                        label = {
                            Text(
                                text = "Zona Morta ${(profile.leftDeadzone * 100).toInt()}%",
                                style = MaterialTheme.typography.labelSmall,
                            )
                        },
                    )
                    AssistChip(
                        onClick = onClick,
                        label = {
                            Text(
                                text = profile.responseCurve.labelPtBr,
                                style = MaterialTheme.typography.labelSmall,
                            )
                        },
                    )
                }
            }
        }
    }
}
