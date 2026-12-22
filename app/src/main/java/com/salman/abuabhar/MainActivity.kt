
package com.salman.abuabhar

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.widget.*

class MainActivity : Activity() {

    private val cyan = Color.rgb(0, 210, 255)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = Color.BLACK
        window.navigationBarColor = Color.BLACK

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(28, 35, 28, 35)
            setBackgroundColor(Color.rgb(3, 5, 13))
        }

        val title = TextView(this).apply {
            text = "⚡ SALMAN\nABU ABHAR ⚡"
            textSize = 32f
            gravity = Gravity.CENTER
            setTextColor(cyan)
            typeface = Typeface.DEFAULT_BOLD
        }

        val subtitle = TextView(this).apply {
            text = "ELECTRIC POOL ASSISTANT"
            textSize = 13f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            setPadding(0, 15, 0, 45)
        }

        val code = EditText(this).apply {
            hint = "ENTER ACTIVATION CODE"
            setHintTextColor(Color.GRAY)
            setTextColor(Color.WHITE)
            textSize = 16f
            gravity = Gravity.CENTER
            isSingleLine = true

            background = GradientDrawable().apply {
                setColor(Color.rgb(15, 20, 35))
                setStroke(2, cyan)
                cornerRadius = 18f
            }

            setPadding(15, 18, 15, 18)
        }

        val login = Button(this).apply {
            text = "LOGIN ⚡"
            textSize = 17f
            setTextColor(Color.BLACK)

            background = GradientDrawable().apply {
                setColor(cyan)
                cornerRadius = 18f
            }
        }

        login.setOnClickListener {
            if (code.text.toString().isBlank()) {
                Toast.makeText(
                    this,
                    "PLEASE ENTER ACTIVATION CODE",
                    Toast.LENGTH_SHORT
                ).show()
            } else {
                Toast.makeText(
                    this,
                    "INVALID ACTIVATION CODE",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        root.addView(title)
        root.addView(subtitle)

        root.addView(
            code,
            LinearLayout.LayoutParams(-1, -2)
        )

        root.addView(
            login,
            LinearLayout.LayoutParams(-1, 60).apply {
                topMargin = 25
            }
        )

        setContentView(root)
    }
}
