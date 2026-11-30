package com.movtery.zalithlauncher.fastclient

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.ConcurrentLinkedDeque

/**
 * Moon Client in-game modules: keystroke overlay and CPS counter.
 * Input events are fed in from [org.lwjgl.glfw.CallbackBridge].
 */
object FastClientModules {
    var keystrokesEnabled by mutableStateOf(true)
    var cpsEnabled by mutableStateOf(true)

    private val pressedKeys: MutableSet<Int> = ConcurrentHashMap.newKeySet()
    private val clickTimes = ConcurrentLinkedDeque<Long>()
    private const val CPS_WINDOW_MS = 1000L

    @JvmStatic
    fun onKey(keycode: Int, isDown: Boolean) {
        if (isDown) pressedKeys.add(keycode) else pressedKeys.remove(keycode)
    }

    @JvmStatic
    fun onMouse(button: Int, isDown: Boolean) {
        if (!isDown) return
        clickTimes.addLast(System.currentTimeMillis())
        trimClicks()
    }

    /** Currently held keycodes, sorted for a stable display order. */
    fun pressedKeysSnapshot(): List<Int> = pressedKeys.toList().sorted()

    /** Clicks registered during the last second. */
    fun currentCps(): Int {
        trimClicks()
        return clickTimes.size
    }

    private fun trimClicks() {
        val cutoff = System.currentTimeMillis() - CPS_WINDOW_MS
        while (true) {
            val first = clickTimes.peekFirst() ?: break
            if (first >= cutoff) break
            clickTimes.pollFirst()
        }
    }
}
