package com.kko.kkoshop.startup

import android.content.Context
import android.util.Log
import androidx.startup.Initializer

/**
 * Independent initializer: no prerequisites, runs first. Sets up logging — the kind of
 * app-wide infrastructure the Q&A says belongs at startup.
 */
class LoggerInitializer : Initializer<Unit> {

    override fun create(context: Context) {
        Log.i("KkoStartup", "LoggerInitializer ready")
        StartupTrace.record("LoggerInitializer", StartupTrace.Kind.INDEPENDENT)
    }

    override fun dependencies(): List<Class<out Initializer<*>>> = emptyList()
}
