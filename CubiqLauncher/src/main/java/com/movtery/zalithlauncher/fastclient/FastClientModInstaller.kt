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
    private const val CONFIG_NAME = "fastclient.properties"

    /** Silently does nothing if the bundled jar is absent (e.g. the mod build has not run yet). */
    fun installIfMissing(context: Context, version: Version, modsDir: File) {
        runCatching {
            val target = File(modsDir, TARGET_NAME)
            val mcVersion = version.getVersionInfo()?.minecraftVersion ?: version.getVersionName()
            if (mcVersion != SUPPORTED_MC) {
                if (target.exists()) target.delete()
                return
            }
            // The mod reads this at game start, so rewrite it on every launch.
            File(version.getGameDir(), CONFIG_NAME).writeText(
                "block_overlay=${FastClientModules.blockOverlayEnabled}\n"
            )
            // Overwrite on every launch so an updated bundled jar reaches existing instances.
            modsDir.mkdirs()
            context.assets.open(ASSET_PATH).use { input ->
                target.outputStream().use { output -> input.copyTo(output) }
            }
        }
    }
}
