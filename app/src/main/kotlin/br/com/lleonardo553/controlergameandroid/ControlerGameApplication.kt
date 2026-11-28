package br.com.lleonardo553.controlergameandroid

import android.app.Application
import br.com.lleonardo553.controlergameandroid.data.repository.ProfileRepository
import br.com.lleonardo553.controlergameandroid.engine.ControllerDetector
import br.com.lleonardo553.controlergameandroid.engine.ControllerRuntimeBridge
import br.com.lleonardo553.controlergameandroid.engine.ControllerVibrationManager
import br.com.lleonardo553.controlergameandroid.engine.DualShock4UsbDriver

class ControlerGameApplication : Application() {

    lateinit var profileRepository: ProfileRepository
        private set

    lateinit var controllerDetector: ControllerDetector
        private set

    lateinit var ds4UsbDriver: DualShock4UsbDriver
        private set

    lateinit var vibrationManager: ControllerVibrationManager
        private set

    override fun onCreate() {
        super.onCreate()
        profileRepository = ProfileRepository(this)
        controllerDetector = ControllerDetector(this)
        ds4UsbDriver = DualShock4UsbDriver(this)
        vibrationManager = ControllerVibrationManager(
            context = this,
            detector = controllerDetector,
            ds4UsbDriver = ds4UsbDriver,
        )

        val store = profileRepository.loadStore()
        val active = store.profiles.firstOrNull { it.id == store.activeProfileId } ?: store.profiles.first()
        ControllerRuntimeBridge.updateActiveProfile(active)
    }
}
