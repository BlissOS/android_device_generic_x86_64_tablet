package com.ax86.logger

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.os.Build
import android.os.IBinder
import android.util.Log
import com.ax86.logger.service.LoggerBinder
import com.ax86.logger.service.ServiceRegistrar
import java.io.BufferedReader
import java.io.BufferedWriter
import java.io.File
import java.io.FileWriter
import java.io.InputStreamReader

/**
 * Captures logcat at the configured level into rolling files under /data/misc/logs.
 * Controlled by persist.ax86.logging.* properties.
 */
class LoggingService : Service() {

    private lateinit var binder: LoggerBinder
    private var captureThread: Thread? = null
    @Volatile private var running = false
    private var currentLevel = LogConfig.DEFAULT_LEVEL

    override fun onCreate() {
        super.onCreate()
        binder = LoggerBinder(onDump = { LogDumper.dumpToUsb(this) })
        ServiceRegistrar.register(SERVICE_NAME, binder)
        registerPropertyCallback()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (LogConfig.enabled()) {
            startForeground(NOTIFICATION_ID, buildNotification())
            startCapture()
        } else {
            stopCapture()
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf()
        }
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder = binder

    override fun onDestroy() {
        stopCapture()
        ServiceRegistrar.unregister(SERVICE_NAME)
        super.onDestroy()
    }

    private fun startCapture() {
        val level = LogConfig.level()
        if (running && level == currentLevel) return
        stopCapture()
        if (!LogConfig.enabled()) return

        currentLevel = level
        running = true
        captureThread = Thread({ runCaptureLoop() }, "Ax86LogCapture").apply { start() }
        Log.i(TAG, "Logging started level=$level dir=${LogConfig.logDir()}")
    }

    private fun stopCapture() {
        running = false
        captureThread?.interrupt()
        captureThread = null
    }

    private fun runCaptureLoop() {
        val dir = File(LogConfig.logDir())
        if (!dir.exists() && !dir.mkdirs()) {
            Log.e(TAG, "Cannot create log dir ${dir.absolutePath}")
            return
        }
        val sessionTag = LogConfig.sessionTag()
        val rotator = LogRotator(dir, sessionTag, LogConfig.maxFiles())
        var active = rotator.activeFile()
        if (!active.exists()) active.createNewFile()

        while (running && LogConfig.enabled()) {
            val filter = LogConfig.logcatFilter()
            try {
                val proc = ProcessBuilder("logcat", "-v", "threadtime", "-b", "main", "-b", "system", "-b", "crash", filter)
                    .redirectErrorStream(true)
                    .start()
                BufferedReader(InputStreamReader(proc.inputStream)).use { reader ->
                    var writer = BufferedWriter(FileWriter(active, true))
                    try {
                        while (running && LogConfig.enabled()) {
                            if (Thread.interrupted()) break
                            val line = reader.readLine() ?: break
                            writer.write(line)
                            writer.newLine()
                            writer.flush()
                            if (active.length() >= LogConfig.maxBytes()) {
                                writer.close()
                                active = rotator.rotateActive(active)
                                writer = BufferedWriter(FileWriter(active, true))
                            }
                            if (LogConfig.level() != currentLevel) {
                                currentLevel = LogConfig.level()
                                break
                            }
                        }
                    } finally {
                        writer.close()
                    }
                }
                proc.destroy()
            } catch (e: Exception) {
                if (running) Log.e(TAG, "Capture error", e)
            }
            if (running && LogConfig.enabled()) {
                try { Thread.sleep(2000) } catch (_: InterruptedException) { break }
            }
        }
        Log.i(TAG, "Logging stopped")
    }

    @Suppress("DEPRECATION")
    private fun registerPropertyCallback() {
        try {
            val clazz = Class.forName("android.os.SystemProperties")
            val add = clazz.getMethod("addChangeCallback", Runnable::class.java)
            add.invoke(null, Runnable {
                if (LogConfig.enabled()) {
                    startForeground(NOTIFICATION_ID, buildNotification())
                    startCapture()
                } else {
                    stopCapture()
                    stopForeground(STOP_FOREGROUND_REMOVE)
                    stopSelf()
                }
            })
        } catch (e: Exception) {
            Log.w(TAG, "Property callback unavailable", e)
        }
    }

    private fun buildNotification(): Notification {
        val channelId = "ax86_logger"
        val nm = getSystemService(NotificationManager::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            nm?.createNotificationChannel(
                NotificationChannel(
                    channelId,
                    getString(R.string.notification_title),
                    NotificationManager.IMPORTANCE_MIN
                ).apply { setShowBadge(false) }
            )
        }
        return Notification.Builder(this, channelId)
            .setContentTitle(getString(R.string.notification_title))
            .setContentText(getString(R.string.notification_text))
            .setSmallIcon(android.R.drawable.ic_menu_save)
            .setOngoing(true)
            .build()
    }

    companion object {
        private const val TAG = "Ax86Logger"
        private const val NOTIFICATION_ID = 1
        const val SERVICE_NAME = "ax86_logger"
    }
}
