
package com.salman.abuabhar

import android.app.Service
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.IBinder
import android.provider.Settings
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class OverlayService : Service() {

    private lateinit var windowManager: WindowManager
    private var panel: View? = null
    private lateinit var params: WindowManager.LayoutParams

    private val cyan = Color.rgb(0, 210, 255)
    private var isRunning = false

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()

        if (!Settings.canDrawOverlays(this)) {
            stopSelf()
            return
        }

        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        showPanel()
    }

    private fun showPanel() {

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(14, 12, 14, 12)
            background = GradientDrawable().apply {
                setColor(Color.rgb(5, 10, 22))
                setStroke(2, cyan)
                cornerRadius = 20f
            }
        }

        val title = TextView(this).apply {
            text = "⚡ SALMAN ABU ABHAR"
            textSize = 14f
            gravity = Gravity.CENTER
            setTextColor(cyan)
            setPadding(5, 8, 5, 12)
        }

        val status = TextView(this).apply {
            text = "STATUS: READY"
            textSize = 12f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            setPadding(5, 5, 5, 12)
        }

        val start = Button(this).apply {
            text = "START ⚡"
            setTextColor(Color.BLACK)
            background = GradientDrawable().apply {
                setColor(cyan)
                cornerRadius = 14f
            }
        }

        val stop = Button(this).apply {
            text = "CLOSE"
            setTextColor(Color.WHITE)
            background = GradientDrawable().apply {
                setColor(Color.rgb(45, 45, 55))
                cornerRadius = 14f
            }
        }

        start.setOnClickListener {
            isRunning = true
            status.text = "STATUS: ACTIVE ⚡"
            start.text = "ACTIVE ⚡"

            Toast.makeText(
                this,
                "ASSISTANT ACTIVATED",
                Toast.LENGTH_SHORT
            ).show()
        }

        stop.setOnClickListener {
            isRunning = false
            stopSelf()
        }

        root.addView(title)
        root.addView(status)
        root.addView(start)
        root.addView(stop)

        params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            else
                WindowManager.LayoutParams.TYPE_PHONE,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 30
            y = 150
        }

        title.setOnTouchListener(object : View.OnTouchListener {
            private var initialX = 0
            private var initialY = 0
            private var touchX = 0f
            private var touchY = 0f

            override fun onTouch(
                view: View,
                event: MotionEvent
            ): Boolean {
                when (event.action) {
                    MotionEvent.ACTION_DOWN -> {
                        initialX = params.x
                        initialY = params.y
                        touchX = event.rawX
                        touchY = event.rawY
                        return true
                    }

                    MotionEvent.ACTION_MOVE -> {
                        params.x =
                            initialX + (event.rawX - touchX).toInt()
                        params.y =
                            initialY + (event.rawY - touchY).toInt()

                        windowManager.updateViewLayout(root, params)
                        return true
                    }
                }
                return false
            }
        })

        panel = root
        windowManager.addView(root, params)
    }

    override fun onDestroy() {
        panel?.let {
            if (it.isAttachedToWindow) {
                windowManager.removeView(it)
            }
        }
        panel = null
        super.onDestroy()
    }
}
