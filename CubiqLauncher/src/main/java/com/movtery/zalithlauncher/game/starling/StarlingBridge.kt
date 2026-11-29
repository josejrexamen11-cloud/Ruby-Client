/*
 * Ghost Launcher
 * Built on Zalith Launcher 2 / Cubiq Launcher, licensed under the GNU General Public License v3.
 */

package com.movtery.zalithlauncher.game.starling

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import androidx.core.content.FileProvider
import java.io.BufferedOutputStream
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.util.zip.Deflater
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

/**
 * Hands a world to Starling (the Horizon Android port) by zipping its folder and opening the
 * zip with Starling's VIEW intent, which Starling installs like any file opened with it.
 */
object StarlingBridge {
    const val PACKAGE = "io.github.juanluci.starling"

    /** Whether Starling is installed on this device. */
    fun isInstalled(context: Context): Boolean = try {
        context.packageManager.getPackageInfo(PACKAGE, 0)
        true
    } catch (_: PackageManager.NameNotFoundException) {
        false
    }

    /** Opens Starling on its own, without a world. @return false when it is not installed. */
    fun launch(context: Context): Boolean {
        val intent = context.packageManager.getLaunchIntentForPackage(PACKAGE) ?: return false
        return try {
            context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            true
        } catch (_: ActivityNotFoundException) {
            false
        }
    }

    /**
     * Zips [saveDir] into the cache and opens it with Starling.
     * @return false when Starling is missing, the zip failed or Starling could not be opened.
     */
    fun sendSave(context: Context, saveDir: File): Boolean {
        if (!isInstalled(context)) return false
        val folder = File(context.cacheDir, "starling").apply { mkdirs() }
        val zip = File(folder, "${saveDir.name}.zip")
        try {
            zipSave(saveDir, zip)
        } catch (_: IOException) {
            zip.delete()
            return false
        }
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.provider", zip)
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/zip")
            setPackage(PACKAGE)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return try {
            context.startActivity(intent)
            true
        } catch (_: ActivityNotFoundException) {
            false
        }
    }

    /** Writes [dir]'s files into [out] under the folder's own name, leaving out the running game's lock. */
    private fun zipSave(dir: File, out: File) {
        ZipOutputStream(BufferedOutputStream(FileOutputStream(out))).use { zip ->
            // Region files are compressed already, so the fastest level loses little.
            zip.setLevel(Deflater.BEST_SPEED)
            dir.walkTopDown()
                .filter { it.isFile && it.name != "session.lock" }
                .forEach { file ->
                    zip.putNextEntry(ZipEntry("${dir.name}/${file.relativeTo(dir).invariantSeparatorsPath}"))
                    file.inputStream().use { it.copyTo(zip) }
                    zip.closeEntry()
                }
        }
    }
}
