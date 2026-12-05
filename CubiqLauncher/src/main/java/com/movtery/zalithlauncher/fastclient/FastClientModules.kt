package com.movtery.zalithlauncher.fastclient

import android.content.Context
import android.os.BatteryManager
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.ui.geometry.Offset
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.movtery.zalithlauncher.context.GlobalContext
import com.movtery.zalithlauncher.game.version.multiplayer.pingServer
import com.movtery.zalithlauncher.game.version.multiplayer.resolve
import com.movtery.zalithlauncher.utils.network.ServerAddress
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.ConcurrentLinkedDeque
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * Moon Client in-game modules: Keystrokes, CPS, Ping and FPS.
 * Input events are fed in from [org.lwjgl.glfw.CallbackBridge],
 * the server address from [com.movtery.zalithlauncher.game.launch.LaunchArgs].
 */
object FastClientModules {
    var keystrokesEnabled by mutableStateOf(true)
    var cpsEnabled by mutableStateOf(true)
    var pingEnabled by mutableStateOf(true)
    var fpsEnabled by mutableStateOf(true)
    var clockEnabled by mutableStateOf(false)
    var batteryEnabled by mutableStateOf(false)
    var ramEnabled by mutableStateOf(false)
    var crosshairEnabled by mutableStateOf(false)
    /** Outlines the block under the crosshair. Works on Minecraft 1.20.1 only (Fabric mod). */
    var blockOverlayEnabled by mutableStateOf(false)
    /** Applies lighter Minecraft settings at launch (uncapped FPS, no vsync, fast graphics). */
    var fpsBoostEnabled by mutableStateOf(false)
        private set

    fun setFpsBoost(enabled: Boolean) {
        fpsBoostEnabled = enabled
        try {
            GlobalContext.getSharedPreferences(HUD_PREFS, Context.MODE_PRIVATE).edit()
                .putBoolean("fps_boost", enabled)
                .apply()
        } catch (_: Exception) {
            // Setting still applies for this session.
        }
    }

    /** Settings written to options.txt when FPS Boost is on. */
    fun fpsBoostOptions(): Map<String, String> = mapOf(
        "maxFps" to "260",
        "enableVsync" to "false",
        "graphicsMode" to "0",
        "particles" to "2",
        "entityShadows" to "false"
    )

    /** True while the HUD modules can be dragged into place. */
    var hudEditing by mutableStateOf(false)

    /** HUD module ids, in the order they are listed in the HUD editor. */
    val HUD_IDS = listOf("keystrokes", "fps", "ping", "cps", "clock", "battery", "ram")

    /** Per-module drag offsets in pixels, keyed by module id. */
    private val hudOffsets = mutableStateMapOf<String, Offset>()
    private var hudBackup: Map<String, Offset> = emptyMap()
    private var hudPositionLoaded = false

    private const val HUD_PREFS = "fastclient_hud"

    fun hudOffset(id: String): Offset = hudOffsets[id] ?: Offset.Zero

    fun moveHud(id: String, dx: Float, dy: Float) {
        hudOffsets[id] = hudOffset(id) + Offset(dx, dy)
    }

    /** Loads saved HUD positions and module flags once, the first time they are needed. */
    fun ensureHudPositionLoaded() {
        if (hudPositionLoaded) return
        hudPositionLoaded = true
        try {
            val prefs = GlobalContext.getSharedPreferences(HUD_PREFS, Context.MODE_PRIVATE)
            for (id in HUD_IDS) {
                hudOffsets[id] = Offset(prefs.getFloat("hud_${id}_x", 0f), prefs.getFloat("hud_${id}_y", 0f))
            }
            clockEnabled = prefs.getBoolean("clock", false)
            batteryEnabled = prefs.getBoolean("battery", false)
            ramEnabled = prefs.getBoolean("ram", false)
            crosshairEnabled = prefs.getBoolean("crosshair", false)
            blockOverlayEnabled = prefs.getBoolean("block_overlay", false)
            fpsBoostEnabled = prefs.getBoolean("fps_boost", false)
        } catch (_: Exception) {
            // Keep the default positions if storage is unavailable.
        }
    }

    /** Starts HUD editing and remembers the current positions so Cancel can restore them. */
    fun beginHudEdit() {
        hudBackup = hudOffsets.toMap()
        hudEditing = true
    }

