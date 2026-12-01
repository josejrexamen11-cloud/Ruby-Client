package com.movtery.zalithlauncher.fastclient

import com.movtery.zalithlauncher.game.version.installed.Version
import java.io.File

/** Applies lower-cost graphics options to an instance's options.txt when the OPTIMIZE switch is on. */
object FastClientBoost {
    private val OVERRIDES = linkedMapOf(
        "renderDistance" to "8",
        "simulationDistance" to "6",
        "particles" to "2",
        "entityShadows" to "false",
        "graphicsMode" to "0"
    )

    /** Writes the boost keys into the instance's options.txt, leaving every other setting alone. */
    fun apply(version: Version) {
        FastClientModules.ensureHudPositionLoaded()
        if (!FastClientModules.fpsBoostEnabled) return
        runCatching {
            val options = File(version.getGameDir(), "options.txt")
            val lines = if (options.exists()) options.readLines().toMutableList() else mutableListOf()
            val written = mutableSetOf<String>()
            for (i in lines.indices) {
                val key = lines[i].substringBefore(':')
                val value = OVERRIDES[key]
                if (value != null) {
                    lines[i] = "$key:$value"
                    written += key
                }
            }
            for ((key, value) in OVERRIDES) {
                if (key !in written) lines += "$key:$value"
            }
            options.parentFile?.mkdirs()
            options.writeText(lines.joinToString("\n") + "\n")
        }
    }
}
