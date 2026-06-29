package com.kko.kkoshop.startup

import android.os.SystemClock
import java.util.concurrent.CopyOnWriteArrayList

/**
 * Records the order in which App Startup initializers actually ran, so the Home screen
 * can visualize the resolved topological order at runtime. Plain object (not DI) because
 * the earliest initializer may run before the Hilt graph is fully usable.
 */
object StartupTrace {

    data class Entry(val name: String, val atElapsedMs: Long, val kind: Kind)

    enum class Kind { INDEPENDENT, DEPENDENT }

    private val startElapsed = SystemClock.elapsedRealtime()
    private val entries = CopyOnWriteArrayList<Entry>()

    fun record(name: String, kind: Kind) {
        entries.add(Entry(name, SystemClock.elapsedRealtime() - startElapsed, kind))
    }

    fun snapshot(): List<Entry> = entries.toList()
}
