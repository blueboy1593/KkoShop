package com.kko.kkoshop.launcher

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import android.util.Log

/**
 * Switches the launcher icon by enabling/disabling activity-alias components.
 *
 * Faithfully reproduces the hard-won rules from the resume Q&A:
 *  - There is NO official runtime icon API on Android; activity-alias +
 *    setComponentEnabledSetting() is the only standard approach.
 *  - Always pass DONT_KILL_APP, otherwise the process is force-killed.
 *  - Enable the target alias BEFORE disabling the previous one, and never let every
 *    LAUNCHER alias end up disabled — that makes the icon (and the app) disappear.
 *  - Wrap each call in runCatching and log failures (here: Logcat; in prod: Crashlytics).
 */
class IconAliasManager(private val context: Context) {

    enum class IconStyle(val aliasClass: String) {
        DEFAULT("com.kko.kkoshop.launcher.DefaultAlias"),
        EVENT("com.kko.kkoshop.launcher.EventAlias"),
    }

    fun currentStyle(): IconStyle {
        val pm = context.packageManager
        return if (isEnabled(pm, IconStyle.EVENT.aliasClass)) IconStyle.EVENT else IconStyle.DEFAULT
    }

    /** Switch to [target], keeping exactly one launcher alias enabled at all times. */
    fun apply(target: IconStyle): Boolean = runCatching {
        val pm = context.packageManager
        val toDisable = IconStyle.entries.filter { it != target }

        // 1) Enable the target first so a LAUNCHER alias is always present.
        setEnabled(pm, target.aliasClass, enabled = true)
        // 2) Then disable the others.
        toDisable.forEach { setEnabled(pm, it.aliasClass, enabled = false) }
        true
    }.getOrElse { error ->
        // Non-fatal: the visible icon simply does not change. Report and move on.
        Log.e("IconAliasManager", "Failed to switch icon to $target", error)
        false
    }

    private fun setEnabled(pm: PackageManager, aliasClass: String, enabled: Boolean) {
        val state = if (enabled) {
            PackageManager.COMPONENT_ENABLED_STATE_ENABLED
        } else {
            PackageManager.COMPONENT_ENABLED_STATE_DISABLED
        }
        pm.setComponentEnabledSetting(
            ComponentName(context, aliasClass),
            state,
            PackageManager.DONT_KILL_APP, // critical: do not let the OS kill our process
        )
    }

    private fun isEnabled(pm: PackageManager, aliasClass: String): Boolean =
        pm.getComponentEnabledSetting(ComponentName(context, aliasClass)) ==
            PackageManager.COMPONENT_ENABLED_STATE_ENABLED
}
