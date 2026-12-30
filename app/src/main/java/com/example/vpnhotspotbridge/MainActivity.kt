package com.example.vpnhotspotbridge

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val status = TextView(this).apply {
            text = "VPN Hotspot Bridge\n\n1) Import a VLESS/VMess profile in a future profile screen.\n" +
                "2) Start/arm the bridge service.\n3) Connect Windows to this phone's hotspot.\n\n" +
                "Core adapter: NOT INSTALLED"
            textSize = 17f
            setPadding(32, 48, 32, 24)
        }
        val start = Button(this).apply {
            text = "Arm bridge service"
            setOnClickListener {
                startForegroundService(Intent(this@MainActivity, BridgeService::class.java))
                status.text = "Bridge service armed. Xray adapter must be integrated before traffic can pass."
            }
        }
        val stop = Button(this).apply {
            text = "Stop bridge"
            setOnClickListener {
                stopService(Intent(this@MainActivity, BridgeService::class.java))
                status.text = "Bridge stopped."
            }
        }
        setContentView(LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            addView(status); addView(start); addView(stop)
        })
    }
}
