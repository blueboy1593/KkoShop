package com.kko.kkoshop.startup

import android.content.Context
import androidx.startup.Initializer

/**
 * Another independent initializer. Both this and LoggerInitializer are listed as
 * dependencies of RemoteConfigInitializer, so App Startup runs them first.
 */
class AppClockInitializer : Initializer<Unit> {

    override fun create(context: Context) {
        StartupTrace.record("AppClockInitializer", StartupTrace.Kind.INDEPENDENT)
    }

    override fun dependencies(): List<Class<out Initializer<*>>> = emptyList()
}
