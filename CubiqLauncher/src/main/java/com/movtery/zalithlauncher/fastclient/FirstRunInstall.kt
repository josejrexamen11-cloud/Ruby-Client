package com.movtery.zalithlauncher.fastclient

import android.content.Context
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.context.GlobalContext
import com.movtery.zalithlauncher.game.version.installed.VersionsManager
import com.movtery.zalithlauncher.ui.screens.content.minecraft.InstallationDownloadManager
import kotlinx.coroutines.flow.first

/** Installs Minecraft 1.21.11 with Fabric once, on a fresh install with no versions present. */
object FirstRunInstall {
    private const val PREFS = "fastclient_setup"
    private const val KEY_DONE = "default_1_21_11_done"
    private const val VERSION = "1.21.11"
    private const val LOADER = "Fabric"

    /** Call once when the launcher screen appears. Starts the install immediately. */
    suspend fun run(context: Context) {
        val prefs = try {
            GlobalContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        } catch (_: Exception) {
            return
        }
        if (prefs.getBoolean(KEY_DONE, false)) return
        prefs.edit().putBoolean(KEY_DONE, true).apply()
        if (VersionsManager.versions.value.isNotEmpty()) return
        // Start at once and keep the blocking dialog hidden; progress shows in the Installations list.
        InstallationDownloadManager.dismissToBackground()
        InstallationDownloadManager.startInstallation(
            context = context,
            name = "$VERSION $LOADER",
            version = VERSION,
            loader = LOADER,
            iconRes = R.drawable.img_old_grass_block
        )
    }

    /**
     * Called from the Ruby Setup screen. Starts the same 1.21.11 Fabric install and
     * suspends until it finishes, so the setup covers it instead of the main screen.
     */
    suspend fun runDuringSetup(context: Context) {
        val prefs = try {
            GlobalContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        } catch (_: Exception) {
            return
        }
        if (prefs.getBoolean(KEY_DONE, false)) return
        prefs.edit().putBoolean(KEY_DONE, true).apply()
        if (VersionsManager.versions.value.isNotEmpty()) return
        InstallationDownloadManager.startInstallation(
            context = context,
            name = "$VERSION $LOADER",
            version = VERSION,
            loader = LOADER,
            iconRes = R.drawable.img_old_grass_block
        )
        // The name is cleared when the install finishes or fails.
        InstallationDownloadManager.activeInstallationName.first { it == null }
    }
}

