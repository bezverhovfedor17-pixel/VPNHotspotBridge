package com.example.vpnhotspotbridge

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.os.Build
import android.os.IBinder
import java.net.ServerSocket
import kotlin.concurrent.thread

/**
 * Minimal foreground service and TCP health listener.
 * The actual SOCKS5 TCP+UDP server is Xray's SOCKS inbound, not this health listener.
 * Wire the XrayEngine adapter and start Xray with an inbound bound to the hotspot interface.
 */
class BridgeService : Service() {
    @Volatile private var running = false
    private var server: ServerSocket? = null

    override fun onCreate() {
        super.onCreate()
        val manager = getSystemService(NotificationManager::class.java)
        if (Build.VERSION.SDK_INT >= 26) {
            manager.createNotificationChannel(
                NotificationChannel("bridge", "VPN Bridge", NotificationManager.IMPORTANCE_LOW)
            )
        }
        val notification: Notification = if (Build.VERSION.SDK_INT >= 26) {
            Notification.Builder(this, "bridge")
        } else Notification.Builder(this)
            .setContentTitle("VPN Hotspot Bridge")
            .setContentText("Bridge service armed")
            .setSmallIcon(android.R.drawable.stat_sys_upload)
            .build()
        startForeground(41, notification)
        running = true
        // Reserved health/control port. Use a separate authenticated control protocol in production.
        thread(name = "bridge-health") {
            try {
                server = ServerSocket(20809)
                while (running) {
                    server?.accept()?.use { socket ->
                        socket.soTimeout = 2000
                        socket.getOutputStream().write("VPNHB/1 READY\n".toByteArray())
                    }
                }
            } catch (_: Exception) { /* service is stopping or port unavailable */ }
        }
    }

    override fun onDestroy() {
        running = false
        try { server?.close() } catch (_: Exception) {}
        super.onDestroy()
    }
    override fun onBind(intent: Intent?): IBinder? = null
}
