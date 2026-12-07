package com.redmagic.gamebooster

import android.app.Notification
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.provider.Settings
import android.view.Gravity
import android.view.WindowManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class OverlayService : Service() {
    companion object {
        const val CHANNEL_ID = "game_booster_overlay"
        const val ACTION_STOP = "com.redmagic.gamebooster.STOP_OVERLAY"
    }
    private var windowManager: WindowManager? = null
    private var panel: android.view.View? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            removePanel()
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf()
            return START_NOT_STICKY
        }
        startForeground(20, buildNotification())
        if (Settings.canDrawOverlays(this)) showPanel()
        return START_STICKY
    }

    private fun buildNotification(): Notification {
        val open = PendingIntent.getActivity(
            this, 0, Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val builder = if (Build.VERSION.SDK_INT >= 26)
            Notification.Builder(this, CHANNEL_ID) else Notification.Builder(this)
        return builder.setContentTitle("Game Booster")
            .setContentText("Panel flotante activo")
            .setSmallIcon(android.R.drawable.ic_media_play)
            .setContentIntent(open)
            .setOngoing(true)
            .build()
    }

    private fun showPanel() {
        if (panel != null) return
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(28, 22, 28, 22)
            setBackgroundColor(0xEE17171D.toInt())
        }
        val title = TextView(this).apply {
            text = "FORGE • GAME PANEL"
            textSize = 16f
            setTextColor(0xFFFFFFFF.toInt())
        }
        val info = TextView(this).apply {
            text = "Herramientas rápidas"
            textSize = 12f
            setTextColor(0xFFBDBDC8.toInt())
        }
        val close = Button(this).apply {
            text = "Cerrar panel"
            setOnClickListener { removePanel() }
        }
        layout.addView(title)
        layout.addView(info)
        layout.addView(close)
        panel = layout
        val type = if (Build.VERSION.SDK_INT >= 26)
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        else @Suppress("DEPRECATION") WindowManager.LayoutParams.TYPE_PHONE
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            type,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply { gravity = Gravity.TOP or Gravity.END; x = 18; y = 140 }
        runCatching { windowManager?.addView(panel, params) }
    }

    private fun removePanel() {
        panel?.let { runCatching { windowManager?.removeView(it) } }
        panel = null
    }

    override fun onDestroy() {
        removePanel()
        super.onDestroy()
    }
}
