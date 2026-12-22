
package com.salman.abuabhar

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.widget.*
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.io.OutputStreamWriter
import java.util.concurrent.Executors

class MainActivity : Activity() {

    private val cyan = Color.rgb(0, 210, 255)

    private val supabaseUrl =
        "https://bmlowdyremldedceqias.supabase.co"

    private val publishableKey =
        "sb_publishable_rbR8NqlU2RdlfFqq45W9IA_T9PpmdX5"

    private val executor = Executors.newSingleThreadExecutor()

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
                            Toast.makeText(
                                this,
                                "LOGIN SUCCESS ⚡",
                                Toast.LENGTH_LONG
                            ).show()
                        } else {
                            Toast.makeText(
                                this,
                                "INVALID OR USED CODE",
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

    private fun checkActivationCode(code: String): Boolean? {
        var connection: HttpURLConnection? = null

        return try {
            val url = URL(
                "$supabaseUrl/rest/v1/rpc/redeem_activation_code"
            )

            connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 15000
                readTimeout = 15000
                doOutput = true

                setRequestProperty("apikey", publishableKey)
                setRequestProperty(
                    "Authorization",
                    "Bearer $publishableKey"
                )
                setRequestProperty(
                    "Content-Type",
                    "application/json"
                )
            }

            val body = JSONObject().put("p_code", code).toString()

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
