package br.com.lleonardo553.controlergameandroid

import android.annotation.SuppressLint
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.hardware.usb.UsbManager
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.InputDevice
import android.view.KeyEvent
import android.view.MotionEvent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.core.content.ContextCompat
import br.com.lleonardo553.controlergameandroid.engine.DualShock4UsbDriver
import br.com.lleonardo553.controlergameandroid.ui.ControlerGameApp
import br.com.lleonardo553.controlergameandroid.ui.MainViewModel
import br.com.lleonardo553.controlergameandroid.ui.theme.ControlerGameAndroidTheme

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()
    private var interceptGamepadInActivity = false

    private val usbReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            when (intent?.action) {
                DualShock4UsbDriver.ACTION_USB_PERMISSION -> {
                    val granted = intent.getBooleanExtra(UsbManager.EXTRA_PERMISSION_GRANTED, false)
                    viewModel.onUsbPermissionResult(granted)
                }
                UsbManager.ACTION_USB_DEVICE_ATTACHED,
                UsbManager.ACTION_USB_DEVICE_DETACHED,
                -> viewModel.refreshSystemStates()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val filter = IntentFilter().apply {
            addAction(DualShock4UsbDriver.ACTION_USB_PERMISSION)
            addAction(UsbManager.ACTION_USB_DEVICE_ATTACHED)
            addAction(UsbManager.ACTION_USB_DEVICE_DETACHED)
        }
        ContextCompat.registerReceiver(
            this,
            usbReceiver,
            filter,
            ContextCompat.RECEIVER_NOT_EXPORTED,
        )

        setContent {
            ControlerGameAndroidTheme {
                ControlerGameApp(
                    viewModel = viewModel,
                    onOpenAccessibilitySettings = {
                        runCatching {
                            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
                        }
                    },
                    onOpenUrl = { url ->
                        runCatching {
                            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                        }
                    },
                    onDiagnosticInterceptionChanged = { intercept ->
                        interceptGamepadInActivity = intercept
                    },
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.startHardwareMonitoring()
    }

    override fun onPause() {
        super.onPause()
        viewModel.stopHardwareMonitoring()
    }

    override fun onDestroy() {
        runCatching { unregisterReceiver(usbReceiver) }
        super.onDestroy()
    }

    @SuppressLint("RestrictedApi")
    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        val handled = viewModel.onHardwareKeyEvent(
            event = event,
            interceptGamepadKeys = interceptGamepadInActivity,
        )
        if (handled) return true
        return super.dispatchKeyEvent(event)
    }

    override fun dispatchGenericMotionEvent(event: MotionEvent): Boolean {
        val isControllerSource =
            (event.source and InputDevice.SOURCE_JOYSTICK) == InputDevice.SOURCE_JOYSTICK ||
                (event.source and InputDevice.SOURCE_GAMEPAD) == InputDevice.SOURCE_GAMEPAD
        if (isControllerSource) {
            viewModel.onHardwareMotionEvent(event)
            if (interceptGamepadInActivity) return true
        }
        return super.dispatchGenericMotionEvent(event)
    }
}
