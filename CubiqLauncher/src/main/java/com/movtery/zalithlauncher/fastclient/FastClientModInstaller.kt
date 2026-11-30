package com.movtery.zalithlauncher.fastclient

import android.content.Context
import java.io.File

/** Copies the bundled Moon FastClient Fabric mod into an instance's mods folder if it is missing. */
object FastClientModInstaller {
    private const val ASSET_PATH = "fastclient/moon-fastclient.jar"
    private const val TARGET_NAME = "moon-fastclient.jar"

    /** Silently does nothing if the bundled jar is absent (e.g. the mod build has not run yet). */
    fun installIfMissing(context: Context, modsDir: File) {
        runCatching {
            val target = File(modsDir, TARGET_NAME)
            if (target.exists()) return
            modsDir.mkdirs()
            context.assets.open(ASSET_PATH).use { input ->
                target.outputStream().use { output -> input.copyTo(output) }
            }
        }
    }
}
