package com.ax86.logger.service

import android.os.RemoteException
import com.ax86.logger.IAx86LoggerService
import com.ax86.logger.LogConfig
import com.ax86.logger.LogDumper
import com.ax86.logger.LogRotator
import java.io.File
import java.io.FileDescriptor
import java.io.PrintWriter

/** AIDL binder + `cmd ax86_logger` handler. */
class LoggerBinder(
    private val onDump: () -> LogDumper.Result
) : IAx86LoggerService.Stub() {

    @Throws(RemoteException::class)
    override fun noop() {}

    override fun onShellCommand(
        in_: FileDescriptor?, out: FileDescriptor?, err: FileDescriptor?,
        args: Array<out String>, callback: android.os.ShellCallback?,
        resultReceiver: android.os.ResultReceiver
    ) {
        val pw = PrintWriter(java.io.FileOutputStream(out ?: err))
        val code = try {
            handleCmd(args, pw)
        } catch (e: Exception) {
            pw.println("error: ${e.message}")
            1
        } finally {
            pw.flush()
        }
        resultReceiver.send(code, null)
    }

    private fun handleCmd(args: Array<out String>, pw: PrintWriter): Int {
        when (args.getOrNull(0)) {
            "status" -> {
                pw.println("enabled=${LogConfig.enabled()}")
                pw.println("level=${LogConfig.level()}")
                pw.println("dir=${LogConfig.logDir()}")
                pw.println("max_bytes=${LogConfig.maxBytes()}")
                pw.println("max_files=${LogConfig.maxFiles()}")
                pw.println("session=${LogConfig.sessionTag()}")
            }
            "list" -> {
                val dir = File(LogConfig.logDir())
                LogRotator(dir, LogConfig.sessionTag(), LogConfig.maxFiles())
                    .listLogFiles()
                    .forEach { f -> pw.println("${f.name}\t${f.length()}") }
            }
            "dump" -> {
                val r = onDump()
                pw.println(r.message)
                if (!r.ok) return 1
            }
            "enable" -> setProp("enabled", "true", pw)
            "disable" -> setProp("enabled", "false", pw)
            else -> {
                pw.println("Ax86 Logger")
                pw.println("usage: cmd ax86_logger <status|list|dump|enable|disable>")
                pw.println("props: ${LogConfig.PROP_PREFIX}.*")
            }
        }
        return 0
    }

    private fun setProp(suffix: String, value: String, pw: PrintWriter) {
        try {
            val clazz = Class.forName("android.os.SystemProperties")
            clazz.getMethod("set", String::class.java, String::class.java)
                .invoke(null, "${LogConfig.PROP_PREFIX}.$suffix", value)
            pw.println("set ${LogConfig.PROP_PREFIX}.$suffix=$value")
        } catch (e: Exception) {
            pw.println("error: ${e.message}")
        }
    }
}
