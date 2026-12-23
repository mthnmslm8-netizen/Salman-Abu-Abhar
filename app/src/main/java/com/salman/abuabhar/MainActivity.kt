package com.salman.abuabhar

import android.app.Activity
import android.content.Intent
import android.media.projection.MediaProjectionManager
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.view.Gravity
import android.graphics.Color

class MainActivity : Activity() {

    private lateinit var projectionManager: MediaProjectionManager
    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        projectionManager =
            getSystemService(MEDIA_PROJECTION_SERVICE) as MediaProjectionManager

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(25, 25, 25, 25)
            setBackgroundColor(Color.rgb(3, 5, 13))
        }

        val title = TextView(this).apply {
            text = "⚡ SALMAN ABU ABHAR ⚡"
            textSize = 25f
            gravity = Gravity.CENTER
            setTextColor(Color.rgb(0, 210, 255))
        }

        status = TextView(this).apply {
            text = "SCREEN CAPTURE: READY"
            textSize = 15f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            setPadding(10, 30, 10, 30)
        }

        val capture = Button(this).apply {
            text = "START SCREEN CAPTURE ⚡"
            setOnClickListener {
                startActivityForResult(
                    projectionManager.createScreenCaptureIntent(),
                    1001
                )
            }
        }

        root.addView(title)
        root.addView(status)
        root.addView(capture)

        setContentView(root)
    }

    @Deprecated("Deprecated in Android")
    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == 1001) {
            if (resultCode == RESULT_OK && data != null) {
                status.text = "SCREEN CAPTURE: PERMISSION GRANTED ⚡"
            } else {
                status.text = "SCREEN CAPTURE: DENIED"
            }
        }
    }
}
