package br.com.lleonardo553.controlergameandroid.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import br.com.lleonardo553.controlergameandroid.data.model.AppMetadata
import br.com.lleonardo553.controlergameandroid.ui.theme.BorderSubtle
import br.com.lleonardo553.controlergameandroid.ui.theme.NeonAmber
import br.com.lleonardo553.controlergameandroid.ui.theme.NeonCyan
import br.com.lleonardo553.controlergameandroid.ui.theme.NeonEmerald
import br.com.lleonardo553.controlergameandroid.ui.theme.SurfaceCard
import br.com.lleonardo553.controlergameandroid.ui.theme.SurfaceElevated
import br.com.lleonardo553.controlergameandroid.ui.theme.TextSecondary

@Composable
fun AboutScreen(
    onOpenUrl: (String) -> Unit,
) {
    var showFullLicense by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Info, contentDescription = null, tint = NeonCyan)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = AppMetadata.PROJECT_NAME,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = NeonCyan,
                        )
                    }
                    Text(
                        text = "Adaptador e diagnosticador de controles para Android (PS4 DualShock 4, DualSense, Xbox e gamepads), inspirado no DS4Windows.",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    InfoLine(label = "Versão do App", value = AppMetadata.VERSION_NAME)
                    InfoLine(label = "Desenvolvedor", value = AppMetadata.DEVELOPER)
                    InfoLine(label = "Início do Desenvolvimento", value = AppMetadata.START_DATE)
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
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Download, contentDescription = null, tint = NeonEmerald)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Canais Oficiais de Download",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    Text(
                        text = "Por segurança e conforme a licença oficial, o projeto e o arquivo .APK devem ser baixados somente pelos endereços originais abaixo:",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                    )

                    Button(
                        onClick = { onOpenUrl(AppMetadata.OFFICIAL_REPO_URL) },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Icon(Icons.Rounded.OpenInNew, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Repositório Oficial no GitHub")
                    }
                    Text(
                        text = AppMetadata.OFFICIAL_REPO_URL,
                        style = MaterialTheme.typography.labelSmall,
                        color = NeonCyan,
                    )

                    FilledTonalButton(
                        onClick = { onOpenUrl(AppMetadata.CREATOR_SITE_URL) },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Icon(Icons.Rounded.Verified, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Site Oficial do Criador")
                    }
                    Text(
                        text = AppMetadata.CREATOR_SITE_URL,
                        style = MaterialTheme.typography.labelSmall,
                        color = NeonCyan,
                    )
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, NeonAmber.copy(alpha = 0.55f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Lock, contentDescription = null, tint = NeonAmber)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Licença Não Comercial e Restrita",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = NeonAmber,
                        )
                    }
                    Surface(
                        color = SurfaceElevated,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = "• Venda Proibida: É terminantemente proibida a venda, revenda, aluguel ou exploração comercial deste aplicativo ou do código-fonte.",
                                style = MaterialTheme.typography.bodySmall,
                            )
                            Text(
                                text = "• Fonte Oficial Única: O download é autorizado exclusivamente pelo GitHub oficial (lleonardo553/ControlerGameAndroid) ou pelo site oficial (lleonardo553.netlify.app).",
                                style = MaterialTheme.typography.bodySmall,
                            )
                            Text(
                                text = "• Uso Pessoal Gratuito: Permitido gratuitamente para uso pessoal, testes e aprendizado preservando os créditos originais.",
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                    }
                    OutlinedButton(
                        onClick = { showFullLicense = true },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("Ler Texto Completo da Licença")
                    }
                }
            }
        }
    }

    if (showFullLicense) {
        AlertDialog(
            onDismissRequest = { showFullLicense = false },
            title = { Text("Licença Oficial — ${AppMetadata.PROJECT_NAME}") },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    Text(
                        text = """
Projeto: ${AppMetadata.PROJECT_NAME}
Desenvolvedor: ${AppMetadata.DEVELOPER}
Início do Desenvolvimento: ${AppMetadata.START_DATE}

1. PROIBIÇÃO DE VENDA E USO COMERCIAL
É terminantemente proibido vender, revender, alugar, sublicenciar ou explorar comercialmente o código-fonte, arquivos .APK ou derivados deste projeto.

2. ORIGEM EXCLUSIVA DE DOWNLOAD
Este aplicativo (.APK) e seu código-fonte devem ser baixados exclusivamente através de:
• ${AppMetadata.OFFICIAL_REPO_URL}
• ${AppMetadata.CREATOR_SITE_URL}
É proibida a redistribuição ou espelhamento não autorizado em lojas ou sites de terceiros.

3. USO PESSOAL PERMITIDO
Permitido gratuitamente para uso pessoal, configuração de controles e diagnóstico, mantendo sempre os créditos originais intactos.
                        """.trimIndent(),
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showFullLicense = false }) {
                    Text("Fechar")
                }
            },
        )
    }
}

@Composable
private fun InfoLine(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "$label:",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
            modifier = Modifier.width(165.dp),
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold,
        )
    }
}
