package com.salman.abuabhar

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = Color.BLACK
        window.navigationBarColor = Color.BLACK

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(28, 40, 28, 40)
            setBackgroundColor(Color.rgb(5, 7, 15))
        }

        val title = TextView(this).apply {
            text = "SALMAN\nABU ABHAR"
            textSize = 32f
            gravity = Gravity.CENTER
            setTextColor(Color.rgb(0, 210, 255))
            typeface = Typeface.DEFAULT_BOLD
        }

        val subtitle = TextView(this).apply {
            text = "ELECTRIC POOL ASSISTANT"
            textSize = 14f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            setPadding(0, 18, 0, 40)
        }

        val startButton = TextView(this).apply {
            text = "8 BALL POOL"
            textSize = 19f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.rgb(0, 100, 160))
            setPadding(35, 20, 35, 20)
        }

        layout.addView(title)
        layout.addView(subtitle)
        layout.addView(startButton)

        setContentView(layout)
    }
}
