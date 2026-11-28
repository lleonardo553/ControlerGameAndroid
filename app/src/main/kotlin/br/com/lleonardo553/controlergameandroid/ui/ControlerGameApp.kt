package br.com.lleonardo553.controlergameandroid.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Gamepad
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.com.lleonardo553.controlergameandroid.data.model.AppMetadata
import br.com.lleonardo553.controlergameandroid.ui.screens.AboutScreen
import br.com.lleonardo553.controlergameandroid.ui.screens.ConfigScreen
import br.com.lleonardo553.controlergameandroid.ui.screens.HomeScreen
import br.com.lleonardo553.controlergameandroid.ui.screens.TestMenuScreen
import br.com.lleonardo553.controlergameandroid.ui.theme.BgPrimary
import br.com.lleonardo553.controlergameandroid.ui.theme.NeonCyan
import br.com.lleonardo553.controlergameandroid.ui.theme.NeonEmerald
import br.com.lleonardo553.controlergameandroid.ui.theme.SurfaceCard
import br.com.lleonardo553.controlergameandroid.ui.theme.SurfaceDark
import br.com.lleonardo553.controlergameandroid.ui.theme.TextSecondary

private enum class AppTab(
    val label: String,
    val icon: ImageVector,
) {
    HOME("Início", Icons.Rounded.Home),
    TESTS("Testes", Icons.Rounded.Gamepad),
    CONFIG("Configurar", Icons.Rounded.Tune),
    ABOUT("Sobre", Icons.Rounded.Info),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ControlerGameApp(
    viewModel: MainViewModel,
    onOpenAccessibilitySettings: () -> Unit,
    onOpenUrl: (String) -> Unit,
    onDiagnosticInterceptionChanged: (Boolean) -> Unit,
) {
    var selectedTabIndex by rememberSaveable { mutableIntStateOf(0) }
    val snackbarHostState = remember { SnackbarHostState() }

    val controllers by viewModel.controllers.collectAsStateWithLifecycle()
    val profiles by viewModel.profiles.collectAsStateWithLifecycle()
    val activeProfile by viewModel.activeProfile.collectAsStateWithLifecycle()
    val liveState by viewModel.liveState.collectAsStateWithLifecycle()
    val leftTrail by viewModel.leftTrail.collectAsStateWithLifecycle()
    val rightTrail by viewModel.rightTrail.collectAsStateWithLifecycle()
    val recordStickTrail by viewModel.recordStickTrail.collectAsStateWithLifecycle()
    val driftAnalysis by viewModel.driftAnalysis.collectAsStateWithLifecycle()
    val isAccessibilityEnabled by viewModel.isAccessibilityEnabled.collectAsStateWithLifecycle()
    val isAdapterActive by viewModel.isAdapterActive.collectAsStateWithLifecycle()
    val isOverlayEditorVisible by viewModel.isOverlayEditorVisible.collectAsStateWithLifecycle()
    val lastGlobalActionMessage by viewModel.lastGlobalActionMessage.collectAsStateWithLifecycle()
    val ds4UsbPresent by viewModel.ds4UsbPresent.collectAsStateWithLifecycle()
    val ds4UsbPermissionGranted by viewModel.ds4UsbPermissionGranted.collectAsStateWithLifecycle()
    val vibrationIntensityTest by viewModel.vibrationIntensityTest.collectAsStateWithLifecycle()
    val vibrationDurationMs by viewModel.vibrationDurationMs.collectAsStateWithLifecycle()
    val allowPhoneFallback by viewModel.allowPhoneFallback.collectAsStateWithLifecycle()
    val vibrationFeedback by viewModel.vibrationFeedback.collectAsStateWithLifecycle()
    val capturingButtonActive by viewModel.capturingButtonActive.collectAsStateWithLifecycle()
    val capturedButtonForEdit by viewModel.capturedButtonForEdit.collectAsStateWithLifecycle()
    val statusToast by viewModel.statusToast.collectAsStateWithLifecycle()

    val primaryController = controllers.firstOrNull()
    val shouldInterceptInApp = selectedTabIndex == AppTab.TESTS.ordinal || capturingButtonActive

    LaunchedEffect(shouldInterceptInApp) {
        viewModel.setDiagnosticModeActive(shouldInterceptInApp)
        onDiagnosticInterceptionChanged(shouldInterceptInApp)
    }

    DisposableEffect(Unit) {
        onDispose {
            viewModel.setDiagnosticModeActive(false)
            onDiagnosticInterceptionChanged(false)
        }
    }

    LaunchedEffect(statusToast) {
        val msg = statusToast ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearToast()
    }

    Scaffold(
        containerColor = BgPrimary,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = SurfaceDark,
                    titleContentColor = MaterialTheme.colorScheme.onSurface,
                ),
                title = {
                    Column {
                        Text(
                            text = AppMetadata.PROJECT_NAME,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "Perfil: ${activeProfile.name}",
                            style = MaterialTheme.typography.labelSmall,
                            color = NeonCyan,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                },
                actions = {
                    Surface(
                        color = if (primaryController != null) {
                            NeonEmerald.copy(alpha = 0.16f)
                        } else {
                            SurfaceCard
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.padding(end = 12.dp),
                    ) {
                        Text(
                            text = primaryController?.family?.shortBadge ?: "SEM CONTROLE",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (primaryController != null) NeonEmerald else TextSecondary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        )
                    }
                },
            )
        },
        bottomBar = {
            NavigationBar(containerColor = SurfaceDark) {
                AppTab.entries.forEachIndexed { index, tab ->
                    NavigationBarItem(
                        selected = selectedTabIndex == index,
                        onClick = { selectedTabIndex = index },
                        icon = { Icon(tab.icon, contentDescription = tab.label) },
                        label = { Text(tab.label, fontWeight = FontWeight.SemiBold) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = NeonCyan,
                            selectedTextColor = NeonCyan,
                            indicatorColor = NeonCyan.copy(alpha = 0.16f),
                        ),
                    )
                }
            }
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            when (AppTab.entries[selectedTabIndex]) {
                AppTab.HOME -> HomeScreen(
                    controllers = controllers,
                    profiles = profiles,
                    activeProfile = activeProfile,
                    ds4UsbPresent = ds4UsbPresent,
                    ds4UsbPermissionGranted = ds4UsbPermissionGranted,
                    isAccessibilityEnabled = isAccessibilityEnabled,
                    isAdapterActive = isAdapterActive,
                    isOverlayEditorVisible = isOverlayEditorVisible,
                    lastGlobalActionMessage = lastGlobalActionMessage,
                    onRefreshControllers = { viewModel.refreshSystemStates() },
                    onRequestDs4UsbPermission = { viewModel.requestDs4UsbPermission() },
                    onOpenTestMenu = { selectedTabIndex = AppTab.TESTS.ordinal },
                    onSelectProfile = { viewModel.selectProfile(it) },
                    onToggleAdapterActive = { viewModel.setAdapterActive(it) },
                    onOpenAccessibilitySettings = onOpenAccessibilitySettings,
                    onToggleOverlayEditor = { viewModel.toggleOverlayEditor() },
                )

                AppTab.TESTS -> TestMenuScreen(
                    primaryController = primaryController,
                    activeProfile = activeProfile,
                    liveState = liveState,
                    leftTrail = leftTrail,
                    rightTrail = rightTrail,
                    recordStickTrail = recordStickTrail,
                    driftAnalysis = driftAnalysis,
                    vibrationIntensityTest = vibrationIntensityTest,
                    vibrationDurationMs = vibrationDurationMs,
                    allowPhoneFallback = allowPhoneFallback,
                    vibrationFeedback = vibrationFeedback,
                    ds4UsbPresent = ds4UsbPresent,
                    ds4UsbPermissionGranted = ds4UsbPermissionGranted,
                    onClearEventHistory = { viewModel.clearEventHistory() },
                    onSetRecordStickTrail = { viewModel.setRecordStickTrail(it) },
                    onClearStickTrails = { viewModel.clearStickTrails() },
                    onStartDriftTest = { viewModel.startDriftMeasurement() },
                    onApplyRecommendedDeadzones = { viewModel.applyRecommendedDeadzones() },
                    onSetVibrationIntensity = { viewModel.setTestVibrationIntensity(it) },
                    onSetVibrationDuration = { viewModel.setTestVibrationDuration(it) },
                    onSetAllowPhoneFallback = { viewModel.setAllowPhoneFallback(it) },
                    onTriggerVibration = { viewModel.testVibration(it) },
                    onStopVibration = { viewModel.stopVibration() },
                    onSelectLightbarColor = { r, g, b -> viewModel.setLightbarColor(r, g, b) },
                    onRequestDs4UsbPermission = { viewModel.requestDs4UsbPermission() },
                )

                AppTab.CONFIG -> ConfigScreen(
                    profiles = profiles,
                    activeProfile = activeProfile,
                    capturingButtonActive = capturingButtonActive,
                    capturedButtonForEdit = capturedButtonForEdit,
                    onSelectProfile = { viewModel.selectProfile(it) },
                    onCreateProfile = { viewModel.createCustomProfile(it) },
                    onDeleteProfile = { viewModel.deleteProfile(it) },
                    onResetProfiles = { viewModel.resetAllProfiles() },
                    onUpdateProfile = { viewModel.updateActiveProfile(it) },
                    onUpdateButtonMapping = { viewModel.updateButtonMapping(it) },
                    onStartCaptureButton = { viewModel.startCaptureButtonMode() },
                    onCancelCaptureButton = { viewModel.cancelCaptureButtonMode() },
                    onClearCapturedButtonSelection = { viewModel.clearCapturedButtonSelection() },
                    onExportJson = { viewModel.exportActiveProfileJson() },
                    onImportJson = { viewModel.importProfileJson(it) },
                )

                AppTab.ABOUT -> AboutScreen(
                    onOpenUrl = onOpenUrl,
                )
            }
        }
    }
}
