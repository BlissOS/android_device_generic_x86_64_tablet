package com.ax86.logger.service

import android.os.IBinder
import android.util.Log

object ServiceRegistrar {
    private const val TAG = "Ax86LogRegistrar"

    fun register(name: String, binder: IBinder) {
        try {
            val sm = Class.forName("android.os.ServiceManager")
            sm.getMethod("addService", String::class.java, IBinder::class.java)
                .invoke(null, name, binder)
            Log.i(TAG, "Registered $name")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to register $name", e)
        }
    }

    fun unregister(name: String) {
        try {
            val sm = Class.forName("android.os.ServiceManager")
            sm.getMethod("removeService", String::class.java).invoke(null, name)
        } catch (_: Exception) {
        }
    }
}
