package com.example.eventapp

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import java.net.URL
import java.net.URLEncoder
import kotlin.concurrent.thread

class RegisterActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        val username = findViewById<EditText>(R.id.username)
        val password = findViewById<EditText>(R.id.password)
        val btn = findViewById<Button>(R.id.registerBtn)

        btn.setOnClickListener {
            thread {
                val url =
                    "http://10.0.2.2/Kazi/streaming_api1/index.php?page=auth&action=register" +
                            "&username=${URLEncoder.encode(username.text.toString(), "UTF-8")}" +
                            "&password=${URLEncoder.encode(password.text.toString(), "UTF-8")}"

                val res = URL(url).readText()

                runOnUiThread {
                    Toast.makeText(this, res, Toast.LENGTH_LONG).show()
                    if (res.contains("success", true)) finish()
                }
            }
        }
    }
}
