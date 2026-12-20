package com.ax86.logger

import android.app.Activity
import android.os.Bundle
import android.widget.TextView

/** Activity entry for dumping logs to USB (Settings shortcut or programmatic launch). */
class DumpActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val result = LogDumper.dumpToUsb(this)
        val tv = TextView(this).apply {
            setPadding(48, 48, 48, 48)
            text = result.message
            textSize = 16f
        }
        setContentView(tv)
        title = getString(R.string.dump_title)
    }
}
