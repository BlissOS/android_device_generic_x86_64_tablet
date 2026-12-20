package com.ax86.logger

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/**
 * Reads rolling-log settings from persist.ax86.logging.* system properties.
 */
object LogConfig {

    const val PROP_PREFIX = "persist.ax86.logging"
    const val DEFAULT_DIR = "/data/misc/logs"
    const val DEFAULT_MAX_BYTES = 10L * 1024L * 1024L
    const val DEFAULT_MAX_FILES = 10
    const val DEFAULT_LEVEL = "E"
    const val ACTION_DUMP = "com.ax86.logger.action.DUMP_LOGS"

    fun enabled(): Boolean {
        val v = getProp("enabled", "false").lowercase(Locale.US)
        return v == "true" || v == "1"
    }

    fun level(): String = getProp("level", DEFAULT_LEVEL).uppercase(Locale.US)

    fun maxBytes(): Long = getProp("max_bytes", DEFAULT_MAX_BYTES.toString()).toLongOrNull()
        ?: DEFAULT_MAX_BYTES

    fun maxFiles(): Int = getProp("max_files", DEFAULT_MAX_FILES.toString()).toIntOrNull()
        ?: DEFAULT_MAX_FILES

    fun logDir(): String = getProp("dir", DEFAULT_DIR)

    @Volatile
    private var cachedSessionTag: String? = null

    /**
     * Stable identifier for the current logging session, used in log filenames
     * and status output. Computed once at first use (capture start) and cached
     * for the process lifetime, so a later wall-clock correction (NTP) or
     * timezone application cannot shift it. Formatted in UTC to stay independent
     * of the device timezone.
     */
    fun sessionTag(): String {
        cachedSessionTag?.let { return it }
        return synchronized(this) {
            cachedSessionTag ?: formatSessionTag(System.currentTimeMillis())
                .also { cachedSessionTag = it }
        }
    }

    private fun formatSessionTag(epochMs: Long): String {
        val fmt = SimpleDateFormat("yyyyMMdd'T'HHmmss'Z'", Locale.US)
        fmt.timeZone = TimeZone.getTimeZone("UTC")
        return fmt.format(Date(epochMs))
    }

    fun logcatFilter(): String {
        val lvl = level()
        return when (lvl) {
            "V", "VERBOSE" -> "*:V"
            "D", "DEBUG" -> "*:D"
            "I", "INFO" -> "*:I"
            "W", "WARN", "WARNING" -> "*:W"
            else -> "*:E"
        }
    }

    private fun getProp(suffix: String, default: String): String = try {
        val clazz = Class.forName("android.os.SystemProperties")
        val method = clazz.getMethod("get", String::class.java, String::class.java)
        method.invoke(null, "$PROP_PREFIX.$suffix", default) as String
    } catch (_: Exception) {
        default
    }
}
