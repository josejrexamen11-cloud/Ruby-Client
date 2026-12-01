package com.movtery.zalithlauncher.fastclient

import android.content.Context
import com.movtery.zalithlauncher.game.version.installed.Version
import java.io.File

/**
 * Copies the bundled Moon FastClient Fabric mod into an instance's mods folder.
 * The mod targets Minecraft 1.20.1 only, so it is installed there and removed from other versions.
 */
object FastClientModInstaller {
    private const val ASSET_PATH = "fastclient/moon-fastclient.jar"
    private const val TARGET_NAME = "moon-fastclient.jar"
    private const val SUPPORTED_MC = "1.20.1"

    /** Silently does nothing if the bundled jar is absent (e.g. the mod build has not run yet). */
    fun installIfMissing(context: Context, version: Version, modsDir: File) {
        runCatching {
            val target = File(modsDir, TARGET_NAME)
            val mcVersion = version.getVersionInfo()?.minecraftVersion ?: version.getVersionName()
            if (mcVersion != SUPPORTED_MC) {
                if (target.exists()) target.delete()
                return
            }
            if (target.exists()) return
            modsDir.mkdirs()
            context.assets.open(ASSET_PATH).use { input ->
                target.outputStream().use { output -> input.copyTo(output) }
            }
        }
    }
}
