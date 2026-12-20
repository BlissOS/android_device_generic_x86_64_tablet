package com.ax86.logger

import android.content.Context
import android.os.Environment
import android.util.Log
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object LogDumper {

    data class Result(val ok: Boolean, val message: String, val dest: String? = null)

    fun dumpToUsb(context: Context): Result {
        val srcDir = File(LogConfig.logDir())
        if (!srcDir.isDirectory) {
            return Result(false, "Log directory missing: ${srcDir.absolutePath}")
        }
        val files = srcDir.listFiles()?.filter { it.isFile && it.name.startsWith("ax86-") }
            ?: emptyList()
        if (files.isEmpty()) {
            return Result(false, "No log files to export")
        }

        val usbRoot = findUsbMount() ?: return Result(false, "No USB storage mounted")
        val stamp = SimpleDateFormat("yyyyMMddHHmmss", Locale.US).format(Date())
        val destDir = File(usbRoot, "ax86-logs/$stamp")
        if (!destDir.mkdirs() && !destDir.isDirectory) {
            return Result(false, "Cannot create ${destDir.absolutePath}")
        }

        var copied = 0
        for (f in files) {
            try {
                copyFile(f, File(destDir, f.name))
                copied++
            } catch (e: Exception) {
                Log.e(TAG, "Failed to copy ${f.name}", e)
            }
        }
        return Result(
            ok = copied > 0,
            message = "Exported $copied file(s) to ${destDir.absolutePath}",
            dest = destDir.absolutePath
        )
    }

    private fun findUsbMount(): File? {
        val candidates = listOf(
            "/mnt/media_rw",
            "/storage"
        )
        for (base in candidates) {
            val root = File(base)
            if (!root.isDirectory) continue
            root.listFiles()?.forEach { vol ->
                if (!vol.isDirectory) return@forEach
                if (vol.name.equals("emulated", ignoreCase = true)) return@forEach
                if (vol.canWrite()) return vol
            }
        }
        return Environment.getExternalStorageDirectory()?.takeIf {
            it.exists() && Environment.isExternalStorageRemovable()
        }
    }

    private fun copyFile(src: File, dst: File) {
        FileInputStream(src).use { input ->
            FileOutputStream(dst).use { output ->
                input.copyTo(output)
            }
        }
    }

    private const val TAG = "Ax86LogDump"
}
