package io.expert.android_firebase

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.google.firebase.remoteconfig.ConfigUpdate
import com.google.firebase.remoteconfig.ConfigUpdateListener
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.FirebaseRemoteConfigException
import com.google.firebase.remoteconfig.FirebaseRemoteConfigSettings

object RemoteConfigManager {
    private const val WELCOME_MESSAGE_KEY = "welcome_message"
    private const val IS_BUTTON_VISIBLE_KEY = "is_button_visible"

    private val config: FirebaseRemoteConfig get() = FirebaseRemoteConfig.getInstance()
    private var started = false

    var welcomeMessage by mutableStateOf("Bienvenido")
        private set
    var isButtonVisible by mutableStateOf(true)
        private set

    fun init() {
        if (started) return
        started = true

        config.setConfigSettingsAsync(
            FirebaseRemoteConfigSettings.Builder()
                .setMinimumFetchIntervalInSeconds(60)
                .build()
        )
        config.setDefaultsAsync(
            mapOf(
                WELCOME_MESSAGE_KEY to "Bienvenido",
                IS_BUTTON_VISIBLE_KEY to true
            )
        )

        // Descarga los valores publicados en la consola y los aplica
        config.fetchAndActivate().addOnCompleteListener { refreshValues() }

        // Escucha cambios publicados mientras la app está abierta
        config.addOnConfigUpdateListener(object : ConfigUpdateListener {
            override fun onUpdate(configUpdate: ConfigUpdate) {
                config.activate().addOnCompleteListener { refreshValues() }
            }

            override fun onError(error: FirebaseRemoteConfigException) {}
        })
    }

    private fun refreshValues() {
        welcomeMessage = config.getString(WELCOME_MESSAGE_KEY)
        isButtonVisible = config.getBoolean(IS_BUTTON_VISIBLE_KEY)
    }
}