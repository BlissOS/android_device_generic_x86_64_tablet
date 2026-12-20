package com.ax86.logger

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.widget.Toast

/** Broadcast: com.ax86.logger.action.DUMP_LOGS — export logs to USB. */
class DumpReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action != LogConfig.ACTION_DUMP) return
        val r = LogDumper.dumpToUsb(context.applicationContext)
        Toast.makeText(context, r.message, Toast.LENGTH_LONG).show()
    }
}
