package com.kko.kkoshop.startup

import android.content.Context
import androidx.startup.Initializer
import com.kko.kkoshop.data.config.AppConfig
import dagger.hilt.android.EntryPointAccessors

/**
 * Dependent initializer. Its dependencies() declares that Logger + AppClock must run
 * first; App Startup topologically sorts the graph and guarantees that order.
 *
 * It then seeds the Hilt-managed RemoteConfigStore with a cached/default config so that
 * UI reading feature flags at first frame always sees a value, even before any real
 * network call returns.
 */
class RemoteConfigInitializer : Initializer<Unit> {

    override fun create(context: Context) {
        val store = EntryPointAccessors
            .fromApplication(context.applicationContext, StartupEntryPoint::class.java)
            .remoteConfigStore()

        // Pretend this came from a cached A/B payload persisted on the previous run.
        store.seed(AppConfig(blurBannerEnabled = true, promoSeason = "추석"))

        StartupTrace.record("RemoteConfigInitializer", StartupTrace.Kind.DEPENDENT)
    }

    override fun dependencies(): List<Class<out Initializer<*>>> = listOf(
        LoggerInitializer::class.java,
        AppClockInitializer::class.java,
    )
}
