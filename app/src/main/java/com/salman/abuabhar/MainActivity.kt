package com.salman.abuabhar

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.media.projection.MediaProjectionManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.*
import org.json.JSONObject
import org.opencv.android.OpenCVLoader
import java.net.HttpURLConnection
import java.net.URL
import java.io.OutputStreamWriter
import java.util.concurrent.Executors

class MainActivity : Activity() {

    private val cyan = Color.rgb(0, 210, 255)
    private val dark = Color.rgb(3, 5, 13)
    private val executor = Executors.newSingleThreadExecutor()

    private lateinit var projectionManager: MediaProjectionManager

    private val supabaseUrl =
        "https://bmlowdyremldedceqias.supabase.co"

    private val publishableKey =
        "sb_publishable_rbR8NqlU2RdlfFqq45W9IA_T9PpmdX5"

    private var openCvReady = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = Color.BLACK
        window.navigationBarColor = Color.BLACK

        projectionManager =
            getSystemService(MEDIA_PROJECTION_SERVICE) as MediaProjectionManager

        openCvReady = try {
            OpenCVLoader.initLocal()
        } catch (e: Exception) {
            false
        }

        showLoginScreen()
    }

    private fun showLoginScreen() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(28, 35, 28, 35)
            setBackgroundColor(dark)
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

        val login = makeButton("LOGIN ⚡")

        login.setOnClickListener {
            val enteredCode = code.text.toString().trim()

            if (enteredCode.isBlank()) {
                Toast.makeText(
                    this,
                    "PLEASE ENTER ACTIVATION CODE",
                    Toast.LENGTH_SHORT
                ).show()
            } else {
                login.isEnabled = false
                login.text = "CHECKING..."

                executor.execute {
                    val result = checkActivationCode(enteredCode)

                    runOnUiThread {
                        login.isEnabled = true
                        login.text = "LOGIN ⚡"

                        if (result == true) {
                            showHomeScreen()
                        } else {
                            Toast.makeText(
                                this,
                                if (result == false)
                                    "INVALID OR USED CODE"
                                else
                                    "CONNECTION ERROR",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }
                }
            }
        }

        root.addView(title)
        root.addView(subtitle)
        root.addView(code, LinearLayout.LayoutParams(-1, -2))

        root.addView(
            login,
            LinearLayout.LayoutParams(-1, 60).apply {
                topMargin = 25
            }
        )

        setContentView(root)
    }

    private fun showHomeScreen() {
        val scroll = ScrollView(this).apply {
            setBackgroundColor(dark)
        }

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(22, 35, 22, 30)
        }

        val title = TextView(this).apply {
            text = "⚡ SALMAN ABU ABHAR ⚡"
            textSize = 25f
            gravity = Gravity.CENTER
            setTextColor(cyan)
            typeface = Typeface.DEFAULT_BOLD
        }

        val subtitle = TextView(this).apply {
            text = "ELECTRIC POOL ASSISTANT"
            textSize = 12f
            gravity = Gravity.CENTER
            setTextColor(Color.LTGRAY)
            setPadding(0, 10, 0, 30)
        }

        val gameTitle = TextView(this).apply {
            text = "🎱  8 BALL POOL"
            textSize = 23f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
            setPadding(0, 35, 0, 20)
        }

        val info = TextView(this).apply {
            text = "WELCOME TO YOUR AIM ASSISTANT"
            textSize = 13f
            gravity = Gravity.CENTER
            setTextColor(cyan)
            setPadding(0, 5, 0, 30)
        }

        val start = makeButton("START ASSISTANT ⚡")
        val stop = makeButton("STOP ASSISTANT")
        val capture = makeButton("START SCREEN CAPTURE ⚡")
        val stopCapture = makeButton("STOP SCREEN CAPTURE")

        val status = TextView(this).apply {
            text = if (openCvReady) {
                "OPENCV: READY"
            } else {
                "OPENCV: INITIALIZATION FAILED"
            }
            textSize = 14f
            gravity = Gravity.CENTER
            setTextColor(if (openCvReady) cyan else Color.RED)
            setPadding(0, 30, 0, 20)
        }

        start.setOnClickListener {
            if (!Settings.canDrawOverlays(this)) {
                val permissionIntent = Intent(
                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:$packageName")
                )
                startActivity(permissionIntent)

                Toast.makeText(
                    this,
                    "ALLOW DISPLAY OVER OTHER APPS",
                    Toast.LENGTH_LONG
                ).show()
            } else {
                startService(
                    Intent(this, OverlayService::class.java)
                )
                status.text = "STATUS: PANEL STARTED"
            }
        }

        stop.setOnClickListener {
            stopService(Intent(this, OverlayService::class.java))
            status.text = "STATUS: STOPPED"
        }

        capture.setOnClickListener {
            capture.isEnabled = false

            startActivityForResult(
                projectionManager.createScreenCaptureIntent(),
                1001
            )
        }

        stopCapture.setOnClickListener {
            stopService(Intent(this, CaptureService::class.java))
            status.text = "SCREEN CAPTURE: STOPPED"
            capture.isEnabled = true
        }

        root.addView(title)
        root.addView(subtitle)
        root.addView(gameTitle)
        root.addView(info)
        root.addView(start)
        root.addView(stop)
        root.addView(capture)
        root.addView(stopCapture)
        root.addView(status)

        scroll.addView(root)
        setContentView(scroll)
    }

    private fun makeButton(label: String): Button {
        return Button(this).apply {
            text = label
            textSize = 15f
            setTextColor(Color.BLACK)

            background = GradientDrawable().apply {
                setColor(cyan)
                cornerRadius = 18f
            }

            layoutParams = LinearLayout.LayoutParams(
                -1, 60
            ).apply {
                topMargin = 12
            }
        }
    }

    @Deprecated("Deprecated in Android")
    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == 1001) {
            val captureButton =
                findViewByText("START SCREEN CAPTURE ⚡")

            if (resultCode == RESULT_OK && data != null) {

                val serviceIntent = Intent(
                    this,
                    CaptureService::class.java
                ).apply {
                    putExtra("resultCode", resultCode)
                    putExtra("data", data)
                }

                try {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        startForegroundService(serviceIntent)
                    } else {
                        startService(serviceIntent)
                    }

                    Toast.makeText(
                        this,
                        "SCREEN CAPTURE STARTED ⚡",
                        Toast.LENGTH_LONG
                    ).show()

                } catch (e: Exception) {
                    captureButton?.isEnabled = true

                    Toast.makeText(
                        this,
                        "CAPTURE ERROR: ${e.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }

            } else {
                captureButton?.isEnabled = true

                Toast.makeText(
                    this,
                    "SCREEN CAPTURE DENIED",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun findViewByText(label: String): Button? {
        fun search(view: android.view.View): Button? {
            if (view is Button && view.text.toString() == label) {
                return view
            }

            if (view is android.view.ViewGroup) {
                for (i in 0 until view.childCount) {
                    val result = search(view.getChildAt(i))
                    if (result != null) return result
                }
            }

            return null
        }

        return search(window.decorView)
    }

    private fun checkActivationCode(code: String): Boolean? {
        var connection: HttpURLConnection? = null

        return try {
            val url = URL(
                "$supabaseUrl/rest/v1/rpc/redeem_activation_code"
            )

            connection = url.openConnection() as HttpURLConnection
            connection.requestMethod = "POST"
            connection.connectTimeout = 15000
            connection.readTimeout = 15000
            connection.doOutput = true

            connection.setRequestProperty("apikey", publishableKey)
            connection.setRequestProperty(
                "Authorization",
                "Bearer $publishableKey"
            )
            connection.setRequestProperty(
                "Content-Type",
                "application/json"
            )

            val body = JSONObject()
                .put("p_code", code)
                .toString()

            OutputStreamWriter(connection.outputStream).use {
                it.write(body)
            }

            if (connection.responseCode in 200..299) {
                connection.inputStream.bufferedReader().use {
                    it.readText().trim().toBoolean()
                }
            } else {
                null
            }

        } catch (e: Exception) {
            null
        } finally {
            connection?.disconnect()
        }
    }

    override fun onDestroy() {
        executor.shutdown()
        super.onDestroy()
    }
}
