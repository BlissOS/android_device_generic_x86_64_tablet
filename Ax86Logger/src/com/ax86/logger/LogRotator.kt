package com.ax86.logger

import android.util.Log
import java.io.File

/** FIFO rotation for ax86-{sessionTag}.log files under [dir]. */
class LogRotator(
    private val dir: File,
    private val sessionTag: String,
    private val maxFiles: Int
) {
    private val baseName = "ax86-$sessionTag.log"

    fun activeFile(): File = File(dir, baseName)

    /** Rotate the active file when it exceeds the size limit; return the new active file. */
    fun rotateActive(current: File): File {
        for (i in maxFiles - 1 downTo 1) {
            val src = File(dir, "$baseName.$i")
            if (!src.exists()) continue
            val dst = File(dir, "$baseName.${i + 1}")
            if (i + 1 >= maxFiles) {
                src.delete()
            } else {
                if (dst.exists()) dst.delete()
                if (!src.renameTo(dst)) Log.w(TAG, "Failed to rotate ${src.name}")
            }
        }
        val first = File(dir, "$baseName.1")
        if (first.exists()) first.delete()
        if (current.exists() && !current.renameTo(first)) {
            Log.w(TAG, "Failed to archive ${current.name}")
        }
        val next = activeFile()
        if (!next.exists()) next.createNewFile()
        prune()
        return next
    }

    fun prune() {
        listLogFiles().drop(maxFiles).forEach { if (!it.delete()) Log.w(TAG, "Failed to delete ${it.name}") }
    }

    fun listLogFiles(): List<File> =
        dir.listFiles()?.filter { it.isFile && it.name.startsWith("ax86-") }
            ?.sortedByDescending { it.lastModified() }
            ?: emptyList()

    companion object {
        private const val TAG = "Ax86LogRotate"
    }
}
