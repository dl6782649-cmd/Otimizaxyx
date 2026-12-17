
package com.otimizaxy.app

import android.app.*
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.Color
import android.graphics.PixelFormat
import android.os.*
import android.view.Gravity
import android.view.WindowManager
import android.widget.TextView

class FpsService : Service() {

    private lateinit var wm: WindowManager
    private lateinit var tv: TextView
    private val handler = Handler(Looper.getMainLooper())
    @Volatile private var running = false

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()

        val nm = getSystemService(NotificationManager::class.java)

        if (Build.VERSION.SDK_INT >= 26) {
            nm.createNotificationChannel(
                NotificationChannel(
                    "fps",
                    "Contador FPS",
                    NotificationManager.IMPORTANCE_LOW
                )
            )
        }

        val notification = if (Build.VERSION.SDK_INT >= 26) {
            Notification.Builder(this, "fps")
        } else {
            Notification.Builder(this)
        }.setContentTitle("Otimizaxy ativo")
            .setSmallIcon(android.R.drawable.ic_menu_info_details)
            .build()

        if (Build.VERSION.SDK_INT >= 34) {
            startForeground(
                1,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            )
        } else {
            startForeground(1, notification)
        }

        wm = getSystemService(Context.WINDOW_SERVICE) as WindowManager

        tv = TextView(this).apply {
            text = "FPS: --"
            textSize = 17f
            setTextColor(Color.GREEN)
            setBackgroundColor(Color.BLACK)
            setPadding(20, 12, 20, 12)
        }

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 20
            y = 100
        }

        wm.addView(tv, params)

        running = true

        Thread {
            while (running) {
                val result = try {
                    val output = Sh.run(
                        "dumpsys SurfaceFlinger --latency"
                    )
                    output
                } catch (e: Exception) {
                    ""
                }

                handler.post {
                    tv.text = if (result.isNotBlank()) {
                        "FPS: Monitorando"
                    } else {
                        "FPS: Indisponível"
                    }
                }

                try {
                    Thread.sleep(2000)
                } catch (_: InterruptedException) {
                    break
                }
            }
        }.start()
    }

    override fun onDestroy() {
        running = false
        if (::wm.isInitialized && ::tv.isInitialized) {
            try {
                wm.removeView(tv)
            } catch (_: Exception) {}
        }
        super.onDestroy()
    }
}