    /** Stores every module's position and leaves edit mode. */
    fun saveHudEdit() {
        try {
            val editor = GlobalContext.getSharedPreferences(HUD_PREFS, Context.MODE_PRIVATE).edit()
            for (id in HUD_IDS) {
                val offset = hudOffset(id)
                editor.putFloat("hud_${id}_x", offset.x).putFloat("hud_${id}_y", offset.y)
            }
            editor.apply()
        } catch (_: Exception) {
            // Positions still apply for this session.
        }
        hudEditing = false
    }

    /** Leaves edit mode and restores the positions from before editing. */
    fun cancelHudEdit() {
        hudOffsets.clear()
        hudOffsets.putAll(hudBackup)
        hudEditing = false
    }

    /** Latest ping to the joined server in milliseconds, or null if unknown. */
    var pingMs by mutableStateOf<Long?>(null)
        private set

    private val pressedKeys: MutableSet<Int> = ConcurrentHashMap.newKeySet()
    /** Time of each key's last press, so quick taps stay lit long enough to be seen. */
    private val lastDownAt = ConcurrentHashMap<Int, Long>()
    private const val FLASH_MS = 180L
    private val clickTimes = ConcurrentLinkedDeque<Long>()
    private const val CPS_WINDOW_MS = 1000L
    private const val PING_INTERVAL_MS = 3000L
    private const val MOUSE_BASE = -1000

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var pingJob: Job? = null
    @Volatile private var serverAddress: String? = null

    /** Debug counters: how many key and mouse events the game has sent to the HUD. */
    @Volatile var keyEventCount: Long = 0L
        private set
    @Volatile var mouseEventCount: Long = 0L
        private set

    /** Server address the ping uses, for debugging. */
    fun serverForDebug(): String = serverAddress ?: "none"

    @JvmStatic
    fun onKey(keycode: Int, isDown: Boolean) {
        keyEventCount++
        if (isDown) {
            pressedKeys.add(keycode)
            lastDownAt[keycode] = System.currentTimeMillis()
        } else {
            pressedKeys.remove(keycode)
        }
    }

    @JvmStatic
    fun onMouse(button: Int, isDown: Boolean) {
        mouseEventCount++
        val code = MOUSE_BASE - button
        if (isDown) {
            pressedKeys.add(code)
            lastDownAt[code] = System.currentTimeMillis()
            clickTimes.addLast(System.currentTimeMillis())
            trimClicks()
        } else {
            pressedKeys.remove(code)
        }
    }

    /** True while the given key or mouse code is held (mouse buttons use [mouseCode]). */
    fun isHeld(code: Int): Boolean =
        pressedKeys.contains(code) || System.currentTimeMillis() - (lastDownAt[code] ?: 0L) < FLASH_MS

    /** Internal code for a mouse button, kept apart from keyboard keycodes. */
    fun mouseCode(button: Int): Int = MOUSE_BASE - button

    /** Called when a game starts with a server address; pass null to stop pinging. */
    fun setServer(address: String?) {
        serverAddress = address
        pingJob?.cancel()
        pingJob = null
        pingMs = null
        if (address.isNullOrBlank()) return
        pingJob = scope.launch {
            while (isActive) {
                if (pingEnabled) {
                    pingMs = try {
                        val resolved = ServerAddress.parse(address).resolve()
                        pingServer(resolved, timeoutMillis = 3000L).pingMs
                    } catch (e: Exception) {
                        null
                    }
                }
                delay(PING_INTERVAL_MS)
            }
        }
    }

    /** Stores one module flag so it survives restarts. */
    fun setFlag(name: String, value: Boolean) {
        try {
            GlobalContext.getSharedPreferences(HUD_PREFS, Context.MODE_PRIVATE).edit().putBoolean(name, value).apply()
        } catch (_: Exception) {
            // Keep the value for this session only.
        }
    }

    /** Battery level in percent, or null if the device does not report it. */
    fun batteryPercent(): Int? = try {
        val manager = GlobalContext.getSystemService(Context.BATTERY_SERVICE) as? BatteryManager
        manager?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)?.takeIf { it in 0..100 }
    } catch (_: Exception) {
        null
    }

    /** Memory in use by the app's Java process, in megabytes. */
    fun ramUsedMb(): Long {
        val runtime = Runtime.getRuntime()
        return (runtime.totalMemory() - runtime.freeMemory()) / (1024L * 1024L)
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
