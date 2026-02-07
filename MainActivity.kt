package com.example.eventapp

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import java.net.*
import kotlin.concurrent.thread

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // SESSION ENABLE
        val cm = CookieManager()
        cm.setCookiePolicy(CookiePolicy.ACCEPT_ALL)
        CookieHandler.setDefault(cm)

        val username = findViewById<EditText>(R.id.username)
        val password = findViewById<EditText>(R.id.password)
        val loginBtn = findViewById<Button>(R.id.loginBtn)
        val goRegister = findViewById<TextView>(R.id.goRegister)

        loginBtn.setOnClickListener {
            thread {
                val url =
                    "http://10.0.2.2/Kazi/streaming_api1/index.php?page=auth&action=login" +
                            "&username=${URLEncoder.encode(username.text.toString(), "UTF-8")}" +
                            "&password=${URLEncoder.encode(password.text.toString(), "UTF-8")}"

                val res = URL(url).readText()

                runOnUiThread {
                    if (res.contains("successful", true)) {
                        startActivity(Intent(this, DashboardActivity::class.java))
                        finish()
                    } else {
                        Toast.makeText(this, res, Toast.LENGTH_LONG).show()
                    }
                }
            }
        }

        goRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }
}
