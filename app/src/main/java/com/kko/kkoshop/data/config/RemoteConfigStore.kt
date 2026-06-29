package com.kko.kkoshop.data.config

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Process-wide feature flags / A-B values, seeded at app start by App Startup
 * (RemoteConfigInitializer). This mirrors the "initialization-time A/B cache layer"
 * from the resume: code that runs before the real network response still needs
 * *some* value, so a cached/default config is populated up front and read by the UI.
 */
@Singleton
class RemoteConfigStore @Inject constructor() {

    private val _config = MutableStateFlow(AppConfig.DEFAULT)
    val config: StateFlow<AppConfig> = _config.asStateFlow()

    fun seed(config: AppConfig) {
        _config.value = config
    }
}

data class AppConfig(
    /** When false the home banner renders without the blur layer. */
    val blurBannerEnabled: Boolean,
    /** Marketing label for the current promo season. */
    val promoSeason: String,
) {
    companion object {
        val DEFAULT = AppConfig(blurBannerEnabled = true, promoSeason = "추석")
    }
}
